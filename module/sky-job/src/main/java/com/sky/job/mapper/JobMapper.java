package com.sky.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.job.domain.Job;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface JobMapper extends BaseMapper<Job> {
    List<Job> selectJobList(Job job);
    Job selectJobById(Long id);
    int insertJob(Job job);
    int updateJob(Job job);

    int updateExecutedStatus(Job job);

    int deleteJobById(Long id);
    int selectCountJobByLoaderId(Long pluginLoaderId);
    Job selectJobByInvokeTarget(String invokeTarget);

    int resetExecutedStatus();
}
