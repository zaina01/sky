package com.sky.job.quartz;

import jakarta.annotation.PostConstruct;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {
    @Autowired
    private Scheduler scheduler;
    @Autowired
    private BaseJobListener baseJobListener;

    @PostConstruct
    public void addJobListenerToScheduler() throws SchedulerException {
        // 例如，注册为全局监听器
        scheduler.getListenerManager().addJobListener(baseJobListener);
    }
}
