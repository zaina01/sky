package com.sky.job.service;

import com.sky.job.domain.PluginData;

import java.util.List;

public interface PluginDataService {
    int insertPluginData(PluginData pluginData);

    int deletePluginDataById(Long id);

    int updatePluginData(PluginData pluginData);
    int updatePluginDataByPlugin(PluginData pluginData);

    PluginData selectPluginDataById(Long id);
    PluginData selectPluginDataByPlugin(PluginData pluginData);
    List<PluginData> selectPluginDataList(PluginData  pluginData);
}
