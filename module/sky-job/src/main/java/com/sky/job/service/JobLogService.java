package com.sky.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.job.domain.JobLog;

import java.util.List;

public interface JobLogService extends IService<JobLog> {
    List<JobLog> selectJobLogList();
    JobLog selectJobLogById(Long id);
    int insertJobLog(JobLog JobLog);
    int updateJobLog(JobLog JobLog);
    int deleteJobLogById(Long id);

    List<JobLog> selectJobLogByJobId(Long jobId);

    int resetStatus();
}
