package com.sky.job.domain;

import java.time.LocalDateTime;

public class JobLog {
    /**
     * 任务日志id
     */
    private Long jobLogId;
    /**
     *任务id
     */
    private Long jobId;
    /**
     * 任务名称
     */
    private String jobName;
    /**
     * 任务执行状态 0成功 1失败 2执行中 3系统退出
     */
    private String status;
    /**
     * 任务执行日志
     */
    private String jobMessage;
    /**
     * 任务日志创建时间
     */
    private LocalDateTime createTime;
    /**
     * 任务开始时间
     */
    private LocalDateTime startTime;
    /**
     * 任务停止时间
     */
    private LocalDateTime stopTime;

    public Long getJobLogId() {
        return jobLogId;
    }

    public void setJobLogId(Long jobLogId) {
        this.jobLogId = jobLogId;
    }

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

    public String getJobMessage() {
        return jobMessage;
    }

    public void setJobMessage(String jobMessage) {
        this.jobMessage = jobMessage;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getStopTime() {
        return stopTime;
    }

    public void setStopTime(LocalDateTime stopTime) {
        this.stopTime = stopTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "JobLog{" +
                "jobLogId='" + jobLogId + '\'' +
                ", jobId='" + jobId + '\'' +
                ", jobName='" + jobName + '\'' +
                ", status='" + status + '\'' +
                ", jobMessage='" + jobMessage + '\'' +
                ", createTime=" + createTime +
                ", startTime=" + startTime +
                ", stopTime=" + stopTime +
                '}';
    }
}
