package com.sky.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.job.domain.JobLog;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface JobLogMapper extends BaseMapper<JobLog> {
    List<JobLog> selectJobLogList();
    JobLog selectJobLogById(Long id);
    int insertJobLog(JobLog JobLog);
    int updateJobLog(JobLog JobLog);
    int deleteJobLogById(Long id);

    List<JobLog> selectJobLogByJobId(Long jobId);

    int resetStatus();
}
