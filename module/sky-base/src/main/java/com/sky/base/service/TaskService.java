package com.sky.base.service;


import java.util.List;

public interface TaskService<T> {
    void run(LogMessage logMessage);

    List<T> getAccounts();

    T getAccount(String id);

    boolean addAccount(T formData);

    boolean deleteAccount(String id);

    default boolean updateAccount(T formData) {
        return false;
    }

    default List<T> AccountsSummary() {
        return null;
    }
    void setPluginContext(PluginContext pluginContext);
    default void before(){}
    default void after(){}
    default void unloadPlugin(){}


}
