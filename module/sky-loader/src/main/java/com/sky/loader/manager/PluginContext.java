package com.sky.loader.manager;

public interface PluginContext {
    <T> T getService(Class<T> serviceType);
    void registerService(String name, Object service);
}
