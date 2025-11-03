package com.sky.job.domain;

import java.time.LocalDateTime;

public class PluginData {
    /**
     * 插件数据id
     */
    private Long id;

    /**
     * 任务id
     */
    private Long jobId;

    /**
     * 插件数据名称
     */
    private String pluginDataName;
    /**
     * 插件数据查询主键
     */
    private String pluginKey;

    /**
     * 插件数据
     */
    private String json;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private String remark;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getPluginDataName() {
        return pluginDataName;
    }

    public void setPluginDataName(String pluginDataName) {
        this.pluginDataName = pluginDataName;
    }

    public String getPluginKey() {
        return pluginKey;
    }

    public void setPluginKey(String pluginKey) {
        this.pluginKey = pluginKey;
    }

    public String getJson() {
        return json;
    }

    public void setJson(String json) {
        this.json = json;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "PluginData{" +
                "id=" + id +
                ", jobId='" + jobId + '\'' +
                ", pluginDataName='" + pluginDataName + '\'' +
                ", pluginKey='" + pluginKey + '\'' +
                ", json='" + json + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", remark='" + remark + '\'' +
                '}';
    }
}
