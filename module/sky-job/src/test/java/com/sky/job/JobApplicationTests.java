package com.sky.job;

import com.sky.job.domain.Job;
import com.sky.job.domain.JobLog;
import com.sky.job.service.JobLogService;
import com.sky.job.service.JobService;
import org.junit.jupiter.api.Test;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
class JobApplicationTests {
    @Autowired
    private JobService jobService;
    @Autowired
    private JobLogService jobLogService;

    @Test
    void jobSelect(){
        List<Job> jobs = jobService.selectJobList();
        System.out.println(jobs);
    }
    @Test
    void jobAdd() {
//        Job job = new Job();
//        job.setJobName("test");
//        job.setJobStatus("0");
//        job.setConcurrent("0");
//        job.setCronExpression("*/5 * * * * ?");
//        job.setMisfirePolicy("0");
//        job.setRemark("备注");
//        job.setInvokeTarget("com.xx.class");
//        job.setCreateTime(LocalDateTime.now());
//        job.setUpdateTime(LocalDateTime.now());
//        job.setFilePath("1");
//        int i = jobService.insertJob(job);
//        System.out.println(i);
        System.out.println("1");
    }
    @Test
    void jobSelectById(){
        Job job = jobService.selectJobById(1L);
        System.out.println(job);
    }
    @Test
    void jobLogAdd(){
        JobLog jobLog=new JobLog();
        jobLog.setJobId(1L);
        jobLog.setJobName("test");
        jobLog.setJobMessage("test");
        jobLog.setStartTime(LocalDateTime.now());
        jobLogService.insertJobLog(jobLog);

    }
}
