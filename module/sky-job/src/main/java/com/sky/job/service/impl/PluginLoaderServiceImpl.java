package com.sky.job.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.sky.job.domain.PluginLoader;
import com.sky.job.domain.R;
import com.sky.job.exception.ServiceException;
import com.sky.job.manager.PluginLoaderManager;
import com.sky.job.mapper.JobMapper;
import com.sky.job.mapper.PluginDependMapper;
import com.sky.job.mapper.PluginLoaderMapper;
import com.sky.job.plugin.PluginClassloader;
import com.sky.job.service.PluginLoaderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PluginLoaderServiceImpl implements PluginLoaderService {
    private final PluginLoaderManager pluginLoaderManager;
    private final PluginLoaderMapper pluginLoaderMapper;
    private final PluginDependMapper pluginDependMapper;
    private final JobMapper jobMapper;
    public PluginLoaderServiceImpl(PluginLoaderMapper pluginLoaderMapper, PluginDependMapper pluginDependMapper,
                                   JobMapper jobMapper, PluginLoaderManager pluginLoaderManager) {
        this.pluginLoaderMapper = pluginLoaderMapper;
        this.pluginDependMapper = pluginDependMapper;
        this.jobMapper = jobMapper;
        this.pluginLoaderManager = pluginLoaderManager;
    }

    @Override
    public PluginLoader getTree() {
        List<PluginLoader> nodes = pluginLoaderMapper.findAllWithRecursive();
        if (nodes.isEmpty()) {
            return null;
        }
        return buildTree(nodes).getFirst();
    }

    @Override
    public PluginLoader getFlatTree() {
        return null;
    }

    @Override
    public PluginLoader getSubTree(Long rootId) {
        List<PluginLoader> nodes = pluginLoaderMapper.findSubTree(rootId);
        if (nodes.isEmpty()) {
            return null;
        }
        List<PluginLoader> tree = buildTree(nodes);
        return tree.isEmpty() ? null : tree.getFirst();
    }

    @Override
    public List<PluginLoader> findAll() {
        return pluginLoaderMapper.findAll();
    }

    @Override
    public List<PluginLoader> findParentAndSubTree(Long nodeId) {
        return pluginLoaderMapper.findParentAndSubTree(nodeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertPluginLoader(PluginLoader pluginLoader) {
        int i = pluginLoaderMapper.selectPluginLoaderCount();
        if (i>=15)throw new ServiceException("类加载器不能超过15个");
        int inserted = pluginLoaderMapper.insertPluginLoader(pluginLoader);
        if (inserted>0){
            PluginLoader parentLoader = pluginLoaderMapper.selectPluginLoaderById(pluginLoader.getParentId());
            if (parentLoader == null) throw new ServiceException("获取父类加载器信息失败");
            Long id = pluginLoader.getId();
            if (id == null) throw new ServiceException("获取新类加载器id失败");
            ClassLoader parentClassLoader = pluginLoaderManager.getLoader(parentLoader.getId());
            if (parentClassLoader == null) throw new ServiceException("获取父类加载器失败");
            pluginLoaderManager.addLoader(id, new PluginClassloader(parentClassLoader));
        }
        return inserted;
    }

    @Override
    public int updatePluginLoader(PluginLoader pluginLoader) {
        PluginLoader loader = pluginLoaderMapper.selectPluginLoaderById(pluginLoader.getId());
        if (loader == null) throw new ServiceException("未知的id");
        if (loader.getParentId().equals(0L)) throw new ServiceException("根加载器不允许编辑");
        return pluginLoaderMapper.updatePluginLoader(pluginLoader);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<?> deletePluginLoader(Long id) {
        PluginLoader pluginLoader = pluginLoaderMapper.selectPluginLoaderById(id);
        if (pluginLoader == null) return R.error();
        if (pluginLoader.getParentId().equals(0L)) throw new ServiceException("根加载器不允许删除");
        int childrenCount = pluginLoaderMapper.findChildrenCount(id);
        if (childrenCount>0) throw new ServiceException("该加载器下有子加载器,请先删除子加载器!");
        int dependCount= pluginDependMapper.selectCountByPluginLoaderId(id);
        if (dependCount>0) throw new ServiceException("该加载器下有关联的依赖,请先删除依赖!");
        int jobCount = jobMapper.selectCountJobByLoaderId(id);
        if (jobCount>0) throw new ServiceException("该加载器下有关联的插件任务,请先删除插件任务!");
        int deleted = pluginLoaderMapper.deletePluginLoader(id);
        if (deleted>0){
            URLClassLoader classLoader = (URLClassLoader) pluginLoaderManager.removeLoader(id);
            if (classLoader == null) {
                return R.ok();
            }
            if (Thread.currentThread().getContextClassLoader() == classLoader) {
                Thread.currentThread().setContextClassLoader(classLoader.getParent());
            }
            try {
                WeakReference<URLClassLoader> urlClassLoaderWeakReference = new WeakReference<>(classLoader);
                classLoader.close();
                classLoader = null;
                System.gc();
                Thread.sleep(500);
                if (urlClassLoaderWeakReference.get() == null) {
                    return R.ok("类加载器已被GC回收。");
                }
                return R.error("类加载器未被GC回，请稍后重启应用!");

            }catch (IOException | InterruptedException e){
                throw new ServiceException("Failed to unload classLoader id: " + id+"  "+e.getMessage());
            }
        }
        return R.error();
    }

    @Override
    public PluginLoader selectPluginLoaderById(Long id) {
        return pluginLoaderMapper.selectPluginLoaderById(id);
    }

    @Override
    public int findChildrenCount(Long parentId) {
        return pluginLoaderMapper.findChildrenCount(parentId);
    }

    @Override
    public PluginLoader findRootLoader() {
        return pluginLoaderMapper.findRootLoader();
    }

    @Override
    public int initializePluginRootLoader(PluginLoader pluginRootLoader) {
        return pluginLoaderMapper.insertPluginLoader(pluginRootLoader);
    }

    private List<PluginLoader> buildTree(List<PluginLoader> flatList) {
        if (CollectionUtils.isEmpty(flatList)) {
            return new ArrayList<>();
        }

        // 创建节点映射
        Map<Long, PluginLoader> nodeMap = new HashMap<>();
        List<PluginLoader> rootNodes = new ArrayList<>();
        // 第一次遍历：初始化所有节点
        for (PluginLoader node : flatList) {
            // 初始化children列表
            node.setChildren(new ArrayList<>());
            nodeMap.put(node.getId(), node);
        }

        // 第二次遍历：构建父子关系
        for (PluginLoader node : flatList) {
            Long parentId = node.getParentId();

            if (parentId == 0) {
                // 顶级节点
                rootNodes.add(node);
            } else {
                // 子节点
                PluginLoader parent = nodeMap.get(parentId);
                if (parent != null) {
                    parent.addChild(node);
                } else {
                    // 如果父节点不存在，也作为顶级节点处理
                    rootNodes.add(node);
                }
            }
        }
        return rootNodes;
    }
}
