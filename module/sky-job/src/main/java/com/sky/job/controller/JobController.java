package com.sky.job.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.job.domain.Job;
import com.sky.job.domain.JobLog;
import com.sky.job.domain.R;
import com.sky.job.domain.unloadPluginResult;
import com.sky.job.exception.ServiceException;
import com.sky.job.plugin.LibDetails;
import com.sky.job.plugin.PluginLibLoader;
import com.sky.job.service.JobService;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/job")
public class JobController {

    private static final Logger log = LoggerFactory.getLogger(JobController.class);
    private final JobService jobService;




    public JobController(JobService jobService) {
        this.jobService = jobService;
    }
    @PostMapping("/install")
    public R addJob(@RequestParam("file") MultipartFile file)  {
        if (file.isEmpty()){
            return R.error("请选择文件上传");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".jar")) {
            return R.error("需要上传jar包");
        }
        try {
            LibDetails libNameAndVersion = PluginLibLoader.getLibNameAndVersion(originalFilename);

            Path path = jobService.resolve(libNameAndVersion.getLibName());
            if (Files.exists(path)) {
                unloadPluginResult unloadPluginResult = jobService.updatePluginJar(file, path, libNameAndVersion);
                if (unloadPluginResult!=null){
                    if (unloadPluginResult.getResult()){
                        return R.ok("更新成功 旧版本卸载成功 旧版类加载器已被GC回收，其所加载的类可能已被卸载。");
                    }else {
                        return R.error("更新成功 旧版本卸载成功 但可能由于插件原因旧版本的类加载器未被GC回，请联系插件开发者排查。");
                    }
                }
            }else {
                if (!jobService.installPluginJar(file,path.resolve(libNameAndVersion.getLibVersion(),file.getOriginalFilename()),libNameAndVersion.getLibVersion())) return R.error();
            }
            return R.ok();
        }catch (Exception e){
            log.error(e.getMessage(),e);
            return R.error("文件上传失败:"+e.getMessage());
        }
    }
    @PutMapping
    public  R updateJob(@RequestBody Job job) throws SchedulerException {
        int i = jobService.updateJob(job);
        if (i>0)return R.ok();
        return R.error();
    }
    @DeleteMapping("/{id}")
    public  R deleteJob(@PathVariable Long id) throws Exception {
        return jobService.deleteJobById(id);
    }
    @GetMapping("/{id}")
    public  R selectJobById(@PathVariable Long id){
        Job job = jobService.selectJobById(id);
        if (job!=null){
            return R.ok(job);
        }
        return R.error();
    }
    @GetMapping
    public R selectJobList(Integer pageNum, Integer pageSize,String jobName,String jobStatus){
        try (Page<Job> _ = PageHelper.startPage(pageNum, pageSize)) {
            Job job = new Job();
            job.setJobName(jobName);
            job.setJobStatus(jobStatus);
            List<Job> jobLogs = jobService.selectJobList(job);
            return R.ok(new PageInfo<>(jobLogs));
        }
    }

    @PutMapping("/status")
    public R updateStatus(@RequestBody Job job){
        String jobStatus = job.getJobStatus();
        try {
            int i=0;
            if ("0".equals(jobStatus)){
                i = jobService.pauseJob(job.getJobId());
            }else  if ("1".equals(jobStatus)){
                i = jobService.resumeJob(job.getJobId());
            }
            return i>0 ? R.ok() : R.error();
        }catch (Exception e){
            throw new ServiceException(e.getMessage());
        }

    }

    @PostMapping("/run")
    public R runJob(@RequestBody Job job) throws SchedulerException {
        boolean run = jobService.run(job);
        return run?R.ok():R.error("未查询到任务");
    }
}
