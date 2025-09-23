package com.sky.loader.manager;


import com.sky.base.service.TaskService;
import com.sky.loader.plugin.PluginContainer;
import com.sky.loader.plugin.PluginJarLauncher;
import org.springframework.boot.loader.net.protocol.jar.JarUrlClassLoader;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PluginManager implements ApplicationContextAware {
    private ApplicationContext mainContext;
    private final Map<String, PluginContainer> plugins = new ConcurrentHashMap<>();
    private final Map<Class<?>, Object> sharedServices = new ConcurrentHashMap<>();

    public Map<String, PluginContainer> getPlugins() {
        return plugins;
    }

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) {
        this.mainContext = applicationContext;
    }
    // 暴露服务给插件
    public <T> void exposeService(Class<T> serviceType, T service) {
        sharedServices.put(serviceType, service);
    }
    // 加载插件
    public synchronized void loadPlugin(String pluginMain, File jarFile) throws Exception {
        if (plugins.containsKey(pluginMain)) {
            throw new IllegalStateException("Plugin already loaded: " + pluginMain);
        }

        // 创建独立类加载器
//        File jarFile = new File(jarPath);
        PluginJarLauncher load = PluginJarLauncher.load(jarFile);
        ClassLoader pluginClassLoader = load.getClassLoader();
        System.out.println(load.getResult());
        // 创建子容器
        AnnotationConfigApplicationContext pluginContext = new AnnotationConfigApplicationContext();
        pluginContext.setClassLoader(pluginClassLoader);
        pluginContext.setParent(mainContext);
        //查找插件主类
        String main = load.getMainClass();
        // 查找插件实现类
        Class<?> pluginMainClass = pluginClassLoader.loadClass(pluginMain);
        Class<?> mainClass = pluginClassLoader.loadClass(main);

        // 注册共享服务
        pluginContext.getBeanFactory().registerSingleton("pluginContext",
                new DefaultPluginContext(sharedServices));
        pluginContext.register(mainClass);
        // 初始化容器
        pluginContext.refresh();

        // 启动插件
        TaskService taskService = (TaskService) pluginContext.getBean(pluginMainClass);
        // 保存插件引用
        plugins.put(pluginMain, new PluginContainer(taskService, pluginContext, pluginClassLoader));
    }
    // 卸载插件
    public synchronized void unloadPlugin(String pluginMain) {
        PluginContainer container = plugins.remove(pluginMain);
        if (container != null) {
            try {
                GenericApplicationContext context = container.getContext();
                if (context != null) {
                    context.close();
                    context.setClassLoader(null);
                }
                container.setContext(null);
                // 关闭类加载器
                JarUrlClassLoader classLoader = (JarUrlClassLoader) container.getClassLoader();
                classLoader.clearCache();

                if (Thread.currentThread().getContextClassLoader()==classLoader) {
                    Thread.currentThread().setContextClassLoader(classLoader.getParent());
                }
                classLoader.close();
                classLoader=null;
                System.gc();
                Thread.sleep(1000);
            } catch (Exception e) {
                throw new RuntimeException("Failed to unload plugin: " + pluginMain, e);
            }
        }
    }

}
