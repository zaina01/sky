package com.sky.job.mapper;

import com.sky.job.domain.PluginDepend;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface PluginDependMapper {
    int insertPluginDepend(PluginDepend pluginDepend);

    int batchInsertPluginDepend(List<PluginDepend> pluginDepends);

    int deletePluginDependById(Long id);
    int deletePluginDependByIds(List<Long> ids);

    int updatePluginDependById(PluginDepend pluginDepend);

    PluginDepend selectPluginDependById(Long id);

    List<PluginDepend> selectPluginDependAll(PluginDepend pluginDepend);

    int selectCountByPluginLoaderId(Long pluginLoaderId);

    List<Long> selectPluginDependIdsByPluginLoaderIds(List<Long> pluginLoaderIds);

    int selectCountByArtifactAndLoaderId(PluginDepend pluginDepend);

    void clearDeleteFlagPluginDepend();
}
