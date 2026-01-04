package com.sky.job.controller;

import com.sky.job.domain.Job;
import com.sky.job.domain.R;
import com.sky.job.exception.ServiceException;
import com.sky.job.manager.PluginManager;
import com.sky.job.service.JobService;
import com.sky.job.service.PluginAccountService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/plugin/account",produces={"application/json"})
public class PluginAccountController {
    private final PluginAccountService pluginAccountService;
    private final JobService jobService;
    public PluginAccountController(PluginAccountService pluginAccountService, JobService jobService, PluginManager pluginManager) {
        this.pluginAccountService = pluginAccountService;
        this.jobService = jobService;
    }
    @GetMapping("/accounts/{jobId}")
    public String getAccounts(@PathVariable Long jobId) {
        Job job = jobService.selectJobById(jobId);
        if (job == null) throw new ServiceException("未知的任务id");
        return pluginAccountService.getAccounts(job);
    }


    @GetMapping("/account/{jobId}/{id}")
    public String getAccount(@PathVariable Long jobId, @PathVariable String id) {
        Job job = jobService.selectJobById(jobId);
        if (job == null) throw new ServiceException("未知的任务id");
        return pluginAccountService.getAccount(job,id);
    }


    @PostMapping("/account/{jobId}")
    public String addAccount(@PathVariable Long jobId,@RequestBody String formData) {
        Job job = jobService.selectJobById(jobId);
        if (job == null) throw new ServiceException("未知的任务id");
        return pluginAccountService.addAccount(job,formData);
    }

    @DeleteMapping("/account/{jobId}/{id}")
    public String deleteAccount(@PathVariable Long jobId,@PathVariable String id) {
        Job job = jobService.selectJobById(jobId);
        if (job == null) throw new ServiceException("未知的任务id");
        return pluginAccountService.deleteAccount(job,id);
    }

    @PutMapping("/account/{jobId}")
    public String updateAccount(@PathVariable Long jobId,@RequestBody String formData) {
        Job job = jobService.selectJobById(jobId);
        if (job == null) throw new ServiceException("未知的任务id");
        return pluginAccountService.updateAccount(job,formData);
    }
    @GetMapping("/column/{jobId}")
    public R<?> getAccountColumn(@PathVariable Long jobId){
        Job job = jobService.selectJobById(jobId);
        if (job == null) throw new ServiceException("未知的任务id");
        return pluginAccountService.getAccountColumn(job);
    }
}
