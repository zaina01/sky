package com.sky.job.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;


public class PluginDepend {
    private Long id;
    @NotBlank(message = "groupId不能为空")
    private String groupId;
    @NotBlank(message = "artifactId不能为空")
    private String artifactId;
    @NotBlank(message = "version不能为空")
    private String version;

    /**
     * 状态 0执行中 1成功 2失败 3锁定
     */
    private String status;

    private String message;

    @NotNull(message = "加载器id不能为空")
    private Long pluginLoaderId;

    private List<PluginDependDetail> pluginDependDetailList;
    /**
     * 0正常 1删除
     */
    private String deleteFlag;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public PluginDepend(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getArtifactId() {
        return artifactId;
    }

    public void setArtifactId(String artifactId) {
        this.artifactId = artifactId;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }


    public Long getPluginLoaderId() {
        return pluginLoaderId;
    }

    public void setPluginLoaderId(Long pluginLoaderId) {
        this.pluginLoaderId = pluginLoaderId;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDeleteFlag() {
        return deleteFlag;
    }

    public void setDeleteFlag(String deleteFlag) {
        this.deleteFlag = deleteFlag;
    }

    public List<PluginDependDetail> getPluginDependDetailList() {
        return pluginDependDetailList;
    }
    public void setPluginDependDetailList(List<PluginDependDetail> pluginDependDetailList) {
        this.pluginDependDetailList = pluginDependDetailList;
    }

    @Override
    public String toString() {
        return "PluginDepend{" +
                "id=" + id +
                ", groupId='" + groupId + '\'' +
                ", artifactId='" + artifactId + '\'' +
                ", version='" + version + '\'' +
                ", status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", deleteFlag='" + deleteFlag + '\'' +
                ", pluginLoaderId=" + pluginLoaderId +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
