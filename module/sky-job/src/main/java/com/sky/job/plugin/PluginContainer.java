package com.sky.job.plugin;


import com.sky.base.service.PluginContext;
import com.sky.base.service.PluginMethodRegistry;
import com.sky.base.service.TaskService;
import io.github.zaina01.request.json.Json;

import java.lang.ref.WeakReference;

public class PluginContainer {
    private TaskService<?> plugin;
    private final WeakReference<ClassLoader> classLoader;
    private PluginContext pluginContext;
    private final WeakReference<Class<?>> dataType;

    public PluginContainer(TaskService<?> plugin, ClassLoader classLoader, PluginContext pluginContext, Class<?> dataType) {
        this.plugin = plugin;
        this.classLoader = new WeakReference<>(classLoader);
        this.pluginContext = pluginContext;
        this.dataType = new WeakReference<>(dataType);
    }

    public TaskService<?> getPlugin() {
        return plugin;
    }

    public ClassLoader getClassLoader() {
        return classLoader.get();
    }

    public PluginContext getPluginContext() {
        return pluginContext;
    }

    public Class<?> getDataType() {
        return dataType.get();
    }


    public void clear() {
        Json.clearCaches();
        this.plugin.unloadPlugin();
        this.plugin = null;
        this.pluginContext.getService(PluginMethodRegistry.class).unregisterMethod();
        this.pluginContext = null;
    }
}

//public class PluginContainer {
//    private final WeakReference<TaskService<?,?>> plugin;
//    private final WeakReference<ClassLoader> classLoader;
//    private final WeakReference<PluginContext>  pluginContext;
//    private final WeakReference<Class<?>> dataType;
//    private final WeakReference<Class<?>> idType;
//    private final WeakReference<ObjectMapper>  mapper;
//    public PluginContainer(TaskService<?,?> plugin, ClassLoader classLoader, PluginContext pluginContext, Class<?> dataType, Class<?> idType, ObjectMapper mapper) {
//        this.plugin = new WeakReference<>(plugin);
//        this.classLoader = new WeakReference<>(classLoader);
//        this.pluginContext = new WeakReference<>(pluginContext);
//        this.dataType = new WeakReference<>(dataType);
//        this.idType = new WeakReference<>(idType);
//        this.mapper = new WeakReference<>(mapper);
//    }
//
//    public TaskService<?,?> getPlugin() {
//        return plugin.get();
//    }
//
//
//    public ClassLoader getClassLoader() {
//        return classLoader.get();
//    }
//    public PluginContext getPluginContext() {
//        return pluginContext.get();
//    }
//
//    public Class<?> getDataType() {
//        return dataType.get();
//    }
//
//    public Class<?> getIdType() {
//        return idType.get();
//    }
//    public ObjectMapper getMapper() {
//        return mapper.get();
//    }
//}
