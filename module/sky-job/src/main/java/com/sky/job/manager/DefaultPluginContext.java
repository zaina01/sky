package com.sky.job.manager;

import com.sky.base.service.PluginContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultPluginContext implements PluginContext {
    private final Map<Class<?>, Object> services=new ConcurrentHashMap<>();
    @Override
    public <T> T getService(Class<T> serviceType) {
        return serviceType.cast(services.get(serviceType));
    }

    @Override
    public void registerService(Class<?> clazz, Object service) {
        services.put(clazz,service);
    }
}
