package com.sky.job.service.impl;

import com.sky.job.domain.PluginData;
import com.sky.job.mapper.PluginDataMapper;
import com.sky.job.service.PluginDataService;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class PluginDataServiceImpl implements PluginDataService {

    private final PluginDataMapper pluginDataMapper;

    PluginDataServiceImpl(PluginDataMapper pluginDataMapper) {
        this.pluginDataMapper = pluginDataMapper;
    }

    @Override
    public int insertPluginData(PluginData pluginData) {
        return pluginDataMapper.insertPluginData(pluginData);
    }

    @Override
    public int deletePluginDataById(Long id) {
        return pluginDataMapper.deletePluginDataById(id);
    }

    @Override
    public int updatePluginData(PluginData pluginData) {
        return pluginDataMapper.updatePluginData(pluginData);
    }

    @Override
    public int updatePluginDataByPlugin(PluginData pluginData) {
        return pluginDataMapper.updatePluginDataByPlugin(pluginData);
    }

    @Override
    public PluginData selectPluginDataById(Long id) {
        return pluginDataMapper.selectPluginDataById(id);
    }

    @Override
    public PluginData selectPluginDataByPlugin(PluginData pluginData) {
        return pluginDataMapper.selectPluginDataByPlugin(pluginData);
    }

    @Override
    public List<PluginData> selectPluginDataList(PluginData pluginData) {
        return pluginDataMapper.selectPluginDataList(pluginData);
    }

}
