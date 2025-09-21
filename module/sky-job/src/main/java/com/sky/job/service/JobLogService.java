package com.sky.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.job.domain.JobLog;

import java.util.List;

public interface JobLogService extends IService<JobLog> {
    public List<JobLog> selectJobLogList();
    public JobLog selectJobLogById(Long id);
    public int insertJobLog(JobLog JobLog);
    public int updateJobLog(JobLog JobLog);
    public int deleteJobLogById(Long id);
}
