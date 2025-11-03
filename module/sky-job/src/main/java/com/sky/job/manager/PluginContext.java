package com.sky.job.manager;

public interface PluginContext {
    <T> T getService(Class<T> serviceType);
    void registerService(Class<?> clazz, Object service);
}
