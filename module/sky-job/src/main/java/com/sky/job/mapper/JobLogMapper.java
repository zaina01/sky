package com.sky.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.job.domain.JobLog;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface JobLogMapper extends BaseMapper<JobLog> {
    public List<JobLog> selectJobLogList();
    public JobLog selectJobLogById(Long id);
    public int insertJobLog(JobLog JobLog);
    public int updateJobLog(JobLog JobLog);
    public int deleteJobLogById(Long id);
}
