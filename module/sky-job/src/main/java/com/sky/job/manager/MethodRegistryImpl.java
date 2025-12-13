package com.sky.job.manager;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Component
public class MethodRegistryImpl implements MethodRegistry<String[],String> {
    private final Map<String, Function<String[], String>> methodMap = new ConcurrentHashMap<>();

//    public void registerMethod(String methodName){
//        if (methodName == null || methodName.isBlank()) {
//            throw new IllegalArgumentException("Method name cannot be null or blank");
//        }
//        methodMap.put(methodName,null);
//    }
    public void registerMethod(String methodName, Function<String[], String> function) {
        if (methodName == null || function == null) {
            throw new IllegalArgumentException("Method name and function cannot be null");
        }
        methodMap.put(methodName, function);
    }
    public Optional<Function<String[], String>> getMethod(String methodName) {
        return Optional.ofNullable(methodMap.get(methodName));
    }

    public boolean containsMethod(String methodName) {
        return methodMap.containsKey(methodName);
    }

    public void unregisterMethod(String methodName) {
        methodMap.remove(methodName);
    }

    public Set<String> getMethodNames() {
        return methodMap.keySet();
    }
}
