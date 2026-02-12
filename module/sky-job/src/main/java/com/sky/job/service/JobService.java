package com.sky.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.job.domain.JarFileUploadRequest;
import com.sky.job.domain.Job;
import com.sky.job.domain.R;
import com.sky.job.domain.UnloadPluginResult;
import org.quartz.SchedulerException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface JobService extends IService<Job> {
    /**
     * 查询所有任务
     *
     * @return 任务集合
     */
    List<Job> selectJobList(Job job);

    /**
     * 根据id查询任务
     *
     * @param id 任务id
     * @return 任务
     */
    Job selectJobById(Long id);

    /**
     * 新增任务
     *
     * @param job 任务
     * @return 影响行数
     */
    int insertJob(Job job) throws SchedulerException;

    /**
     * 修改任务
     *
     * @param job 任务
     * @return 影响行数
     */
    int updateJob(Job job) throws SchedulerException;

    /**
     * 删除任务
     *
     * @param id 任务id
     * @return 操作是否成功
     */
    R<?> deleteJobById(Long id) throws Exception;

    int selectCountJobByLoaderId(Long pluginLoaderId);

    Job selectJobByInvokeTarget(String invokeTarget);

    /**
     * 暂停热任务
     *
     * @param id 任务id
     * @return 影响行数
     */
    int pauseJob(Long id) throws SchedulerException;

    /**
     * 恢复任务
     *
     * @param id 任务id
     * @return 影响行数
     */
    int resumeJob(Long id) throws SchedulerException;


    /**
     * 更新插件jar包
     *
     * @param jarFileUploadRequest 文件
     */
    UnloadPluginResult updatePluginJar(JarFileUploadRequest jarFileUploadRequest) throws Exception;

    boolean installPluginJar(JarFileUploadRequest jarFileUploadRequest) throws IOException;

    Path resolve(String dir) throws IOException;

    void loadPluginJar(Job job, Path path,ClassLoader loader) throws Exception;

    boolean unloadPluginJar(Job job, Path path) throws Exception;

    /**
     * 执行任务
     * @param job 任务对象
     * @return boolean
     * @throws SchedulerException
     */
    boolean run(Job job) throws SchedulerException;

    int resetExecutedStatus();
}
