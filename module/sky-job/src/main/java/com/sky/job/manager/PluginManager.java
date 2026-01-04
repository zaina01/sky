package com.sky.job.manager;


import com.sky.base.service.PluginContext;
import com.sky.base.service.PluginDataInteraction;
import com.sky.base.service.PluginMethodRegistry;
import com.sky.base.service.TaskService;
import com.sky.job.domain.Job;
import com.sky.job.plugin.PluginClassloader;
import com.sky.job.plugin.PluginContainer;
import com.sky.job.service.PluginDataService;
import com.sky.job.service.impl.PluginDataInteractionImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PluginManager implements ApplicationContextAware {
    private ApplicationContext mainContext;
    private final Map<String, PluginContainer> plugins = new ConcurrentHashMap<>();
    private final Map<Class<?>, Object> sharedServices = new ConcurrentHashMap<>();
    private final Logger logger = LoggerFactory.getLogger(PluginManager.class);
    private final MethodRegistryImpl methodRegistry;

    public PluginManager(MethodRegistryImpl methodRegistry) {
        this.methodRegistry = methodRegistry;
    }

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
    public synchronized void loadPlugin(Job job, URL jarUrl,ClassLoader loader){
        String pluginMain=job.getInvokeTarget();
        if (plugins.containsKey(pluginMain)) {
            throw new IllegalStateException("Plugin already loaded: " + pluginMain);
        }
        PluginDataService pluginDataService = mainContext.getBean(PluginDataService.class);
        PluginDataInteraction pluginDataInteraction = new PluginDataInteractionImpl(pluginDataService,job.getJobId());
        // 创建独立类加载器
        PluginContext defaultPluginContext = new DefaultPluginContext();
        defaultPluginContext.registerService(PluginDataInteraction.class, pluginDataInteraction);
        PluginMethodRegistry pluginMethodRegistry =new PluginMethodRegistryImpl(methodRegistry, pluginMain);
        defaultPluginContext.registerService(PluginMethodRegistry.class, pluginMethodRegistry);
//        File jarFile = new File(jarPath);

        ClassLoader pluginClassLoader = new PluginClassloader(jarUrl, loader);
        Class<?> PluginClass = null;
        try {
            PluginClass = pluginClassLoader.loadClass(pluginMain);
            TaskService<?> taskService = (TaskService<?>) PluginClass.getDeclaredConstructor().newInstance();
            taskService.before();
            taskService.setPluginContext(defaultPluginContext);
            Type[] genericInterfaces = taskService.getClass().getGenericInterfaces();
            ParameterizedType parameterizedType = (ParameterizedType) genericInterfaces[0];
            Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
            Class<?> dataType=(Class<?>) actualTypeArguments[0];
            taskService.after();
            // 保存插件引用
            plugins.put(pluginMain, new PluginContainer(taskService, pluginClassLoader,defaultPluginContext,dataType));
        } catch (Exception e) {
            try {
                ((URLClassLoader) pluginClassLoader).close();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException(e);
        }
    }

    // 卸载插件
    public synchronized boolean unloadPlugin(String pluginMain) {
        PluginContainer container = plugins.remove(pluginMain);
        if (container != null) {
            try {
//                if (container.getPlugin() != null) {
//                    container.unloadPlugin();
//                }
                // 关闭类加载器
                URLClassLoader classLoader = (URLClassLoader) container.getClassLoader();
                if (Thread.currentThread().getContextClassLoader() == classLoader) {
                    Thread.currentThread().setContextClassLoader(classLoader.getParent());
                }
                container.clear();
                classLoader.close();
                classLoader = null;
                System.gc();
                Thread.sleep(500);
                if (container.getClassLoader() == null) {
                    logger.info("类加载器已被GC回收，其所加载的类可能已被卸载。");
                    return true;
                }
                return false;
            } catch (Exception e) {
                throw new RuntimeException("Failed to unload plugin: " + pluginMain, e);
            }
        }
        return false;
    }

}
