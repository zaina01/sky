package com.sky.job.domain;

import java.util.Objects;

public class PluginDependCompare {
    private final String groupId;
    private final String artifactId;
    private final String version;
    public PluginDependCompare(String groupId, String artifactId, String version) {
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.version = version;
    }
    public PluginDependCompare(PluginDependDetail pluginDependDetail) {
        this.groupId = pluginDependDetail.getGroupId();
        this.artifactId = pluginDependDetail.getArtifactId();
        this.version = pluginDependDetail.getVersion();
    }


    public String getGroupId() {
        return groupId;
    }

    public String getArtifactId() {
        return artifactId;
    }

    public String getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PluginDependCompare that = (PluginDependCompare) o;
        return Objects.equals(groupId, that.groupId) && Objects.equals(artifactId, that.artifactId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, artifactId);
    }
}
