package com.sky.job.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.job.domain.Job;
import com.sky.job.domain.PluginInfo;
import com.sky.job.domain.R;
import com.sky.job.service.JobService;
import com.sky.job.utils.JarFileSystemReader;
import org.quartz.SchedulerException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/job")
public class JobController {

    private final JobService jobService;




    public JobController(JobService jobService) {
        this.jobService = jobService;
    }
    @PostMapping("/install")
    public R addJob(@RequestParam("file") MultipartFile file) throws SchedulerException {
        if (file.isEmpty()){
            return R.error("请选择文件上传");
        }
        try {
            Path path = jobService.resolve(file);
            if (Files.exists(path)) {
                jobService.updatePluginJar(file,path);
            }else {
                if (!jobService.installPluginJar(file,path)) return R.error();
            }
            return R.ok();
        }catch (IOException e){
            e.printStackTrace();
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
    public  R deleteJob(@PathVariable Long id) throws SchedulerException, IOException {
        boolean i = jobService.deleteJobById(id);
        if (i)return R.ok();
        return R.error();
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
    public R selectJobList(){
        List<Job> jobs = jobService.selectJobList();
        return R.ok(jobs);
    }
}
