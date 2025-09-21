package com.sky.job.utils;

import com.sky.base.service.TaskService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PluginUtils {
    private static Map<String, TaskService> taskServiceMap = new ConcurrentHashMap<>();

    public static TaskService getTaskServiceMap(String taskClass) {
        return taskServiceMap.get(taskClass);
    }
    public static TaskService setTaskService(String taskClass,TaskService taskService) {
        System.out.println("setTaskService:==>"+taskClass+"===>"+taskService.toString());
        return taskServiceMap.put(taskClass, taskService);
    }
    public static void removeTaskService(String taskClass){
        taskServiceMap.remove(taskClass);
    }
}
