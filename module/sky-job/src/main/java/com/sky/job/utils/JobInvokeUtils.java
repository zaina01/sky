package com.sky.job.utils;

import com.sky.base.service.LogMessage;
import com.sky.base.service.TaskService;
import com.sky.job.domain.Job;
import com.sky.job.manager.PluginManager;
import com.sky.job.plugin.PluginContainer;

import java.util.Map;

public class JobInvokeUtils {


    public static void invoke(Job job, LogMessage logMessage) {
        String invokeTarget = job.getInvokeTarget();
        System.out.println(job.getInvokeTarget());
        PluginManager pluginManager = SpringContextHolder.getBean(PluginManager.class);
        Map<String, PluginContainer> plugins = pluginManager.getPlugins();
        PluginContainer pluginContainer = plugins.get(invokeTarget);
        TaskService<?> taskService = pluginContainer.getPlugin();
        taskService.run(logMessage);
    }
}
