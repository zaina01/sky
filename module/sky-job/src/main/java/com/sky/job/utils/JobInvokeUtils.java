package com.sky.job.utils;

import com.sky.base.service.LogMessage;
import com.sky.base.service.TaskService;
import com.sky.job.domain.Job;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

public class JobInvokeUtils {


    public static void invoke(Job job, LogMessage logMessage) {
        String invokeTarget = job.getInvokeTarget();
        System.out.println(job.getInvokeTarget());
        System.out.println(PluginUtils.getTaskServiceMap(job.getInvokeTarget()));
        TaskService taskService = PluginUtils.getTaskServiceMap(invokeTarget);
        System.out.println("invoke方法运行!!!!");
        System.out.println("Thread.currentThread().getContextClassLoader()==>"+Thread.currentThread().getContextClassLoader());
        System.out.println("TaskServiceImpl====>"+taskService.getClass().getClassLoader());
        System.out.println("TaskService====>"+TaskService.class.getClassLoader());
        System.out.println("logMessageImpl===>"+logMessage.getClass().getClassLoader());
        System.out.println("logMessage===>"+LogMessage.class.getClassLoader());

        System.out.println("invoke方法运行结束");
    }
}
