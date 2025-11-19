package com.sky.job.service;

import com.sky.job.domain.Job;
import com.sky.job.domain.R;

public interface PluginAccountService {
    String getAccounts(Job job);

    String getAccount(Job job,String id);

    String addAccount(Job job,String formData);

    String deleteAccount(Job job,String id);

    String updateAccount(Job job,String formData);

    String AccountsSummary(Job job);

    R getAccountColumn(Job job);
}
