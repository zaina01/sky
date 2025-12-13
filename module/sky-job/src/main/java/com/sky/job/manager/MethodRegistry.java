package com.sky.job.manager;

import java.util.Optional;
import java.util.function.Function;

public interface MethodRegistry<T,R> {
    void registerMethod(String methodName, Function<T, R> function);

    Optional<Function<T, R>> getMethod(String methodName);

    boolean  containsMethod(String methodName);
}
