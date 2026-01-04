package com.sky.job.manager;

import com.sky.job.domain.PluginLoader;
import com.sky.job.plugin.PluginClassloader;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
@Component
public class PluginLoaderManager {
    private final ConcurrentHashMap<Long, ClassLoader> loaderMaps= new ConcurrentHashMap<>();

    public ClassLoader getLoader(long id) {
        return loaderMaps.get(id);
    }
    public boolean existsLoader(long id) {
        return loaderMaps.containsKey(id);
    }
    public void addLoader(long id, ClassLoader loader) {
        loaderMaps.put(id, loader);
    }
    public ClassLoader removeLoader(long id) {
        return loaderMaps.remove(id);
    }

    public void buildPluginLoader(PluginLoader pluginLoader,ClassLoader classLoader) {
        Long id = pluginLoader.getId();
        this.addLoader(id,classLoader);
        this.setPluginLoader(pluginLoader.getChildren(),classLoader);
    }
    private void setPluginLoader(List<PluginLoader> children,ClassLoader parentClassLoader) {
        if (children.isEmpty())return;
        for (PluginLoader pluginLoader : children) {
            Long id = pluginLoader.getId();
            ClassLoader classLoader=new PluginClassloader(parentClassLoader);
            this.addLoader(id,classLoader);
            this.setPluginLoader(pluginLoader.getChildren(),classLoader);
        }
    }
}
