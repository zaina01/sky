package com.sky.job.service.impl;

import com.sky.job.domain.*;
import com.sky.job.plugin.PluginLibLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.job.exception.ServiceException;
import com.sky.job.manager.PluginLoaderManager;
import com.sky.job.manager.PluginManager;
import com.sky.job.mapper.JobMapper;
import com.sky.job.plugin.LibDetails;
import com.sky.job.service.JobService;
import com.sky.job.utils.CronUtils;
import com.sky.job.utils.JarFileSystemReader;
import com.sky.job.utils.QuartzUtils;
import io.github.zaina01.request.json.Json;
import org.quartz.JobDataMap;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class JobServiceImpl extends ServiceImpl<JobMapper, Job> implements JobService {
    private final JobMapper jobMapper;
    private final Scheduler scheduler;
    private final PluginManager pluginManager;
    private final String PLUGIN_INFO_PATH = "plugin-info.json";
    @Value("${upload.dir}")
    private String UPLOAD_DIR;
    private final PluginLoaderManager pluginLoaderManager;
    private final static Logger log = LoggerFactory.getLogger(JobServiceImpl.class);
    JobServiceImpl(JobMapper jobMapper, Scheduler scheduler, PluginManager pluginManager, PluginLoaderManager pluginLoaderManager) {
        this.jobMapper = jobMapper;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
        this.pluginLoaderManager = pluginLoaderManager;
    }

    @Override
    public List<Job> selectJobList(Job job) {
        return jobMapper.selectJobList(job);
    }

    @Override
    public Job selectJobById(Long id) {
        return jobMapper.selectJobById(id);
    }

    @Transactional
    @Override
    public int insertJob(Job job) throws SchedulerException {
        int i = jobMapper.insertJob(job);
        QuartzUtils.createQuartzJob(scheduler, job);
        return i;
    }

    @Transactional
    @Override
    public int updateJob(Job job) throws SchedulerException {
        Job oldJob = jobMapper.selectJobById(job.getJobId());
        int i = jobMapper.updateJob(job);
        if (i > 0 && (!oldJob.getCronExpression().equals(job.getCronExpression()) || !oldJob.getMisfirePolicy().equals(job.getMisfirePolicy()) || !oldJob.getConcurrent().equals(job.getConcurrent()))) {
            boolean valid = CronUtils.isValid(job.getCronExpression());
            if (!valid) throw new ServiceException("cron表达式校验失败");
            QuartzUtils.createQuartzJob(scheduler, job);
        }
        return i;
    }

    @Transactional
    @Override
    public R<?> deleteJobById(Long id) {
        Job job = jobMapper.selectJobById(id);
        String filePath = job.getFilePath();
        int i = jobMapper.deleteJobById(id);
        if (i == 1) {
            Path path = Paths.get(filePath);
            boolean unloaded = unloadPluginJar(job, path);
            if (unloaded) return R.ok("卸载成功 类加载器已被GC回收，其所加载的类可能已被卸载。");
            return R.error("卸载成功 可能由于插件原因类加载器未被GC回，请联系插件开发者排查。");
        }
        return R.error("操作失败");
    }

    @Override
    public int selectCountJobByLoaderId(Long pluginLoaderId) {
        return jobMapper.selectCountJobByLoaderId(pluginLoaderId);
    }

    @Override
    public Job selectJobByInvokeTarget(String invokeTarget) {
        return jobMapper.selectJobByInvokeTarget(invokeTarget);
    }

    @Transactional
    @Override
    public int pauseJob(Long id) throws SchedulerException {
        Job job = new Job();
        job.setJobId(id);
        job.setJobStatus("1");
        int i = jobMapper.updateJob(job);
        if (i > 0) scheduler.pauseJob(QuartzUtils.getQuartzJobKey(job.getJobId()));
        return i;
    }

    @Transactional
    @Override
    public int resumeJob(Long id) throws SchedulerException {
        Job job = new Job();
        job.setJobId(id);
        job.setJobStatus("0");
        int i = jobMapper.updateJob(job);
        if (i > 0) scheduler.resumeJob(QuartzUtils.getQuartzJobKey(id));
        return i;
    }

    private Optional<Path> findOldVersion(Path path){
        try (Stream<Path> list = Files.list(path)) {
            return list.filter(Files::isDirectory).max(Comparator.comparing(item -> item.getFileName().toString(), String::compareTo));
        }catch (IOException e){
            return Optional.empty();
        }
    }

    private void compareVersion(Path oldVersion, String newVersion) {
        String OldVersion = oldVersion.getFileName().toString();
        int compare = OldVersion.compareTo(newVersion);
        if (compare ==0) throw new ServiceException("更新失败,新版本不能和旧版相同!");
        if (compare > 0) throw new ServiceException("不能降级安装");
    }

    private Path findOldJarFile(Path path) throws IOException {
        try (Stream<Path> list = Files.list(path)) {
            return list.filter(item -> !Files.isDirectory(item)).findAny().orElseThrow(() -> new ServiceException("查找旧版本文件出错"));
        }
    }

    private PluginInfo getTempPluginInfo(MultipartFile file) throws IOException {
        Path tempFile = Files.createTempFile("upload_", ".tmp");//创建临时目录
        file.transferTo(tempFile);  //写入临时文件
        PluginInfo pluginInfo = this.getPluginInfo(tempFile);
        boolean deleteIfExists = Files.deleteIfExists(tempFile);//删除临时文件
        log.info("删除临时文件:{}", deleteIfExists);
        return pluginInfo;
    }

    private LibDetails getLibDetails(MultipartFile file){
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".jar")) {
            throw new ServiceException("需要上传jar包");
        }
        return PluginLibLoader.getLibDetails(originalFilename);
    }
    @Transactional
    @Override
    public UnloadPluginResult updatePluginJar(JarFileUploadRequest jarFileUploadRequest) throws Exception {
        MultipartFile file = jarFileUploadRequest.getFile();
        Long pluginLoaderId = jarFileUploadRequest.getPluginLoaderId();
        LibDetails libDetails = this.getLibDetails(file);
        ClassLoader loader = pluginLoaderManager.getLoader(pluginLoaderId);
        if (loader == null) throw new ServiceException("未获取到类加载器");
        String version = libDetails.getLibVersion();
        Path path = this.resolve(libDetails.getLibName());
        Optional<Path> oldVersion = this.findOldVersion(path);
        Path oldVersionPath = oldVersion.orElseThrow(() -> new ServiceException("查找旧版本目录出错"));
        this.compareVersion(oldVersionPath, version);
        Path oldJarFile = this.findOldJarFile(oldVersionPath);
        PluginInfo oldPluginInfo = this.getPluginInfo(oldJarFile);

        PluginInfo pluginInfo = this.getTempPluginInfo(file);

        Job job = jobMapper.selectJobByInvokeTarget(oldPluginInfo.getTaskClass());
        boolean unloaded = this.unloadPluginJar(job, oldJarFile);
        UnloadPluginResult unloadPluginResult = new UnloadPluginResult();
        unloadPluginResult.setType("卸载");
        unloadPluginResult.setResult(unloaded);

        Path newJarFile = path.resolve(version,file.getOriginalFilename());
        this.saveFile(file, newJarFile);
        this.buildUpdateJob(job, pluginInfo, newJarFile.toString(), version, pluginLoaderId);
        jobMapper.updateJob(job);
        try {
            this.loadPluginJarAndCreateQuartzJob(job, newJarFile, loader);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            boolean unloadPluginJar = this.unloadPluginJar(job, path);
            throw new RuntimeException(e.getMessage() + "类卸载" + (unloadPluginJar ? "可能成功" : "可能失败"));
        }
        //拼接路径
        return unloadPluginResult;
    }

    @Transactional
    @Override
    public boolean installPluginJar(JarFileUploadRequest jarFileUploadRequest) throws IOException {
        MultipartFile file = jarFileUploadRequest.getFile();
        Long pluginLoaderId = jarFileUploadRequest.getPluginLoaderId();
        LibDetails libDetails = this.getLibDetails(file);
        String version = libDetails.getLibVersion();
        Path path = this.resolve(libDetails.getLibName());
        Optional<Path> oldVersion = this.findOldVersion(path);
        if (oldVersion.isPresent()){
            throw new ServiceException("不能重复安装");
        }
        Job job = new Job();
        ClassLoader loader = pluginLoaderManager.getLoader(pluginLoaderId);
        if (loader == null) throw new ServiceException("未获取到类加载器");
        Path jarFile = path.resolve(version,file.getOriginalFilename());
        this.saveFile(file, jarFile);
        PluginInfo pluginInfo;
        try {
            pluginInfo = this.getPluginInfo(jarFile);
        }catch (NoSuchFileException e){
            try {
                Files.deleteIfExists(jarFile);
                Files.deleteIfExists(jarFile.getParent());
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            throw new ServiceException("未找到plugin-info.json文件");
        }catch (IOException e){
            throw new ServiceException(e.getMessage());
        }
        this.buildInstallJob(job, pluginInfo, jarFile.toString(), version, pluginLoaderId);
        boolean valid = CronUtils.isValid(job.getCronExpression());
        if (!valid) throw new ServiceException("cron表达式校验失败");
        int i = jobMapper.insertJob(job);
        try {
            this.loadPluginJarAndCreateQuartzJob(job, jarFile, loader);
            return i > 0;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            boolean unloaded = this.unloadPluginJar(job, jarFile);
            throw new RuntimeException(e.getMessage() + "类卸载" + (unloaded ? "可能成功" : "可能失败"));
        }
    }

    private void loadPluginJarAndCreateQuartzJob(Job job, Path path, ClassLoader loader) throws Exception {
        this.loadPluginJar(job, path, loader);
        QuartzUtils.createQuartzJob(scheduler, job);
    }

    private void buildInstallJob(Job job, PluginInfo pluginInfo, String filePath, String version, Long pluginLoaderId) {
        job.setJobName(pluginInfo.getName());
        job.setJobStatus("0");
        job.setInvokeTarget(pluginInfo.getTaskClass());
        job.setMisfirePolicy("0");
        job.setCronExpression(StringUtils.hasText(pluginInfo.getCron()) ? pluginInfo.getCron() : "10 10 10 * * *");
        job.setConcurrent("1");
        job.setFilePath(filePath);
        job.setVersion(version);
        job.setAuthor(pluginInfo.getAuthor());
        job.setRemark(pluginInfo.getDescription());
        job.setPluginLoaderId(pluginLoaderId);
    }

    private void buildUpdateJob(Job job, PluginInfo pluginInfo, String filePath, String version, Long pluginLoaderId) {
        job.setInvokeTarget(pluginInfo.getTaskClass());
        job.setJobName(pluginInfo.getName());
        job.setFilePath(filePath);
        job.setVersion(version);
        job.setAuthor(pluginInfo.getAuthor());
        job.setRemark(pluginInfo.getDescription());
        job.setPluginLoaderId(pluginLoaderId);
    }

    private PluginInfo getPluginInfo(Path path) throws IOException {
            String s = JarFileSystemReader.readJsonFromJar(path, PLUGIN_INFO_PATH);
            return Json.parseObject(s, PluginInfo.class);
    }

    private void saveFile(MultipartFile file, Path path) throws IOException {
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public void loadPluginJar(Job job, Path path, ClassLoader loader) throws Exception {
        pluginManager.loadPlugin(job, path.toUri().toURL(), loader);
    }

    @Override
    public boolean unloadPluginJar(Job job, Path path) {
        try {
            scheduler.deleteJob(QuartzUtils.getQuartzJobKey(job.getJobId()));
            boolean unloaded = pluginManager.unloadPlugin(job.getInvokeTarget());
            Files.deleteIfExists(path);
            Files.deleteIfExists(path.getParent());
            return unloaded;
        } catch (SchedulerException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean run(Job job) throws SchedulerException {
        boolean result = false;
        Long jobId = job.getJobId();
        Job value = jobMapper.selectJobById(jobId);
        JobKey quartzJobKey = QuartzUtils.getQuartzJobKey(jobId);
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put("jobData", value);
        if (scheduler.checkExists(quartzJobKey)) {
            result = true;
            scheduler.triggerJob(quartzJobKey, jobDataMap);
        }
        return result;
    }

    @Override
    public int resetExecutedStatus() {
        return jobMapper.resetExecutedStatus();
    }


    @Override
    public Path resolve(String dir) throws IOException {
        Path path = Paths.get(UPLOAD_DIR+"/plugins");
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        path = path.resolve(Objects.requireNonNull(dir));
        return path;
    }


//    @PostConstruct
//    public void init() throws Exception {
//        scheduler.clear();
//        List<Job> jobs = jobMapper.selectJobList();
//        for (Job job : jobs) {
//            QuartzUtils.createQuartzJob(scheduler,job);
//        }
//    }
}
