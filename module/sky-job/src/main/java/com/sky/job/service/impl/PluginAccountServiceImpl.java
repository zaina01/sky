package com.sky.job.service.impl;

import io.github.zaina01.request.json.Json;
import com.sky.base.domain.Column;
import com.sky.base.service.TaskService;
import com.sky.base.utils.ColumnUtil;
import com.sky.job.domain.Job;
import com.sky.job.domain.R;
import com.sky.job.exception.ServiceException;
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
        TaskService<?> plugin = pluginContainer.getPlugin();
        List<?> accounts = plugin.getAccounts();
        return Json.toJSONString(R.ok(accounts));
    }

    @Override
    public String getAccount(Job job, String id) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        TaskService plugin = pluginContainer.getPlugin();
        Object account = plugin.getAccount(id);
        return Json.toJSONString(R.ok(account));
    }

    @Override
    public String addAccount(Job job, String formData) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        TaskService plugin = pluginContainer.getPlugin();
        Object o;
        try {
            o = Json.parseObject(formData, pluginContainer.getDataType());
        } catch (RuntimeException e) {
            String message = e.getMessage();
            if (message.contains("no Creators, like default constructor, exist")){
                throw new ServiceException(pluginContainer.getDataType().getName()+"对象不存在默认构造器");
            }else {
                throw e;
            }
        }

        boolean b = plugin.addAccount(o);
        return Json.toJSONString(b ? R.ok() : R.error());
    }

    @Override
    public String deleteAccount(Job job, String id) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        TaskService plugin = pluginContainer.getPlugin();
        boolean b = plugin.deleteAccount(id);
        return Json.toJSONString(b ? R.ok() : R.error());
    }

    @Override
    public String updateAccount(Job job, String formData) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        TaskService plugin = pluginContainer.getPlugin();
        try {
            Method method = plugin.getClass().getMethod("updateAccount", Object.class);
            if (method.isDefault()) {
                return Json.toJSONString(R.error("该插件不持支修改操作"));
            }
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }

        Object o = Json.parseObject(formData, pluginContainer.getDataType());
        boolean b = plugin.updateAccount(o);
        return Json.toJSONString(b ? R.ok() : R.error());
    }

    @Override
    public String AccountsSummary(Job job) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        return Json.toJSONString(R.ok());
    }

    @Override
    public R getAccountColumn(Job job) {
        PluginContainer pluginContainer = pluginManager.getPlugins().get(job.getInvokeTarget());
        Class<?> dataType = pluginContainer.getDataType();
        List<Column> columns = ColumnUtil.generateColumnList(dataType);
        return R.ok(columns);
    }
}
