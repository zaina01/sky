package com.sky.job.manager;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.sky.base.service.JsonConverter;
import com.sky.base.service.PluginContext;
import com.sky.base.service.PluginDataInteraction;
import com.sky.base.service.TaskService;
import com.sky.job.domain.Job;
import com.sky.job.plugin.PluginClassloader;
import com.sky.job.plugin.PluginContainer;
import com.sky.job.service.PluginDataService;
import com.sky.job.service.impl.JacksonConverter;
import com.sky.job.service.impl.PluginDataInteractionImpl;
import com.sky.job.utils.SpringContextHolder;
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
    public synchronized void loadPlugin(Job job, URL jarUrl){
        String pluginMain=job.getInvokeTarget();
        if (plugins.containsKey(pluginMain)) {
            throw new IllegalStateException("Plugin already loaded: " + pluginMain);
        }
        PluginDataService pluginDataService = SpringContextHolder.getBean(PluginDataService.class);
        PluginDataInteraction pluginDataInteraction = new PluginDataInteractionImpl(pluginDataService,job.getJobId());
        // 创建独立类加载器
        PluginContext defaultPluginContext = new DefaultPluginContext();
        defaultPluginContext.registerService(PluginDataInteraction.class, pluginDataInteraction);
//        File jarFile = new File(jarPath);

        ClassLoader pluginClassLoader = new PluginClassloader(jarUrl, PluginManager.class.getClassLoader());
        Class<?> PluginClass = null;
        try {
            PluginClass = pluginClassLoader.loadClass(pluginMain);
            ObjectMapper mapper = new ObjectMapper();
            TypeFactory defaultInstance = TypeFactory.createDefaultInstance();
            mapper.setTypeFactory(defaultInstance);
            JacksonConverter jacksonConverter = new JacksonConverter(mapper);
            defaultPluginContext.registerService(JsonConverter.class, jacksonConverter);
            TaskService<?> taskService = (TaskService<?>) PluginClass.getDeclaredConstructor(PluginContext.class).newInstance(defaultPluginContext);
            Type[] genericInterfaces = taskService.getClass().getGenericInterfaces();
            ParameterizedType parameterizedType = (ParameterizedType) genericInterfaces[0];
            Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
            Class<?> dataType=(Class<?>) actualTypeArguments[0];
            // 保存插件引用
            plugins.put(pluginMain, new PluginContainer(taskService, pluginClassLoader,defaultPluginContext,dataType,jacksonConverter));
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
                    System.out.println("类加载器已被GC回收，其所加载的类可能已被卸载。");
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
