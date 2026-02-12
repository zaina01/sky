package com.sky.job.service;

import com.sky.job.domain.PluginLoader;
import com.sky.job.domain.R;

import java.util.List;

public interface PluginLoaderService {

    /**
     * 方法1: 获取构建好的完整树形结构
     */
    PluginLoader getTree();


    /**
     * 获取树形数据（带层级信息）
     */
    PluginLoader getFlatTree();

    /**
     * 获取指定节点的子树
     * @return
     */
    PluginLoader  getSubTree(Long rootId);

    /**
     * 查询所有节点
     */
    List<PluginLoader> findAll();

    List<PluginLoader> findParentAndSubTree(Long nodeId);

    int insertPluginLoader(PluginLoader pluginLoader);

    int updatePluginLoader(PluginLoader pluginLoader);

    R<?> deletePluginLoader(Long id);

    PluginLoader selectPluginLoaderById(Long id);

    int findChildrenCount(Long parentId);

    PluginLoader findRootLoader();

    int initializePluginRootLoader(PluginLoader pluginRootLoader);
}
