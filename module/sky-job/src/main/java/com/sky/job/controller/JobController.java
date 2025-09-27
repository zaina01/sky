package com.sky.job.controller;

import com.sky.job.domain.Job;
import com.sky.job.domain.R;
import com.sky.job.exception.ServiceException;
import com.sky.job.service.JobService;
import com.sky.loader.plugin.LibDetails;
import com.sky.loader.plugin.PluginLibLoader;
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
                jobService.updatePluginJar(file,path,libNameAndVersion);
            }else {
                if (!jobService.installPluginJar(file,path.resolve(libNameAndVersion.getLibVersion(),file.getOriginalFilename()))) return R.error();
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
}
