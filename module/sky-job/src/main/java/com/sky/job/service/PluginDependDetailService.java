package com.sky.job.service;

import com.sky.job.domain.PluginDependDetail;

import java.util.List;

public interface PluginDependDetailService {
    List<PluginDependDetail> selectPluginDependDetailByDependIds(List<Long> dependIds);
    List<PluginDependDetail> selectPluginDependDetailNoDeleteByDependIds(List<Long> dependIds);

    int batchInsertPluginDependDetail(List<PluginDependDetail> pluginDependDetails);

    int selectCountByDependId(Long dependId);

    int deletePluginDependDetailById(Long id);

    List<PluginDependDetail> selectPluginDependDetails(PluginDependDetail pluginDependDetail);

    int  updatePluginDependDetailById(PluginDependDetail pluginDependDetail);

    /**
     * 根据dependId 更新deleteFlag状态
     * @param dependId 依赖id
     * @return 影响行数
     */
    int updatePluginDependDetailByDependId(Long dependId);

    /**
     * 根据dependId 删除DependDetail
     * @param dependId
     * @return
     */
    int deletePluginDependDetailByDependId(Long dependId);

    int deletePluginDependDetailByIds(List<Long> ids);

    int clearDeleteFlagPluginDependDetail();

    int initializeInsertPluginDependDetail(List<PluginDependDetail> pluginDependDetails);
}
