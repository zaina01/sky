package com.sky.job.config;

import com.sky.job.domain.Job;
import com.sky.job.service.JobService;
import com.sky.job.utils.QuartzUtils;
import org.quartz.Scheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Paths;
import java.util.List;

@Component
public class CustomRunner  implements ApplicationRunner {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final Scheduler scheduler;
    private final JobService jobService;
    CustomRunner(Scheduler scheduler, JobService jobService) {
        this.scheduler = scheduler;
        this.jobService = jobService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
//        PluginLibLoader.putApplicationLib(CustomRunner.class.getClassLoader());
        scheduler.clear();
        List<Job> jobs = jobService.selectJobList(new Job());
        for (Job job : jobs) {
            try {
                jobService.loadPluginJar(job, Paths.get(job.getFilePath()));
                QuartzUtils.createQuartzJob(scheduler,job);
                System.out.println("初始化创建任务:"+job.getJobName());
            }catch (Exception e){
                logger.error(e.getMessage());
            }


        }
    }
}
