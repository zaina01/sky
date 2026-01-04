package com.sky.job.service;

import com.sky.job.domain.PluginDepend;
import com.sky.job.domain.R;

import java.net.MalformedURLException;
import java.util.List;

public interface PluginDependService {
    int insertPluginDepend(PluginDepend pluginDepend);
    int batchInsertPluginDepend(List<PluginDepend> pluginDepends);

    int deletePluginDependById(Long id);

    int deletePluginDependByIds(List<Long> ids);


    PluginDepend selectPluginDependById(Long id);

    List<PluginDepend> selectPluginDependAll(PluginDepend pluginDepend);

    List<Long> selectPluginDependIdsByPluginLoaderIds(List<Long> pluginLoaderIds);

    R installPluginDepend(PluginDepend pluginDepend);

    List<PluginDepend> getDependsAndDetail();

    void loadPluginDepend(List<PluginDepend> dependsAndDetail) throws MalformedURLException;

    void clearDeleteFlagPluginDepend();
}
