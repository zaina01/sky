package com.sky.job.loader;


import com.sky.base.service.TaskService;
import org.springframework.boot.loader.launch.Archive;
import org.springframework.boot.loader.launch.JarLauncher;
import org.springframework.boot.loader.launch.LaunchedClassLoader;
import org.springframework.boot.loader.net.protocol.Handlers;

import java.io.File;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Collection;

public class PluginJarLauncher extends JarLauncher {
    private TaskService taskService;
    private ClassLoader classLoader;
    protected PluginJarLauncher(Archive archive) throws Exception {
        super(archive);
    }

    public static PluginJarLauncher load(File pluginJarFile, String[] args) throws Exception {
        Archive archive = Archive.create(pluginJarFile);
        PluginJarLauncher pluginJarLauncher = new PluginJarLauncher(archive);
        pluginJarLauncher.launch(args);
        return pluginJarLauncher;
    }

    @Override
    protected void launch(String[] args) throws Exception {
        if (!isExploded()) {
            Handlers.register();
        }
        try {
            ClassLoader classLoader = createClassLoader(getClassPathUrls());
            String mainClassName = getMainClass();
            launch(classLoader, mainClassName, args);
            this.classLoader = classLoader;
        }catch (UncheckedIOException ex) {
            throw ex.getCause();
        }
    }

    @Override
    protected void launch(ClassLoader classLoader, String mainClassName, String[] args) throws Exception {
      Thread.currentThread().setContextClassLoader(classLoader);
        Class<?> ApplicationClass =classLoader.loadClass(mainClassName);
        Class<?> SpringApplicationClass = classLoader.loadClass("org.springframework.boot.SpringApplication");
        Object run = SpringApplicationClass.getDeclaredMethod("run", Class.class, String[].class).invoke(null,ApplicationClass, (Object) args);
        Class<?> beanFactoryClass = classLoader.loadClass("org.springframework.beans.factory.BeanFactory");
        Method getBean = beanFactoryClass.getDeclaredMethod("getBean", String.class);
        Object taskServiceImpl = getBean.invoke(run, "taskServiceImpl");
        this.classLoader=classLoader;
        this.taskService= (TaskService) taskServiceImpl;

    }
    @Override
    protected ClassLoader createClassLoader(Collection<URL> urls) throws Exception {
        return createClassLoader(urls.toArray(new URL[0]));
    }

    private ClassLoader createClassLoader(URL[] urls) {
        ClassLoader parent = getClass().getClassLoader().getParent();
        return new LaunchedClassLoader(isExploded(), getArchive(), urls, parent);
    }


    public ClassLoader getClassLoader() {
        return classLoader;
    }

    public void setClassLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    public TaskService getTaskService() {
        return taskService;
    }

    public void setTaskService(TaskService taskService) {
        this.taskService = taskService;
    }
}

