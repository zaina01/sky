package com.sky.job.manager;

import com.sky.job.domain.R;
import org.apache.maven.model.Repository;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.util.graph.visitor.PreorderNodeListGenerator;
import org.springframework.stereotype.Component;

@Component
public class PluginDependManager {
    private final MavenResolver mavenResolver;

    public PluginDependManager(MavenResolver mavenResolver) {
        this.mavenResolver = mavenResolver;
    }
    public R<PreorderNodeListGenerator> getNodeList(Artifact artifact, Repository repository){
        return mavenResolver.getPreorderNodeList(artifact, repository);
    }
    public Repository buildRepository(String url){
        return mavenResolver.buildRepository(url);
    }

}
