package com.sky.job.domain;

import java.time.LocalDateTime;

public class Job {
    /**
     * 任务id
     */
    private Long jobId;
    /**
     * 任务名称
     */
    private String jobName;
    /**
     *cron 表达式
     */
    private String cronExpression;
    /**
     * 任务状态 0启用 1禁用
     */
    private String jobStatus;
    /**
     *错过触发处理策略 用于控制当触发器（Trigger）由于某些原因（如系统关闭、线程池满等）未能按时触发时的行为
     * 0 默认策略 立即执行最近一次错过的触发 跳过其他积压的触发 恢复正常调度
     * 1 执行所有积压的触发 任务必须执行，即使积压（可能瞬时高负载）
     * 2 执行最近一次错过的触发，其余跳过	 任务可以容忍部分遗漏，但需要尽快恢复
     * 3 完全跳过所有错过的触发，等待下一次正常触发 任务可以完全容忍遗漏，避免重复执行
     */
    private String misfirePolicy;
    /**
     * 并发执行策略 0允许并发 1禁止并发
     * 禁止并发 会确保同一时刻只有一个该 Job 的实例在运行 即使调度时间到了，如果前一次的执行尚未完成，新的执行会被跳过，直到当前实例执行完毕。
     *
     */
    private String concurrent;
    /**
     *需要调用的目标
     */
    private String invokeTarget;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private String remark;
    private String version;
    private String author;

    private String filePath;

    /**
     * 执行状态 0未执行 1正在执行
     */
    private String executedStatus;

    private Long pluginLoaderId;

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public String getJobStatus() {
        return jobStatus;
    }

    public void setJobStatus(String jobStatus) {
        this.jobStatus = jobStatus;
    }

    public String getMisfirePolicy() {
        return misfirePolicy;
    }

    public void setMisfirePolicy(String misfirePolicy) {
        this.misfirePolicy = misfirePolicy;
    }

    public String getConcurrent() {
        return concurrent;
    }

    public void setConcurrent(String concurrent) {
        this.concurrent = concurrent;
    }

    public String getInvokeTarget() {
        return invokeTarget;
    }

    public void setInvokeTarget(String invokeTarget) {
        this.invokeTarget = invokeTarget;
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

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getVersion() {
        return version;
    }
    public void setVersion(String version) {
        this.version = version;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getExecutedStatus() {
        return executedStatus;
    }

    public void setExecutedStatus(String executedStatus) {
        this.executedStatus = executedStatus;
    }

    public Long getPluginLoaderId() {
        return pluginLoaderId;
    }
    public void setPluginLoaderId(Long pluginLoaderId) {
        this.pluginLoaderId = pluginLoaderId;
    }


    @Override
    public String toString() {
        return "Job{" +
                "jobId=" + jobId +
                ", jobName='" + jobName + '\'' +
                ", cronExpression='" + cronExpression + '\'' +
                ", jobStatus='" + jobStatus + '\'' +
                ", misfirePolicy='" + misfirePolicy + '\'' +
                ", concurrent='" + concurrent + '\'' +
                ", invokeTarget='" + invokeTarget + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", remark='" + remark + '\'' +
                ", version='" + version + '\'' +
                ", author='" + author + '\'' +
                ", filePath='" + filePath + '\'' +
                ", executedStatus='" + executedStatus + '\'' +
                ", pluginLoaderId='" + pluginLoaderId + '\'' +
                '}';
    }
}
