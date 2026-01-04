package com.sky.job.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class PluginLoader {
    private Long id;
    @NotBlank(message = "名称不能为空")
    private String name;
    @NotNull(message = "父加载器不能为空")
    private Long parentId;

    /**
     * 节点深度
     */
    private Integer level;

    private String fullPath;
    private List<PluginLoader> children;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
    private String description;
    private String remoteRepositoryAddress;
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public List<PluginLoader> getChildren() {
        return children;
    }
    public void setChildren(List<PluginLoader> children) {
        this.children = children;
    }
    public void addChild(PluginLoader node) {
        this.children.add(node);
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }


    public Integer getLevel() {
        return level;
    }
    public void setLevel(Integer level) {
        this.level = level;
    }
    public String getFullPath() {
        return fullPath;
    }
    public void setFullPath(String fullPath) {
        this.fullPath = fullPath;
    }

    public String getRemoteRepositoryAddress() {
        return remoteRepositoryAddress;
    }
    public void setRemoteRepositoryAddress(String remoteRepositoryAddress) {
        this.remoteRepositoryAddress = remoteRepositoryAddress;
    }


    @Override
    public String toString() {
        return "PluginLoader{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", parentId=" + parentId +
                ", level=" + level +
                ", fullPath='" + fullPath + '\'' +
                ", children=" + children +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", description='" + description + '\'' +
                ", remoteRepositoryAddress='" + remoteRepositoryAddress + '\'' +
                '}';
    }
}
