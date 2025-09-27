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
    JobLogServiceImpl(JobLogMapper JobLogMapper) {
        this.JobLogMapper = JobLogMapper;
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
        return JobLogMapper.insertJobLog(JobLog);
    }

    @Override
    public int updateJobLog(JobLog JobLog) {
        return JobLogMapper.updateJobLog(JobLog);
    }

    @Override
    public int deleteJobLogById(Long id) {
        return JobLogMapper.deleteJobLogById(id);
    }

    @Override
    public List<JobLog> selectJobLogByJobId(Long jobId) {
        return JobLogMapper.selectJobLogByJobId(jobId);
    }
}
