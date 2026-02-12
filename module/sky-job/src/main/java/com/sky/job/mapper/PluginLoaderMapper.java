package com.sky.job.mapper;

import com.sky.job.domain.PluginLoader;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PluginLoaderMapper {
    /**
     * 方法1: 使用递归查询所有节点
     */
    List<PluginLoader> findAllWithRecursive();

    /**
     * 方法2: 从指定节点开始查询子树
     */
    List<PluginLoader> findSubTree(Long rootId);

    /**
     * 方法3: 查询指定深度的树
     */
    List<PluginLoader> findTreeWithDepth(Integer maxDepth);

    /**
     * 方法4: 查询所有节点（不构建树，只查基础信息）
     */
    List<PluginLoader> findAll();

    /**
     * 方法5: 查询顶级节点
     */
    PluginLoader findRootNodes();

    /**
     * 方法6: 查询子节点（非递归）
     */
    List<PluginLoader> findChildren(Long parentId);

    List<PluginLoader> findParentAndSubTree(Long nodeId);


    int insertPluginLoader(PluginLoader pluginLoader);

    int updatePluginLoader(PluginLoader pluginLoader);

    int deletePluginLoader(Long id);

    PluginLoader selectPluginLoaderById(Long id);

    int findChildrenCount(Long parentId);

    int selectPluginLoaderCount();

    PluginLoader findRootLoader();

}
