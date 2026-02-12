package com.sky.job.service.impl;

import com.sky.job.JobApplication;
import com.sky.job.domain.*;
import com.sky.job.exception.ServiceException;
import com.sky.job.manager.PluginDependManager;
import com.sky.job.manager.PluginLoaderManager;
import com.sky.job.mapper.PluginDependMapper;
import com.sky.job.plugin.LibDetails;
import com.sky.job.plugin.PluginClassloader;
import com.sky.job.plugin.PluginLibLoader;
import com.sky.job.service.PluginDependDetailService;
import com.sky.job.service.PluginDependService;
import com.sky.job.service.PluginLoaderService;
import org.apache.maven.model.Repository;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.util.graph.visitor.PreorderNodeListGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class PluginDependServiceImpl implements PluginDependService {
    private static final Logger log = LoggerFactory.getLogger(PluginDependServiceImpl.class);
    private final PluginDependMapper pluginDependMapper;
    private final PluginDependManager pluginDependManager;
    private final PluginLoaderService pluginLoaderService;
    private final PluginDependDetailService pluginDependDetailService;
    private final PluginLoaderManager pluginLoaderManager;
    @Value("${upload.dir}")
    private String UPLOAD_DIR;

    public PluginDependServiceImpl(PluginDependMapper pluginDependMapper, PluginLoaderService pluginLoaderService, PluginDependManager pluginDependManager,
                                   PluginDependDetailService pluginDependDetailService,
                                   PluginLoaderManager pluginLoaderManager) {
        this.pluginDependMapper = pluginDependMapper;
        this.pluginLoaderService = pluginLoaderService;
        this.pluginDependManager = pluginDependManager;
        this.pluginDependDetailService = pluginDependDetailService;
        this.pluginLoaderManager = pluginLoaderManager;
    }

    @Override
    @Transactional
    public void initializeInsetApplicationLib(PluginLoader pluginLoader) {
        Long pluginLoaderId = pluginLoader.getId();
        List<LibDetails> applicationLib = PluginLibLoader.getApplicationLib(JobApplication.class.getClassLoader());
        List<Long> dependIds = pluginDependMapper.selectPluginDependIdsByPluginLoaderIds(List.of(pluginLoaderId));
        Long dependId;
        if (dependIds.size() == 1) {
            Long first = dependIds.getFirst();
            int count = pluginDependDetailService.selectCountByDependId(first);
            if (count == applicationLib.size()) {
                return;
            }
            pluginDependDetailService.deletePluginDependDetailByDependId(first);
            dependId = first;
        } else {
            if (dependIds.size() > 1) {
                pluginDependMapper.deletePluginDependByIds(dependIds);
            }

            PluginDepend pluginDepend = new PluginDepend();
            pluginDepend.setGroupId("default");
            pluginDepend.setArtifactId("application");
            pluginDepend.setVersion("1");
            pluginDepend.setPluginLoaderId(pluginLoaderId);
            pluginDepend.setStatus("3");
            //判断是否已经存在
            if (pluginDependMapper.selectCountByArtifactAndLoaderId(pluginDepend) > 0) {
                throw new ServiceException(String.format("存在重复的 %s:%s", pluginDepend.getGroupId(), pluginDepend.getArtifactId()));
            }
            int inserted = pluginDependMapper.insertPluginDepend(pluginDepend);
            if (inserted == 0) {
                throw new RuntimeException("initializeInsetApplicationLib方法执行insertPluginDepend新增失败");
            }
            dependId = pluginDepend.getId();
        }
        List<PluginDependDetail> pluginDependDetails = applicationLib.stream().map(item -> {
            PluginDependDetail pluginDependDetail = new PluginDependDetail();
            pluginDependDetail.setGroupId("default");
            pluginDependDetail.setArtifactId(item.getLibName());
            pluginDependDetail.setVersion(item.getLibVersion());
            pluginDependDetail.setFilePath("default");
            pluginDependDetail.setExtension("jar");
            pluginDependDetail.setDependId(dependId);
            pluginDependDetail.setDeleteFlag("3");
            return pluginDependDetail;
        }).toList();
        if (pluginDependDetails.isEmpty()) {
            return;
        }
        pluginDependDetailService.initializeInsertPluginDependDetail(pluginDependDetails);
    }

    @Override
    public int insertPluginDepend(PluginDepend pluginDepend) {
        PluginLoader pluginLoader = pluginLoaderService.selectPluginLoaderById(pluginDepend.getPluginLoaderId());
        if (pluginLoader == null) {
            throw new ServiceException("未知的类加载器id");
        }
        if (pluginLoader.getParentId().equals(0L)) {
            throw new ServiceException("根加载器不允许操作");
        }
        //判断是否已经存在
        if (pluginDependMapper.selectCountByArtifactAndLoaderId(pluginDepend) > 0) {
            throw new ServiceException(String.format("存在重复的 %s:%s", pluginDepend.getGroupId(), pluginDepend.getArtifactId()));
        }
        pluginDepend.setStatus("0");
        //不存在先添加

        return pluginDependMapper.insertPluginDepend(pluginDepend);
    }

    @Override
    public int batchInsertPluginDepend(List<PluginDepend> pluginDepends) {
        return pluginDependMapper.batchInsertPluginDepend(pluginDepends);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deletePluginDependById(Long id) {
        PluginDepend pluginDepend = pluginDependMapper.selectPluginDependById(id);
        if (pluginDepend == null) return 0;
        PluginLoader pluginLoader = pluginLoaderService.selectPluginLoaderById(pluginDepend.getPluginLoaderId());
        if (pluginLoader == null) {
            throw new ServiceException("未知的类加载器id");
        }
        if (pluginLoader.getParentId().equals(0L)) {
            throw new ServiceException("根加载器不允许操作");
        }
        if ("1".equals(pluginDepend.getDeleteFlag())) return 0;
        if ("0".equals(pluginDepend.getStatus())) throw new ServiceException("安装依赖执行状态不能删除");
        int i = pluginDependDetailService.selectCountByDependId(id);
        if (i > 0) {
            pluginDepend.setDeleteFlag("1");
            pluginDependDetailService.updatePluginDependDetailByDependId(id);
            return pluginDependMapper.updatePluginDependById(pluginDepend);
        }
        return pluginDependMapper.deletePluginDependById(id);
    }

    @Override
    public int deletePluginDependByIds(List<Long> ids) {
        return pluginDependMapper.deletePluginDependByIds(ids);
    }

    @Override
    public PluginDepend selectPluginDependById(Long id) {
        return pluginDependMapper.selectPluginDependById(id);
    }

    @Override
    public List<PluginDepend> selectPluginDependAll(PluginDepend pluginDepend) {
        return pluginDependMapper.selectPluginDependAll(pluginDepend);
    }

    @Override
    public List<Long> selectPluginDependIdsByPluginLoaderIds(List<Long> pluginLoaderIds) {
        return pluginDependMapper.selectPluginDependIdsByPluginLoaderIds(pluginLoaderIds);
    }

    public synchronized void setUpPluginDependOrLib(PluginDepend pluginDepend, Path path) {
        Long pluginLoaderId = pluginDepend.getPluginLoaderId();
        List<PluginLoader> tree = pluginLoaderService.findParentAndSubTree(pluginLoaderId);
        Map<Long, PluginLoader> pluginLoaderMap = tree.stream().collect(Collectors.toMap(PluginLoader::getId, pluginLoader -> pluginLoader));
        PluginLoader pluginLoader = pluginLoaderMap.get(pluginLoaderId);
        String msg = "";
        List<PluginDependDetail> pluginDependDetails;
        if (path != null) {
            PluginDependDetail pluginDependDetail = new PluginDependDetail();
            pluginDependDetail.setDependId(pluginDepend.getId());
            pluginDependDetail.setGroupId(pluginDepend.getGroupId());
            pluginDependDetail.setArtifactId(pluginDepend.getArtifactId());
            pluginDependDetail.setVersion(pluginDepend.getVersion());
            pluginDependDetail.setExtension("jar");
            pluginDependDetail.setFilePath(path.toString());
            pluginDependDetails = List.of(pluginDependDetail);
            msg += "lib: " + pluginDepend.getGroupId() + ":" + pluginDepend.getArtifactId() + ":" + pluginDepend.getVersion() + " 上传成功";
        } else {
            String remoteRepositoryAddress = pluginLoader.getRemoteRepositoryAddress();
            Repository repository = null;
            if (StringUtils.hasText(remoteRepositoryAddress)) {
                if (!remoteRepositoryAddress.startsWith("http://") && !remoteRepositoryAddress.startsWith("https://")) {
                    throw new ServiceException(remoteRepositoryAddress + " url地址格式有误");
                }
                repository = pluginDependManager.buildRepository(remoteRepositoryAddress);
            }
            //解析依赖树
            DefaultArtifact defaultArtifact = new DefaultArtifact(String.format("%s:%s:%s", pluginDepend.getGroupId(), pluginDepend.getArtifactId(), pluginDepend.getVersion()));
            R<PreorderNodeListGenerator> result = pluginDependManager.getNodeList(defaultArtifact, repository);
            if (!result.getCode().equals(200)) {
                throw new ServiceException(result.getMsg());
            }
            PreorderNodeListGenerator nodeList = result.getData();
            msg += result.getMsg();
            List<Artifact> artifacts = nodeList.getArtifacts(false);
            pluginDependDetails = artifacts.stream().map(item -> new PluginDependDetail(item, pluginDepend.getId())).toList();
        }
        //根据加载器ID向上查询所有直接间接加载器
        Set<Long> loaderIds = pluginLoaderMap.keySet();
        //查询所有类加载器下的pluginDepend的id
        List<Long> existentPluginDependIds = pluginDependMapper.selectPluginDependIdsByPluginLoaderIds(new ArrayList<>(loaderIds));
        //查询所有依赖项用来比对是否有重复
        List<PluginDependDetail> existentPluginDependDetailList = pluginDependDetailService.selectPluginDependDetailByDependIds(existentPluginDependIds);

        Set<PluginDependCompare> pluginDependDetailSet = pluginDependDetails.stream().map(PluginDependCompare::new).collect(Collectors.toSet());

        Set<PluginDependCompare> existentPluginDependSet = existentPluginDependDetailList.stream().map(PluginDependCompare::new).collect(Collectors.toSet());

        existentPluginDependSet.retainAll(pluginDependDetailSet);
        if (!existentPluginDependSet.isEmpty()) {
            msg += "存在重复依赖项 : " + existentPluginDependSet.stream().map(pluginDependCompare -> pluginDependCompare.getGroupId() + ":" + pluginDependCompare.getArtifactId() + ":" + pluginDependCompare.getVersion()).collect(Collectors.joining(",  "));
            pluginDepend.setStatus("2");
            pluginDepend.setMessage(msg);
            return;
        }
        pluginDependDetailService.batchInsertPluginDependDetail(pluginDependDetails);
        List<PluginDepend> dependsAndDetail = buildDependsAndDetail(List.of(pluginDepend), pluginDependDetails);
        try {
            loadPluginDepend(dependsAndDetail);
        } catch (MalformedURLException e) {
            log.error("initializePluginDepend异常:{}", e.getMessage(), e);
            throw new RuntimeException(String.format("loadPluginDepend异常:%S", e.getMessage()));
        }
        pluginDepend.setStatus("1");
        pluginDepend.setMessage(msg);
    }

    @Override
    public R<?> addPluginDepend(@Validated PluginDepend pluginDepend) {
        int inserted = this.insertPluginDepend(pluginDepend);
        if (inserted < 0) {
            return R.error();
        }
        CompletableFuture.runAsync(() -> this.setUpPluginDependOrLib(pluginDepend, null)).exceptionally(ex -> {
            pluginDepend.setMessage(ex.getMessage());
            pluginDepend.setStatus("2");
            log.error(ex.getMessage(), ex);
            pluginDependDetailService.deletePluginDependDetailByDependId(pluginDepend.getId());
            return null;
        }).thenAccept(_ -> pluginDependMapper.updatePluginDependById(pluginDepend));
        return R.ok();
    }

    @Override
    public List<PluginDepend> getDependsAndDetail() {
        PluginDepend pluginDepend = new PluginDepend();
        pluginDepend.setStatus("1");
        pluginDepend.setDeleteFlag("0");
        List<PluginDepend> pluginDepends = pluginDependMapper.selectPluginDependAll(pluginDepend);
        if (pluginDepends == null || pluginDepends.isEmpty()) {
            return List.of();
        }
        List<Long> PluginDependIds = pluginDepends.stream().map(PluginDepend::getId).toList();
        List<PluginDependDetail> pluginDependDetails = pluginDependDetailService.selectPluginDependDetailNoDeleteByDependIds(PluginDependIds);

        return buildDependsAndDetail(pluginDepends, pluginDependDetails);
    }

    public List<PluginDepend> buildDependsAndDetail(List<PluginDepend> pluginDepends, List<PluginDependDetail> pluginDependDetails) {
        Map<Long, PluginDepend> pluginDependMap = pluginDepends.stream().peek(item -> item.setPluginDependDetailList(new ArrayList<>())).collect(Collectors.toMap(PluginDepend::getId, item -> item));
        for (PluginDependDetail pluginDependDetail : pluginDependDetails) {
            Long dependId = pluginDependDetail.getDependId();
            PluginDepend depend = pluginDependMap.get(dependId);
            List<PluginDependDetail> pluginDependDetailList = depend.getPluginDependDetailList();
            pluginDependDetailList.add(pluginDependDetail);
        }
        return pluginDepends;
    }

    public void loadPluginDepend(List<PluginDepend> dependsAndDetail) throws MalformedURLException {
        for (PluginDepend pluginDepend : dependsAndDetail) {
            Long pluginLoaderId = pluginDepend.getPluginLoaderId();
            List<PluginDependDetail> pluginDependDetailList = pluginDepend.getPluginDependDetailList();
            PluginClassloader classLoader = (PluginClassloader) pluginLoaderManager.getLoader(pluginLoaderId);
            if (classLoader == null) {
                throw new RuntimeException(String.format("pluginLoaderId为 %d 的加载器未能找到", pluginLoaderId));
            }
//                PluginClassloader classLoader = (PluginClassloader) loader.get();
//                if (classLoader == null) {
//                    throw new RuntimeException(String.format("pluginLoaderId为 %d 的加载器可能已被回收", pluginLoaderId));
//                }
            for (PluginDependDetail pluginDependDetail : pluginDependDetailList) {
                String filePath = pluginDependDetail.getFilePath();
                Path path = Paths.get(filePath);
                URL url = path.toUri().toURL();
                classLoader.addURL(url);
            }
        }
    }

    @Override
    public void clearDeleteFlagPluginDepend() {
        pluginDependDetailService.clearDeleteFlagPluginDependDetail();
        pluginDependMapper.clearDeleteFlagPluginDepend();
    }

    private LibDetails getLibDetails(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".jar")) {
            throw new ServiceException("需要上传jar包");
        }
        return PluginLibLoader.getLibDetails(originalFilename);
    }

    @Override
    public R<?> addPluginLib(JarFileUploadRequest jarFileUploadRequest) {
        MultipartFile file = jarFileUploadRequest.getFile();
        Long pluginLoaderId = jarFileUploadRequest.getPluginLoaderId();
        LibDetails libDetails = this.getLibDetails(file);
        String artifactId = libDetails.getLibName();
        String version = libDetails.getLibVersion();
        try {
            Path path = Paths.get(UPLOAD_DIR + "/lib");
            Path libPath = path.resolve(artifactId, version, file.getOriginalFilename());
            boolean exists = Files.exists(libPath);
            if (!exists) {
                Files.createDirectories(libPath);
            }
            Files.copy(file.getInputStream(), libPath, StandardCopyOption.REPLACE_EXISTING);
            PluginDepend pluginDepend = new PluginDepend();
            pluginDepend.setPluginLoaderId(pluginLoaderId);
            pluginDepend.setGroupId("default");
            pluginDepend.setArtifactId(artifactId);
            pluginDepend.setVersion(version);
            int inserted = this.insertPluginDepend(pluginDepend);
            if (inserted < 0) {
                return R.error();
            }
            CompletableFuture.runAsync(() -> this.setUpPluginDependOrLib(pluginDepend, libPath)).exceptionally(ex -> {
                pluginDepend.setMessage(ex.getMessage());
                pluginDepend.setStatus("2");
                log.error(ex.getMessage(), ex);
                pluginDependDetailService.deletePluginDependDetailByDependId(pluginDepend.getId());
                return null;
            }).thenAccept(_ -> pluginDependMapper.updatePluginDependById(pluginDepend));
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return R.error();
        }
        return R.ok();
    }

    @Override
    public int selectCountByPluginLoaderId(Long pluginLoaderId) {
        return pluginDependMapper.selectCountByPluginLoaderId(pluginLoaderId);
    }
}
