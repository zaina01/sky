package com.sky.job.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.job.domain.JarFileUploadRequest;
import com.sky.job.domain.Job;
import com.sky.job.domain.R;
import com.sky.job.domain.UnloadPluginResult;
import com.sky.job.exception.ServiceException;
import com.sky.job.service.JobService;
import jakarta.validation.Valid;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/job")
public class JobController {

    private static final Logger log = LoggerFactory.getLogger(JobController.class);
    private final JobService jobService;




    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping("/jar/update")
    public R<?> updateJar(@Valid JarFileUploadRequest jarFileUploadRequest)  {
        try {
            UnloadPluginResult unloadPluginResult = jobService.updatePluginJar(jarFileUploadRequest);
            if (unloadPluginResult!=null){
                if (unloadPluginResult.getResult()){
                    return R.ok("更新成功 旧版本卸载成功 旧版类加载器已被GC回收，其所加载的类可能已被卸载。");
                }else {
                    return R.error("更新成功 旧版本卸载成功 但可能由于插件原因旧版本的类加载器未被GC回，请联系插件开发者排查。");
                }
            }else {
                return R.error();
            }
        }catch (Exception e){
            log.error(e.getMessage(),e);
            return R.error("文件上传失败:"+e.getMessage());
        }
    }
    @PostMapping("/jar/install")
    public R<?> addJar(@Valid JarFileUploadRequest jarFileUploadRequest) {
        try {

            if (!jobService.installPluginJar(jarFileUploadRequest)) return R.error();
        }catch (Exception e){
            log.error(e.getMessage(),e);
            return R.error("安装失败:"+e.getMessage());
        }
        return  R.ok();
    }


    @PutMapping
    public  R<?> updateJob(@RequestBody Job job) throws SchedulerException {
        int i = jobService.updateJob(job);
        if (i>0)return R.ok();
        return R.error();
    }
    @DeleteMapping("/{id}")
    public  R<?> deleteJob(@PathVariable Long id) throws Exception {
        return jobService.deleteJobById(id);
    }
    @GetMapping("/{id}")
    public  R<?> selectJobById(@PathVariable Long id){
        Job job = jobService.selectJobById(id);
        if (job!=null){
            return R.ok(job);
        }
        return R.error();
    }
    @GetMapping
    public R<?> selectJobList(Integer pageNum, Integer pageSize,Job job){
        try (Page<Job> _ = PageHelper.startPage(pageNum, pageSize)) {
            List<Job> jobLogs = jobService.selectJobList(job);
            return R.ok(new PageInfo<>(jobLogs));
        }
    }

    @PutMapping("/status")
    public R<?> updateStatus(@RequestBody Job job){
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
    public R<?> runJob(@RequestBody Job job) throws SchedulerException {
        boolean run = jobService.run(job);
        return run?R.ok():R.error("未查询到任务");
    }
}
