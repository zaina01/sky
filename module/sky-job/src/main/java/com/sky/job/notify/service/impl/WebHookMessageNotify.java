package com.sky.job.notify.service.impl;

import com.sky.job.notify.domain.BaseResult;
import com.sky.job.notify.domain.WebHookConfig;
import com.sky.job.notify.domain.WebHookData;
import com.sky.job.notify.domain.WebHookResult;
import com.sky.job.notify.request.WebHookRequest;
import com.sky.job.notify.service.MessageNotify;

public class WebHookMessageNotify implements MessageNotify<WebHookConfig> {
    private WebHookConfig config;
    private final WebHookRequest request;
    public WebHookMessageNotify(WebHookRequest request) {
        this.request = request;
    }
    @Override
    public BaseResult notify(String title, String text) {
        WebHookData webHookData = WebHookData.getInstance(title + "\n" + text);
        WebHookResult send = request.send(this.config, webHookData);
        return new BaseResult(send.errcode(),send.errmsg());
    }

    @Override
    public void setData(WebHookConfig data) {
        this.config = data;
    }
}
