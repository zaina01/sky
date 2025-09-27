package com.sky.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.job.domain.Job;
import com.sky.job.domain.PluginInfo;
import com.sky.job.exception.ServiceException;
import com.sky.job.mapper.JobMapper;
import com.sky.job.service.JobService;
import com.sky.job.utils.CronUtils;
import com.sky.job.utils.JarFileSystemReader;
import com.sky.job.utils.QuartzUtils;
import com.sky.loader.manager.PluginManager;
import com.sky.loader.plugin.LibDetails;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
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
    private static final String PLUGIN_INFO_PATH="BOOT-INF/classes/plugin-info.json";
    private static final String UPLOAD_DIR="D:\\Files\\plugins";

    JobServiceImpl(JobMapper jobMapper, @Autowired Scheduler scheduler,@Autowired PluginManager pluginManager) {
        this.jobMapper = jobMapper;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
    }

    @Override
    public List<Job> selectJobList() {
        return jobMapper.selectJobList();
    }

    @Override
    public Job selectJobById(Long id) {
        return jobMapper.selectJobById(id);
    }

    @Transactional
    @Override
    public int insertJob(Job job) throws SchedulerException {
        int i = jobMapper.insertJob(job);
        QuartzUtils.createQuartzJob(scheduler,job);
        return i;
    }

    @Transactional
    @Override
    public int updateJob(Job job) throws SchedulerException {
        Job oldJob = jobMapper.selectJobById(job.getJobId());
        int i = jobMapper.updateJob(job);
        if (i>0 && (!oldJob.getCronExpression().equals(job.getCronExpression())||!oldJob.getMisfirePolicy().equals(job.getMisfirePolicy())||!oldJob.getConcurrent().equals(job.getConcurrent()))) {
            boolean valid = CronUtils.isValid(job.getCronExpression());
            if (!valid) throw new ServiceException("cron表达式校验失败");
            QuartzUtils.createQuartzJob(scheduler,job);
        }
        return i;
    }

    @Transactional
    @Override
    public boolean deleteJobById(Long id) throws Exception {
        Job job = jobMapper.selectJobById(id);
        String filePath = job.getFilePath();
        int i = jobMapper.deleteJobById(id);
        if (i == 1) {
            Path path = Paths.get(filePath);
            unloadPluginJar(job,path);
            return true;
        }
        return false;
    }

    @Override
    public Job selectJobByInvokeTarget(String invokeTarget) {
        return jobMapper.selectJobByInvokeTarget(invokeTarget);
    }

    @Transactional
    @Override
    public int pauseJob(Long id) throws SchedulerException {
        Job job=new Job();
        job.setJobId(id);
        job.setJobStatus("1");
        int i = jobMapper.updateJob(job);
        if (i>0)scheduler.pauseJob(QuartzUtils.getQuartzJobKey(job.getJobId()));
        return i;
    }

    @Transactional
    @Override
    public int resumeJob(Long id) throws SchedulerException {
        Job job=new Job();
        job.setJobId(id);
        job.setJobStatus("0");
        int i = jobMapper.updateJob(job);
        if (i> 0) scheduler.resumeJob(QuartzUtils.getQuartzJobKey(id));
        return i;
    }
    @Transactional
    @Override
    public void updatePluginJar(MultipartFile file, Path path, LibDetails libDetails) throws Exception {
        Path tempFile = Files.createTempFile("upload_", ".tmp");//创建临时目录
        file.transferTo(tempFile);  //写入临时文件
        String s = JarFileSystemReader.readJsonFromJar(tempFile, PLUGIN_INFO_PATH);
        boolean deleteIfExists = Files.deleteIfExists(tempFile);//删除临时文件
        System.out.println("删除临时文件:"+deleteIfExists);
//        ObjectMapper mapper = new ObjectMapper();
//        PluginInfo pluginInfo = mapper.readValue(s, PluginInfo.class);
//        String old = JarFileSystemReader.readJsonFromJar(path, PLUGIN_INFO_PATH);
//        PluginInfo oldPluginInfo = mapper.readValue(old, PluginInfo.class);
//        if (pluginInfo.getVersion().compareTo(oldPluginInfo.getVersion())<1) throw new ServiceException("不能重复安装或降级安装!");
//        if (!pluginInfo.getTaskClass().equals(oldPluginInfo.getTaskClass())) throw new ServiceException("新老版本不兼容 请卸载后重新安装!");
        try (Stream<Path> list = Files.list(path)){
            Optional<Path> max = list.filter(Files::isDirectory)
                    .max(Comparator.comparing(item -> item.getFileName().toString(),String::compareTo));
            if (max.isPresent()) {
                Path oldPath = max.get();
                String OldVersion = oldPath.getFileName().toString();
                if (OldVersion.compareTo(libDetails.getLibVersion())<1) throw new ServiceException("不能重复安装或降级安装!");
                Stream<Path> list1 = Files.list(oldPath);
                Optional<Path> oldFile = list1.filter(item -> !Files.isDirectory(item)).findAny();
                list1.close();
                if (oldFile.isEmpty()) throw new ServiceException("查找旧版本文件出错");
                Path oldFilePath = oldFile.get();
                String jsonFromJar = JarFileSystemReader.readJsonFromJar(oldFilePath,PLUGIN_INFO_PATH);
                ObjectMapper mapper = new ObjectMapper();
                PluginInfo oldPluginInfo = mapper.readValue(jsonFromJar, PluginInfo.class);
                Job job = jobMapper.selectJobByInvokeTarget(oldPluginInfo.getTaskClass());
                this.unloadPluginJar(job,oldFilePath);
                Path filePath = path.resolve(libDetails.getLibVersion(),file.getOriginalFilename());
                if (!Files.exists(filePath)) Files.createFile(filePath);
                Files.copy(file.getInputStream(),filePath, StandardCopyOption.REPLACE_EXISTING);
                PluginInfo pluginInfo = mapper.readValue(s, PluginInfo.class);
                job.setInvokeTarget(pluginInfo.getTaskClass());
                job.setFilePath(filePath.toString());
                jobMapper.updateJob(job);
                this.loadPluginJar(job,filePath);
                QuartzUtils.createQuartzJob(scheduler,job);
            }else {
                throw new ServiceException("查找在用版本目录出错");
            }
        }



    }

    @Transactional
    @Override
    public boolean installPluginJar(MultipartFile file,Path path) throws IOException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            if (!Files.exists(path)){
                Files.createDirectories(path);
            }
            Files.copy(file.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
            String s = JarFileSystemReader.readJsonFromJar(path, PLUGIN_INFO_PATH);
            PluginInfo pluginInfo = mapper.readValue(s, PluginInfo.class);
            Job job = new Job();
            job.setJobName(pluginInfo.getName());
            job.setJobStatus("0");
            job.setInvokeTarget(pluginInfo.getTaskClass());
            job.setMisfirePolicy("0");
            job.setCronExpression(StringUtils.hasText(pluginInfo.getCron()) ? pluginInfo.getCron() : "10 10 10 * * *") ;
            job.setConcurrent("1");
            job.setFilePath(path.toString());
            boolean valid = CronUtils.isValid(job.getCronExpression());
            if (!valid) throw new ServiceException("cron表达式校验失败");
            this.loadPluginJar(job,path);
            int i = jobMapper.insertJob(job);
            QuartzUtils.createQuartzJob(scheduler,job);
            return i>0;
        }catch (Exception e){
            log.error(e.getMessage(),e);
            Files.deleteIfExists(path);
            throw new RuntimeException(e.getMessage());
        }
    }
    @Override
    public void loadPluginJar(Job job,Path path) throws Exception {
        pluginManager.loadPlugin(job.getInvokeTarget(),path.toFile());
    }

    @Override
    public void unloadPluginJar(Job job, Path path) throws Exception {
        scheduler.deleteJob(QuartzUtils.getQuartzJobKey(job.getJobId()));
        pluginManager.unloadPlugin(job.getInvokeTarget());
        Files.deleteIfExists(path);
    }


    @Override
    public Path resolve(String dir) throws IOException {
        Path path = Paths.get(UPLOAD_DIR);
        if (!Files.exists(path)){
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
