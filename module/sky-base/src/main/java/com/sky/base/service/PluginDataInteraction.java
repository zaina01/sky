package com.sky.base.service;

public interface PluginDataInteraction {
    int insert(String pluginDataName,String key,String json);

    int update(String pluginDataName,String key,String json);

    int delete(String pluginDataName,String key);

    String select(String pluginDataName,String key);

    String selectAll(String pluginDataName);
}
