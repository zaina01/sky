package com.sky.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.job.domain.Job;
import org.quartz.SchedulerException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface JobService extends IService<Job> {
    /**
     * 查询所有任务
     * @return
     */
    public List<Job> selectJobList();

    /**
     * 根据id查询任务
     * @param id
     * @return
     */
    public Job selectJobById(Long id);

    /**
     * 新增任务
     * @param job
     * @return
     */
    public int insertJob(Job job) throws SchedulerException;

    /**
     * 修改任务
     * @param job
     * @return
     */
    public int updateJob(Job job) throws SchedulerException;

    /**
     * 删除任务
     * @param id
     * @return
     */
    public boolean deleteJobById(Long id) throws Exception;
    public Job selectJobByInvokeTarget(String invokeTarget);

    /**
     * 暂停热任务
     * @param id
     * @return
     */
    public int pauseJob(Long id) throws SchedulerException;

    /**
     * 恢复任务
     * @param id
     * @return
     */
    public int resumeJob(Long id) throws SchedulerException;


    /**
     * 更新插件jar包
     * @param file
     */
    void updatePluginJar(MultipartFile file,Path path) throws Exception;

    boolean installPluginJar(MultipartFile file,Path path) throws IOException;
    Path resolve(MultipartFile file) throws IOException;

    public void loadPluginJar(Job job,Path path) throws Exception;

    public void unloadPluginJar(Job job,Path path) throws Exception;
}
