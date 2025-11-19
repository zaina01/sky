package com.sky.base.service;

public interface PluginContext {
    <T> T getService(Class<T> serviceType);
    void registerService(Class<?> clazz, Object service);
}
