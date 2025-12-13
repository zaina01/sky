package com.sky.job.manager;

import com.sky.base.service.PluginMethodRegistry;

import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

public class PluginMethodRegistryImpl implements PluginMethodRegistry {
    private final MethodRegistryImpl methodRegistry;
    private final String pluginMain;

    public PluginMethodRegistryImpl(MethodRegistryImpl methodRegistry, String pluginMain) {
        this.methodRegistry = methodRegistry;
        this.pluginMain = pluginMain;
    }

    public void registerMethod(String methodName, Function<String[], String> function) {
        if (methodName == null || methodName.isBlank() || function == null) {
            throw new IllegalArgumentException("Method name and function cannot be null");
        }
        methodRegistry.registerMethod(String.format("%s:%s", pluginMain, methodName), function);
    }

    public boolean containsMethod(String methodName) {
        if (methodName == null || methodName.isBlank()) {
            throw new IllegalArgumentException("Method name cannot be null");
        }
        return methodRegistry.containsMethod(String.format("%s:%s", pluginMain, methodName));
    }

    public Optional<Function<String[], String>>  getMethod(String targetName,String methodName) {
        return methodRegistry.getMethod(String.format("%s:%s", targetName, methodName));
    }

    public void unregisterMethod() {
        Set<String> methodNames = methodRegistry.getMethodNames();
        methodNames.forEach(methodName -> {
            if (methodName.startsWith(pluginMain)) methodRegistry.unregisterMethod(methodName);
        });
    }
}
