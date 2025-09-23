package com.sky.loader.plugin;



import com.sky.base.service.TaskService;
import org.springframework.context.support.GenericApplicationContext;

import java.lang.ref.WeakReference;

public class PluginContainer {
    private final WeakReference<TaskService> plugin;
    private GenericApplicationContext context;
    private final WeakReference<ClassLoader> classLoader;

    public PluginContainer(TaskService plugin, GenericApplicationContext context, ClassLoader classLoader) {
        this.plugin = new WeakReference<>(plugin);
        this.context = context;
        this.classLoader = new WeakReference<>(classLoader);
    }

    public TaskService getPlugin() {
        return plugin.get();
    }

    public GenericApplicationContext getContext() {
        return context;
    }

    public ClassLoader getClassLoader() {
        return classLoader.get();
    }

    public void setContext(GenericApplicationContext context) {
        this.context = context;
    }
}
