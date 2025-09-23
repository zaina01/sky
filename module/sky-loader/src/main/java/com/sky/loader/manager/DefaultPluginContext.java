package com.sky.loader.manager;

import java.util.Map;

public class DefaultPluginContext implements PluginContext {
    private final Map<Class<?>, Object> services;
    public DefaultPluginContext(Map<Class<?>, Object> services) {
        this.services = services;
    }
    @Override
    public <T> T getService(Class<T> serviceType) {
        return serviceType.cast(services.get(serviceType));
    }

    @Override
    public void registerService(String name, Object service) {

    }
}
