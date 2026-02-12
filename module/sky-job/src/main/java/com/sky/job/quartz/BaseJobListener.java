package com.sky.job.quartz;

import com.sky.base.service.LogMessage;
import com.sky.job.domain.Job;
import com.sky.job.domain.JobLog;
import com.sky.job.mapper.JobMapper;
import com.sky.job.service.JobLogService;
import com.sky.job.service.impl.JobChangeService;
import com.sky.job.service.impl.JobLogChangeService;
import com.sky.job.service.impl.LogMessageImpl;
import com.sky.job.utils.ExceptionUtil;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.JobListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
@Component
public class BaseJobListener implements JobListener {
    private static final Logger log = LoggerFactory.getLogger(BaseJobListener.class);
    private final JobLogService  jobLogService;
    private final JobMapper jobMapper;
    private final JobChangeService jobChangeService;
    private final JobLogChangeService jobLogChangeService;
    BaseJobListener(JobLogService jobLogService, JobMapper jobMapper, JobChangeService jobChangeService,
                    JobLogChangeService  jobLogChangeService) {
        this.jobLogService = jobLogService;
        this.jobMapper = jobMapper;
        this.jobChangeService = jobChangeService;
        this.jobLogChangeService = jobLogChangeService;
    }

    @Override
    public String getName() {
        return "BaseJobListener";
    }

    @Override
    public void jobToBeExecuted(JobExecutionContext context) {
        Object o = context.getMergedJobDataMap().get("jobData");
        Job job = (Job) o;
        job.setExecutedStatus("1");
        jobMapper.updateExecutedStatus(job);
        jobChangeService.statusChange(job);
        JobLog jobLog = new JobLog();
        jobLog.setJobId(job.getJobId());
        jobLog.setStatus("2");
        jobLog.setJobName(job.getJobName());
        jobLog.setStartTime(LocalDateTime.now());
        LogMessage logMessage = new LogMessageImpl(jobLogService,jobLog,jobLogChangeService);
        context.getMergedJobDataMap().put("logMessage",logMessage);
    }

    @Override
    public void jobExecutionVetoed(JobExecutionContext context) {
        Job job= (Job) context.getMergedJobDataMap().get("jobData");
        if (job!=null){
            log.warn("{}任务被否决",job.getJobName());
        }

    }

    @Override
    public void jobWasExecuted(JobExecutionContext context, JobExecutionException jobException) {
        Job job = (Job) context.getMergedJobDataMap().get("jobData");
        LogMessage logMessage = (LogMessage) context.getMergedJobDataMap().get("logMessage");
        job.setExecutedStatus("0");
        jobMapper.updateExecutedStatus(job);
        jobChangeService.statusChange(job);
        if (jobException==null){
            logMessage.end();

        }else  {

            String stackTraceInfo = ExceptionUtil.getStackTraceInfo(jobException);
            log.error("任务执行异常{}",stackTraceInfo);
            logMessage.exceptionEnd(stackTraceInfo);
        }
    }
}
