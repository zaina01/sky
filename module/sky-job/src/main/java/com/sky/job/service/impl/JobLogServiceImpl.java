package com.sky.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.job.domain.JobLog;
import com.sky.job.mapper.JobLogMapper;
import com.sky.job.service.JobLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobLogServiceImpl extends ServiceImpl<JobLogMapper, JobLog> implements JobLogService {
    private final JobLogMapper JobLogMapper;
    private final JobLogChangeService jobLogChangeService;
    public JobLogServiceImpl(JobLogMapper JobLogMapper, JobLogChangeService jobLogChangeService) {
        this.JobLogMapper = JobLogMapper;
        this.jobLogChangeService = jobLogChangeService;
    }
    @Override
    public List<JobLog> selectJobLogList() {
        return JobLogMapper.selectJobLogList();
    }

    @Override
    public JobLog selectJobLogById(Long id) {
        return JobLogMapper.selectJobLogById(id);
    }

    @Override
    public int insertJobLog(JobLog JobLog) {
        int inserted = JobLogMapper.insertJobLog(JobLog);
        if (inserted > 0) {
            jobLogChangeService.addStatusChange(JobLog);
        }
        return inserted;
    }

    @Override
    public int updateJobLog(JobLog JobLog) {
        int i = JobLogMapper.updateJobLog(JobLog);
        if (i > 0) {
            System.out.println("执行发送");
            jobLogChangeService.statusChange(JobLog);
        }
        return i;
    }

    @Override
    public int deleteJobLogById(Long id) {
        return JobLogMapper.deleteJobLogById(id);
    }

    @Override
    public List<JobLog> selectJobLogByJobId(Long jobId) {
        return JobLogMapper.selectJobLogByJobId(jobId);
    }

    @Override
    public int resetStatus() {
        return JobLogMapper.resetStatus();
    }
}
