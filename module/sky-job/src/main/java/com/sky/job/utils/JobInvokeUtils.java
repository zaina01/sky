package com.sky.job.utils;

import com.sky.base.service.LogMessage;
import com.sky.base.service.TaskService;
import com.sky.job.domain.Job;
import com.sky.loader.manager.PluginManager;
import com.sky.loader.plugin.PluginContainer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public class JobInvokeUtils {


    public static void invoke(Job job, LogMessage logMessage) {
        String invokeTarget = job.getInvokeTarget();
        System.out.println(job.getInvokeTarget());
        PluginManager pluginManager = SpringContextHolder.getBean(PluginManager.class);
        Map<String, PluginContainer> plugins = pluginManager.getPlugins();
        PluginContainer pluginContainer = plugins.get(invokeTarget);
        TaskService taskService = pluginContainer.getPlugin();

        System.out.println("invoke方法运行!!!!");
        System.out.println("Thread.currentThread().getContextClassLoader()==>"+Thread.currentThread().getContextClassLoader());
        System.out.println("TaskServiceImpl====>"+taskService.getClass().getClassLoader());
        System.out.println("TaskService====>"+TaskService.class.getClassLoader());
        System.out.println("logMessageImpl===>"+logMessage.getClass().getClassLoader());
        System.out.println("logMessage===>"+LogMessage.class.getClassLoader());
        taskService.run(logMessage);
        taskService.getAccounts(logMessage);
        System.out.println("invoke方法运行结束");
    }
}
