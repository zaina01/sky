package com.sky.job.service.impl;

import com.sky.base.domain.Column;
import com.sky.base.service.JsonConverter;
import com.sky.base.service.TaskService;
import com.sky.base.utils.ColumnUtil;
import com.sky.job.domain.Job;
import com.sky.job.domain.R;
import com.sky.job.manager.PluginManager;
import com.sky.job.plugin.PluginContainer;
import com.sky.job.service.PluginAccountService;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.List;

@Service
public class PluginAccountServiceImpl implements PluginAccountService {

    private final PluginManager pluginManager;

    PluginAccountServiceImpl(PluginManager pluginManager) {
        this.pluginManager = pluginManager;
    }

    @Override
    public String getAccounts(Job job) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        JsonConverter jsonConverter = pluginContainer.getJsonConverter();
        TaskService<?> plugin = pluginContainer.getPlugin();
        List<?> accounts = plugin.getAccounts();
        return jsonConverter.toJSONString(R.ok(accounts));
    }

    @Override
    public String getAccount(Job job, String id) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        JsonConverter jsonConverter = pluginContainer.getJsonConverter();
        TaskService plugin = pluginContainer.getPlugin();
        Object account = plugin.getAccount(id);
        return jsonConverter.toJSONString(R.ok(account));
    }

    @Override
    public String addAccount(Job job, String formData) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        JsonConverter jsonConverter = pluginContainer.getJsonConverter();
        TaskService plugin = pluginContainer.getPlugin();
        Object o = jsonConverter.parseObject(formData, pluginContainer.getDataType());
        boolean b = plugin.addAccount(o);
        return jsonConverter.toJSONString(b ? R.ok() : R.error());
    }

    @Override
    public String deleteAccount(Job job, String id) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        JsonConverter jsonConverter = pluginContainer.getJsonConverter();
        TaskService plugin = pluginContainer.getPlugin();
        boolean b = plugin.deleteAccount(id);
        return jsonConverter.toJSONString(b ? R.ok() : R.error());
    }

    @Override
    public String updateAccount(Job job, String formData) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        JsonConverter jsonConverter = pluginContainer.getJsonConverter();
        TaskService plugin = pluginContainer.getPlugin();
        try {
            Method method = plugin.getClass().getMethod("updateAccount", Object.class);
            if (method.isDefault()) {
                return jsonConverter.toJSONString(R.error("该插件不持支修改操作"));
            }
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }

        Object o = jsonConverter.parseObject(formData, pluginContainer.getDataType());
        boolean b = plugin.updateAccount(o);
        return jsonConverter.toJSONString(b ? R.ok() : R.error());
    }

    @Override
    public String AccountsSummary(Job job) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        JsonConverter jsonConverter = pluginContainer.getJsonConverter();
        return jsonConverter.toJSONString(R.ok());
    }

    @Override
    public R getAccountColumn(Job job) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        Class<?> dataType = pluginContainer.getDataType();
        List<Column> columns = ColumnUtil.generateColumnList(dataType);
        return R.ok(columns);
    }
}
