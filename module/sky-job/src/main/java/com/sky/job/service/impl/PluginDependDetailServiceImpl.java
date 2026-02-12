package com.sky.job.service.impl;

import com.sky.job.domain.PluginDependDetail;
import com.sky.job.exception.ServiceException;
import com.sky.job.mapper.PluginDependDetailMapper;
import com.sky.job.service.PluginDependDetailService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PluginDependDetailServiceImpl implements PluginDependDetailService {

    private final PluginDependDetailMapper pluginDependDetailMapper;

    public  PluginDependDetailServiceImpl(PluginDependDetailMapper pluginDependDetailMapper) {
        this.pluginDependDetailMapper = pluginDependDetailMapper;
    }

    @Override
    public List<PluginDependDetail> selectPluginDependDetailByDependIds(List<Long> dependIds) {
        return pluginDependDetailMapper.selectPluginDependDetailByDependIds(dependIds);
    }

    @Override
    public List<PluginDependDetail> selectPluginDependDetailNoDeleteByDependIds(List<Long> dependIds) {
        return pluginDependDetailMapper.selectPluginDependDetailNoDeleteByDependIds(dependIds);
    }

    @Override
    public int batchInsertPluginDependDetail(List<PluginDependDetail> pluginDependDetails) {
        return pluginDependDetailMapper.batchInsertPluginDependDetail(pluginDependDetails);
    }

    @Override
    public int selectCountByDependId(Long dependId) {
        return pluginDependDetailMapper.selectCountByDependId(dependId);
    }

    @Override
    public int deletePluginDependDetailById(Long id) {
        PluginDependDetail pluginDependDetail = pluginDependDetailMapper.selectPluginDependDetailById(id);
        if (pluginDependDetail == null) return 0;
        if ("1".equals(pluginDependDetail.getDeleteFlag())) return 0;
        if ("3".equals(pluginDependDetail.getDeleteFlag())) throw new ServiceException("已锁定不允许删除");
        pluginDependDetail.setDeleteFlag("1");
        return pluginDependDetailMapper.updatePluginDependDetailById(pluginDependDetail);
    }

    @Override
    public List<PluginDependDetail> selectPluginDependDetails(PluginDependDetail pluginDependDetail) {
        return pluginDependDetailMapper.selectPluginDependDetails(pluginDependDetail);
    }

    @Override
    public int updatePluginDependDetailById(PluginDependDetail pluginDependDetail) {
        return pluginDependDetailMapper.updatePluginDependDetailById(pluginDependDetail);
    }

    @Override
    public int updatePluginDependDetailByDependId(Long dependId) {
        return pluginDependDetailMapper.updatePluginDependDetailByDependId(dependId);
    }

    @Override
    public int deletePluginDependDetailByDependId(Long dependId) {
        return pluginDependDetailMapper.deletePluginDependDetailByDependId(dependId);
    }

    @Override
    public int deletePluginDependDetailByIds(List<Long> ids) {
        return pluginDependDetailMapper.deletePluginDependDetailByIds(ids);
    }

    @Override
    public int clearDeleteFlagPluginDependDetail() {
        return pluginDependDetailMapper.clearDeleteFlagPluginDependDetail();
    }

    @Override
    public int initializeInsertPluginDependDetail(List<PluginDependDetail> pluginDependDetails) {
        return pluginDependDetailMapper.initializeInsertPluginDependDetail(pluginDependDetails);
    }
}
