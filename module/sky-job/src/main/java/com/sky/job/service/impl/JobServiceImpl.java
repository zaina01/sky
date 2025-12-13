package com.sky.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.zaina01.request.json.Json;
import com.sky.job.domain.Job;
import com.sky.job.domain.PluginInfo;
import com.sky.job.domain.unloadPluginResult;
import com.sky.job.domain.R;
import com.sky.job.exception.ServiceException;
import com.sky.job.manager.PluginManager;
import com.sky.job.mapper.JobMapper;
import com.sky.job.plugin.LibDetails;
import com.sky.job.service.JobService;
import com.sky.job.utils.CronUtils;
import com.sky.job.utils.JarFileSystemReader;
import com.sky.job.utils.QuartzUtils;
import org.quartz.JobDataMap;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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

    JobServiceImpl(JobMapper jobMapper, @Autowired Scheduler scheduler, @Autowired PluginManager pluginManager) {
        this.jobMapper = jobMapper;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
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
    public R deleteJobById(Long id) {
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

    @Transactional
    @Override
    public unloadPluginResult updatePluginJar(MultipartFile file, Path path, LibDetails libDetails) throws Exception {
        unloadPluginResult unloadPluginResult = null;
        Path tempFile = Files.createTempFile("upload_", ".tmp");//创建临时目录
        file.transferTo(tempFile);  //写入临时文件
        String s = JarFileSystemReader.readJsonFromJar(tempFile, PLUGIN_INFO_PATH);
        boolean deleteIfExists = Files.deleteIfExists(tempFile);//删除临时文件
        System.out.println("删除临时文件:" + deleteIfExists);

        Path versionPath = path.resolve(libDetails.getLibVersion());
//        ObjectMapper mapper = new ObjectMapper();
//        PluginInfo pluginInfo = mapper.readValue(s, PluginInfo.class);
//        String old = JarFileSystemReader.readJsonFromJar(path, PLUGIN_INFO_PATH);
//        PluginInfo oldPluginInfo = mapper.readValue(old, PluginInfo.class);
//        if (pluginInfo.getVersion().compareTo(oldPluginInfo.getVersion())<1) throw new ServiceException("不能重复安装或降级安装!");
//        if (!pluginInfo.getTaskClass().equals(oldPluginInfo.getTaskClass())) throw new ServiceException("新老版本不兼容 请卸载后重新安装!");
        try (Stream<Path> list = Files.list(path)) {
            Optional<Path> max = list.filter(Files::isDirectory)
                    .max(Comparator.comparing(item -> item.getFileName().toString(), String::compareTo));
            if (max.isPresent()) {
                Path oldPath = max.get();
                String OldVersion = oldPath.getFileName().toString();
                if (OldVersion.compareTo(libDetails.getLibVersion()) > -1)
                    throw new ServiceException("不能重复安装或降级安装!");
                Stream<Path> list1 = Files.list(oldPath);
                Optional<Path> oldFile = list1.filter(item -> !Files.isDirectory(item)).findAny();
                list1.close();
                if (oldFile.isEmpty()) throw new ServiceException("查找旧版本文件出错");
                Path oldFilePath = oldFile.get();
                String jsonFromJar = JarFileSystemReader.readJsonFromJar(oldFilePath, PLUGIN_INFO_PATH);
                PluginInfo oldPluginInfo = Json.parseObject(jsonFromJar, PluginInfo.class);
                Job job = jobMapper.selectJobByInvokeTarget(oldPluginInfo.getTaskClass());
                boolean unloaded = this.unloadPluginJar(job, oldFilePath);
                unloadPluginResult=new unloadPluginResult();
                unloadPluginResult.setType("卸载");
                unloadPluginResult.setResult(unloaded);
                if (!Files.exists(versionPath)) Files.createDirectories(versionPath);
                Path filePath = versionPath.resolve(file.getOriginalFilename());
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                PluginInfo pluginInfo = Json.parseObject(s, PluginInfo.class);
                job.setInvokeTarget(pluginInfo.getTaskClass());
                job.setJobName(pluginInfo.getName());
                job.setFilePath(filePath.toString());
                job.setVersion(libDetails.getLibVersion());
                job.setAuthor(pluginInfo.getAuthor());
                job.setRemark(pluginInfo.getDescription());
                jobMapper.updateJob(job);
                this.loadPluginJar(job, filePath);
                QuartzUtils.createQuartzJob(scheduler, job);
            } else {
                Job job = new Job();
                try {
                    if (!Files.exists(versionPath)) {
                        Files.createDirectories(versionPath);
                    }
                    Path filePath = versionPath.resolve(file.getOriginalFilename());
                    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                    PluginInfo pluginInfo = Json.parseObject(s, PluginInfo.class);
                    job.setJobName(pluginInfo.getName());
                    job.setJobStatus("0");
                    job.setInvokeTarget(pluginInfo.getTaskClass());
                    job.setMisfirePolicy("0");
                    job.setCronExpression(StringUtils.hasText(pluginInfo.getCron()) ? pluginInfo.getCron() : "10 10 10 * * *");
                    job.setConcurrent("1");
                    job.setFilePath(filePath.toString());
                    job.setVersion(libDetails.getLibVersion());
                    job.setAuthor(pluginInfo.getAuthor());
                    job.setRemark(pluginInfo.getDescription());
                    boolean valid = CronUtils.isValid(job.getCronExpression());
                    if (!valid) throw new ServiceException("cron表达式校验失败");
                    int i = jobMapper.insertJob(job);
                    this.loadPluginJar(job, filePath);
                    QuartzUtils.createQuartzJob(scheduler, job);
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                    boolean unloaded = this.unloadPluginJar(job, versionPath.resolve(file.getOriginalFilename()));
                    throw new RuntimeException(e.getMessage()+"类卸载"+(unloaded? "可能成功" :"可能失败"));
                }
            }
        }
        return unloadPluginResult;
    }

    @Transactional
    @Override
    public boolean installPluginJar(MultipartFile file, Path path, String version) {
        Job job = new Job();
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            String s = JarFileSystemReader.readJsonFromJar(path, PLUGIN_INFO_PATH);
            PluginInfo pluginInfo = Json.parseObject(s, PluginInfo.class);
            job.setJobName(pluginInfo.getName());
            job.setJobStatus("0");
            job.setInvokeTarget(pluginInfo.getTaskClass());
            job.setMisfirePolicy("0");
            job.setCronExpression(StringUtils.hasText(pluginInfo.getCron()) ? pluginInfo.getCron() : "10 10 10 * * *");
            job.setConcurrent("1");
            job.setFilePath(path.toString());
            job.setVersion(version);
            job.setAuthor(pluginInfo.getAuthor());
            job.setRemark(pluginInfo.getDescription());
            boolean valid = CronUtils.isValid(job.getCronExpression());
            if (!valid) throw new ServiceException("cron表达式校验失败");
            int i = jobMapper.insertJob(job);
            this.loadPluginJar(job, path);
            QuartzUtils.createQuartzJob(scheduler, job);
            return i > 0;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            boolean unloaded = this.unloadPluginJar(job, path);
            throw new RuntimeException(e.getMessage()+"类卸载"+(unloaded? "可能成功" :"可能失败"));
        }
    }

    @Override
    public void loadPluginJar(Job job, Path path) throws Exception {
        pluginManager.loadPlugin(job, path.toUri().toURL());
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
    public Path resolve(String dir) throws IOException {
        Path path = Paths.get(UPLOAD_DIR);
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
