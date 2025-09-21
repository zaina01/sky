package com.sky.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.job.domain.Job;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface JobMapper extends BaseMapper<Job> {
    public List<Job> selectJobList();
    public Job selectJobById(Long id);
    public int insertJob(Job job);
    public int updateJob(Job job);
    public int deleteJobById(Long id);

    Job selectJobByInvokeTarget(String invokeTarget);
}
