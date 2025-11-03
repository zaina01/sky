package com.sky.job.service.impl;

import com.sky.base.service.PluginDataInteraction;
import com.sky.job.domain.PluginData;
import com.sky.job.exception.ServiceException;
import com.sky.job.service.PluginDataService;

import java.util.List;

public class PluginDataInteractionImpl implements PluginDataInteraction {
    private final PluginDataService pluginDataService;
    private final Long JobId;


    public PluginDataInteractionImpl(PluginDataService pluginDataService, Long JobId) {
        this.pluginDataService = pluginDataService;
        this.JobId = JobId;
    }
    @Override
    public int insert(String pluginDataName, String key, String json) {
        PluginData pluginData = new PluginData();
        pluginData.setJobId(this.JobId);
        pluginData.setPluginDataName(pluginDataName);
        pluginData.setPluginKey(key);
        pluginData.setJson(json);
        return pluginDataService.insertPluginData(pluginData);
    }

    @Override
    public int update(String pluginDataName, String key, String json) {
        PluginData pluginData = this.getPluginData(pluginDataName, key);
        pluginData.setJson(json);
        return pluginDataService.updatePluginDataByPlugin(pluginData);
    }

    @Override
    public int delete(String pluginDataName, String key) {
        PluginData pluginData = this.getPluginData(pluginDataName, key);
        return pluginDataService.deletePluginDataById(pluginData.getId());
    }

    @Override
    public String select(String pluginDataName, String key) {
        PluginData pluginData = this.getPluginData(pluginDataName, key);
        return pluginData.getJson();
    }

    @Override
    public String selectAll(String pluginDataName) {
        PluginData pluginData = new PluginData();
        pluginData.setJobId(this.JobId);
        pluginData.setPluginDataName(pluginDataName);
        List<PluginData> pluginDataList = pluginDataService.selectPluginDataList(pluginData);
        List<String> list = pluginDataList.stream().map(PluginData::getJson).toList();
        if (list.isEmpty()) {
            return "[]";
        }
        return "["+String.join(",", list)+"]";
    }
    public PluginData getPluginData(String pluginDataName, String key){
        PluginData pluginData = new PluginData();
        pluginData.setJobId(this.JobId);
        pluginData.setPluginDataName(pluginDataName);
        pluginData.setPluginKey(key);
        PluginData data = pluginDataService.selectPluginDataByPlugin(pluginData);
        if (data == null){
            throw new ServiceException("未查到到数据pluginData");
        }
        return data;
    }
}
