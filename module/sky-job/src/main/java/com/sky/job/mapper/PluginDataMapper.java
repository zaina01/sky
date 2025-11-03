package com.sky.job.mapper;

import com.sky.job.domain.PluginData;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PluginDataMapper {
    int insertPluginData(PluginData pluginData);

    int deletePluginDataById(Long id);

    int updatePluginData(PluginData pluginData);
    int updatePluginDataByPlugin(PluginData pluginData);

    PluginData selectPluginDataById(Long id);
    PluginData selectPluginDataByPlugin(PluginData pluginData);

    List<PluginData> selectPluginDataList(PluginData  pluginData);


}
