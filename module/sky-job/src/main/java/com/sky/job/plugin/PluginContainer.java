package com.sky.job.plugin;


import com.sky.base.service.JsonConverter;
import com.sky.base.service.TaskService;
import com.sky.base.service.PluginContext;

import java.lang.ref.WeakReference;

public class PluginContainer {
    private TaskService<?> plugin;
    private final WeakReference<ClassLoader> classLoader;
    private PluginContext pluginContext;
    private final WeakReference<Class<?>> dataType;
    private JsonConverter jsonConverter;

    public PluginContainer(TaskService<?> plugin, ClassLoader classLoader, PluginContext pluginContext, Class<?> dataType, JsonConverter jsonConverter) {
        this.plugin = plugin;
        this.classLoader = new WeakReference<>(classLoader);
        this.pluginContext = pluginContext;
        this.dataType = new WeakReference<>(dataType);
        this.jsonConverter = jsonConverter;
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

    public JsonConverter getJsonConverter() {
        return jsonConverter;
    }

    public void clear() {
        this.jsonConverter.clearCache();
        this.plugin.unloadPlugin();
        this.plugin = null;
        this.pluginContext = null;
        this.jsonConverter = null;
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
