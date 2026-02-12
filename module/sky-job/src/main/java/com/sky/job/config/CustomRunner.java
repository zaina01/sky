package com.sky.job.config;

import com.sky.job.domain.Job;
import com.sky.job.domain.PluginDepend;
import com.sky.job.domain.PluginLoader;
import com.sky.job.manager.PluginLoaderManager;
import com.sky.job.plugin.PluginClassloader;
import com.sky.job.service.JobLogService;
import com.sky.job.service.JobService;
import com.sky.job.service.PluginDependService;
import com.sky.job.service.PluginLoaderService;
import com.sky.job.utils.QuartzUtils;
import org.quartz.Scheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.net.MalformedURLException;
import java.nio.file.Paths;
import java.util.List;

@Component
public class CustomRunner implements ApplicationRunner {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final Scheduler scheduler;
    private final JobService jobService;

    private final PluginLoaderService pluginLoaderService;
    private final PluginDependService pluginDependService;
    private final PluginLoaderManager pluginLoaderManager;
    private final JobLogService jobLogService;

    CustomRunner(Scheduler scheduler, JobService jobService, PluginLoaderService pluginLoaderService,
                 PluginDependService pluginDependService, PluginLoaderManager pluginLoaderManager, JobLogService jobLogService) {
        this.scheduler = scheduler;
        this.jobService = jobService;
        this.pluginLoaderService = pluginLoaderService;
        this.pluginDependService = pluginDependService;
        this.pluginLoaderManager = pluginLoaderManager;
        this.jobLogService = jobLogService;
    }

    @Override
    public void run(ApplicationArguments args) {
        this.clearDeleteFlagPluginDepend();
        this.initializePluginLoader();
        this.initializePluginDepend();
        this.resetJobExecutedStatusAndLogStatus();
        this.initializeJob();
    }

    public void resetJobExecutedStatusAndLogStatus() {
        logger.info("开始重置任务和日志异常状态");
        int executedStatus = jobService.resetExecutedStatus();
        int resetStatus = jobLogService.resetStatus();
        logger.info("重置任务和日志异常状态完成 处理了JobExecutedStatus{}个,LogStatus{}个", executedStatus, resetStatus);
    }

    public void initializeJob() {
        try {
            scheduler.clear();
            List<Job> jobs = jobService.selectJobList(new Job());

            for (Job job : jobs) {
                Long pluginLoaderId = job.getPluginLoaderId();
                ClassLoader loader = pluginLoaderManager.getLoader(pluginLoaderId);
                jobService.loadPluginJar(job, Paths.get(job.getFilePath()), loader);
                QuartzUtils.createQuartzJob(scheduler, job);
                logger.info("初始化创建任务:{}", job.getJobName());
            }
        } catch (Exception e) {
            logger.error("初始化创建任异常{}", e.getMessage(), e);
        }
    }

    public void initializePluginLoader() {
        logger.info("开始初始化类加载器");
        PluginLoader pluginRootLoader = pluginLoaderService.findRootLoader();
        if (pluginRootLoader == null) {
            pluginRootLoader = new PluginLoader();
            pluginRootLoader.setName("根类加载器");
            pluginRootLoader.setParentId(0L);
            pluginLoaderService.initializePluginRootLoader(pluginRootLoader);
        }
        this.initializeInsetApplicationLib(pluginRootLoader);
        PluginLoader tree = pluginLoaderService.getTree();
        ClassLoader classLoader = ApplicationRunner.class.getClassLoader();
        pluginLoaderManager.buildPluginLoader(tree, new PluginClassloader(classLoader));
        logger.info("类加载器加载完毕");
    }
    public void initializeInsetApplicationLib(PluginLoader pluginLoader) {
        pluginDependService.initializeInsetApplicationLib(pluginLoader);
    }

    public void clearDeleteFlagPluginDepend() {
        logger.info("开始清理要删除的依赖");
        pluginDependService.clearDeleteFlagPluginDepend();
        logger.info("要删除的依赖清理完毕");

    }

    public void initializePluginDepend() {
        logger.info("开始加载依赖");
        try {
            List<PluginDepend> dependsAndDetail = pluginDependService.getDependsAndDetail();
            pluginDependService.loadPluginDepend(dependsAndDetail);
        } catch (MalformedURLException e) {
            logger.error("initializePluginDepend异常:{}", e.getMessage(), e);
        }
        logger.info("依赖加载完毕");
    }
}
