package com.sky.job.manager;


import com.sky.job.domain.R;
import jakarta.annotation.PostConstruct;
import org.apache.maven.model.Repository;
import org.apache.maven.model.RepositoryPolicy;
import org.apache.maven.repository.internal.ArtifactDescriptorUtils;
import org.apache.maven.repository.internal.MavenRepositorySystemUtils;
import org.eclipse.aether.AbstractRepositoryListener;
import org.eclipse.aether.RepositoryEvent;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.collection.DependencyGraphTransformer;
import org.eclipse.aether.collection.DependencySelector;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.resolution.DependencyResolutionException;
import org.eclipse.aether.supplier.RepositorySystemSupplier;
import org.eclipse.aether.transfer.AbstractTransferListener;
import org.eclipse.aether.transfer.TransferEvent;
import org.eclipse.aether.util.graph.manager.ClassicDependencyManager;
import org.eclipse.aether.util.graph.selector.AndDependencySelector;
import org.eclipse.aether.util.graph.selector.ExclusionDependencySelector;
import org.eclipse.aether.util.graph.selector.OptionalDependencySelector;
import org.eclipse.aether.util.graph.selector.ScopeDependencySelector;
import org.eclipse.aether.util.graph.transformer.*;
import org.eclipse.aether.util.graph.traverser.FatArtifactTraverser;
import org.eclipse.aether.util.graph.visitor.PreorderNodeListGenerator;
import org.eclipse.aether.util.repository.SimpleArtifactDescriptorPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MavenResolver {
    private static final Logger log = LoggerFactory.getLogger(MavenResolver.class);
    private final RepositorySystem repositorySystem;
    private final RepositorySystemSession.SessionBuilder sessionBuilder;
    private final String basedir;
    private Repository repository;
    private final StringBuilder stringBuilder = new StringBuilder();

    public MavenResolver(@Value("${maven.api.basedir}") String basedir) {
        RepositorySystemSupplier supplier = new RepositorySystemSupplier();
        this.repositorySystem = supplier.get();
        this.sessionBuilder = repositorySystem.createSessionBuilder();
        this.basedir = basedir;
    }

    @PostConstruct
    public void init() {
        sessionBuilder.setDependencyTraverser(new FatArtifactTraverser());
        sessionBuilder.setDependencyManager(new ClassicDependencyManager());
        DependencySelector deFilter = new AndDependencySelector(new ScopeDependencySelector("test", "provided"), new OptionalDependencySelector(), new ExclusionDependencySelector());
        sessionBuilder.setDependencySelector(deFilter);
        DependencyGraphTransformer transformer = new ConflictResolver(new NearestVersionSelector(), new JavaScopeSelector(), new SimpleOptionalitySelector(), new JavaScopeDeriver());
        transformer = new ChainedDependencyGraphTransformer(transformer, new JavaDependencyContextRefiner());
        sessionBuilder.setDependencyGraphTransformer(transformer);
        sessionBuilder.setArtifactTypeRegistry(MavenRepositorySystemUtils.newArtifactTypeRegistry());
        sessionBuilder.setArtifactDescriptorPolicy(new SimpleArtifactDescriptorPolicy(true, true));
        sessionBuilder.withLocalRepositories(new LocalRepository(basedir));
        sessionBuilder.setSystemProperties(System.getProperties());
        //资源库监听器
        sessionBuilder.setRepositoryListener(new AbstractRepositoryListener() {
            //下载成功完成
            @Override
            public void artifactDownloaded(RepositoryEvent event) {
//                stringBuilder.append("Downloaded: ").append(event.getArtifact()).append("\n");
                stringBuilder.append("从仓库下载文件完成: ").append(event.getArtifact()).append("\n");
            }

            //开始从仓库下载
            @Override
            public void artifactDownloading(RepositoryEvent event) {
//                stringBuilder.append("Downloading: ").append(event.getArtifact()).append("\n");
                stringBuilder.append("正在从仓库下载文件: ").append(event.getArtifact()).append("\n");
            }

            //解析构件成功完成
            @Override
            public void artifactResolved(RepositoryEvent event) {
//                stringBuilder.append("Resolved: ").append(event.getArtifact()).append("\n");
                stringBuilder.append("依赖解析完成: ").append(event.getArtifact()).append("\n");
            }

            //开始解析构件
            @Override
            public void artifactResolving(RepositoryEvent event) {
//                stringBuilder.append("Resolving: ").append(event.getArtifact()).append("\n");
                stringBuilder.append("开始解析依赖: ").append(event.getArtifact()).append("\n");
            }

            //构件描述符内容无效或损坏
            @Override
            public void artifactDescriptorInvalid(RepositoryEvent event) {
//                stringBuilder.append("DescriptorInvalid: ").append(event.getArtifact()).append("\n");
                stringBuilder.append("pom 文件无效或损坏: ").append(event.getArtifact()).append("\n");
            }

            //所需的构件描述符（如 .pom文件）无法找到
            @Override
            public void artifactDescriptorMissing(RepositoryEvent event) {
//                stringBuilder.append("DescriptorMissing: ").append(event.getArtifact()).append("\n");
                stringBuilder.append("pom 文件不存在: ").append(event.getArtifact()).append("\n");
            }
        });
        //传输监听器
        sessionBuilder.setTransferListener(new AbstractTransferListener() {
            //传输任务已创建并初始化，但尚未开始数据传输
            @Override
            public void transferInitiated(TransferEvent event) {
//                stringBuilder.append("Initiated: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
                stringBuilder.append("准备下载: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
            }

            //数据传输实际开始。
            @Override
            public void transferStarted(TransferEvent event) {
//                stringBuilder.append("Started: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
                stringBuilder.append("开始下载: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
            }

            //数据传输过程中，有新的数据块传输完成
            @Override
            public void transferProgressed(TransferEvent event) {
//                stringBuilder.append("Progressed: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
                stringBuilder.append("下载中: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
            }

            //在传输过程中检测到数据损坏（如校验和不匹配）
            @Override
            public void transferCorrupted(TransferEvent event) {
//                stringBuilder.append("Corrupted: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
                stringBuilder.append("下载校验失败: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
            }

            //整个传输任务顺利完成且验证通过。
            @Override
            public void transferSucceeded(TransferEvent event) {
//                stringBuilder.append("Succeeded: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
                stringBuilder.append("下载成功: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
            }

            //传输过程因异常（如网络中断、权限不足）而失败
            @Override
            public void transferFailed(TransferEvent event) {
//                stringBuilder.append("Failed: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
                stringBuilder.append("下载失败: ").append(event.getResource().getRepositoryUrl()).append(event.getResource().getResourceName()).append("\n");
            }
        });
        String url = "https://repo1.maven.org/maven2/";
        this.repository = buildRepository(url);
    }

    public Repository buildRepository(String url) {
        RepositoryPolicy snapshots = new RepositoryPolicy();
        snapshots.setEnabled(true);
        snapshots.setChecksumPolicy("warn");
        snapshots.setUpdatePolicy("always");
        RepositoryPolicy releases = new RepositoryPolicy();
        releases.setEnabled(true);
        releases.setChecksumPolicy("warn");
        releases.setUpdatePolicy("daily");
        Repository repository = new Repository();
        repository.setId("maven");
        repository.setLayout("default");
        repository.setUrl(url);
        repository.setSnapshots(snapshots);
        repository.setReleases(releases);
        return repository;
    }

    private RepositorySystemSession.CloseableSession getRepositorySystemSession() {
        return sessionBuilder.build();
    }


    public synchronized R<PreorderNodeListGenerator> getPreorderNodeList(Artifact artifact, Repository repository) {
        stringBuilder.setLength(0);
        try (RepositorySystemSession.CloseableSession session = getRepositorySystemSession()) {
            Dependency dependency = new Dependency(artifact, "runtime");
            CollectRequest collectRequest = new CollectRequest();
            collectRequest.setRoot(dependency);
            if (repository != null) {
                collectRequest.addRepository(ArtifactDescriptorUtils.toRemoteRepository(repository));
            }
            collectRequest.addRepository(ArtifactDescriptorUtils.toRemoteRepository(this.repository));
            DependencyNode node = repositorySystem.collectDependencies(session, collectRequest).getRoot();
            DependencyRequest dependencyRequest = new DependencyRequest();
            dependencyRequest.setRoot(node);
            repositorySystem.resolveDependencies(session, dependencyRequest);
            PreorderNodeListGenerator nlg = new PreorderNodeListGenerator();
            node.accept(nlg);
            return R.ok(stringBuilder.toString(), nlg);
        } catch (DependencyCollectionException | DependencyResolutionException e) {
            log.error(e.getMessage(), e);
            stringBuilder.append(e.getMessage());
            return R.error(stringBuilder.toString(), null);
        }
    }

    public RepositorySystem getRepositorySystem() {
        return repositorySystem;
    }

    public RepositorySystemSession.SessionBuilder getSessionBuilder() {
        return sessionBuilder;
    }

    public String getBasedir() {
        return basedir;
    }


    public Repository getRepository() {
        return repository;
    }
}
