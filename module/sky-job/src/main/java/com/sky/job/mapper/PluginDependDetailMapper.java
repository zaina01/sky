package com.sky.job.mapper;

import com.sky.job.domain.PluginDependDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface PluginDependDetailMapper {
    int insertPluginDependDetail(PluginDependDetail pluginDependDetail);

    int batchInsertPluginDependDetail(List<PluginDependDetail> pluginDependDetails);
    int initializeInsertPluginDependDetail(List<PluginDependDetail> pluginDependDetails);

    int deletePluginDependDetailById(Long id);
    int deletePluginDependDetailByIds(List<Long> ids);

    PluginDependDetail selectPluginDependDetailById(Long id);

    List<PluginDependDetail> selectPluginDependDetails(PluginDependDetail pluginDependDetail);

    List<PluginDependDetail> selectPluginDependDetailByDependIds(List<Long> dependIds);
    List<PluginDependDetail> selectPluginDependDetailNoDeleteByDependIds(List<Long> dependIds);

    int  updatePluginDependDetailById(PluginDependDetail pluginDependDetail);

    int selectCountByDependId(Long dependId);

    int deletePluginDependDetailByDependId(Long dependId);

    int clearDeleteFlagPluginDependDetail();

    int updatePluginDependDetailByDependId(Long dependId);
}
