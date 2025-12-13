package com.sky.base.service;

import java.util.Optional;
import java.util.function.Function;

public interface PluginMethodRegistry {
    public void registerMethod(String methodName, Function<String[], String> function);
    public boolean containsMethod(String methodName);
    public Optional<Function<String[], String>> getMethod(String targetName,String methodName);
    public void unregisterMethod();
}
