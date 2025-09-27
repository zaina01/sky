package com.sky.job.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.job.domain.JobLog;
import com.sky.job.domain.R;
import com.sky.job.service.JobLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/log")
public class JobLogController {
    private final JobLogService jobLogService;

    public JobLogController(JobLogService jobLogService) {
        this.jobLogService = jobLogService;
    }


    @GetMapping()
    public R selectJobList(Long jobId, Integer pageNum, Integer pageSize) {
        try (Page<JobLog> _ = PageHelper.startPage(pageNum, pageSize)) {
            List<JobLog> jobLogs = jobLogService.selectJobLogByJobId(jobId);
            return R.ok(new PageInfo<>(jobLogs));
        }
    }
}
