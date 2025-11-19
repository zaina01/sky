package com.sky.job.notify.request;

import com.open.request.annotation.Param;
import com.open.request.annotation.Post;
import com.open.request.annotation.Request;
import com.open.request.annotation.RequestJson;
import com.sky.job.notify.domain.WebHookConfig;
import com.sky.job.notify.domain.WebHookData;
import com.sky.job.notify.domain.WebHookResult;

@Request
public interface WebHookRequest {
    @Post("https://qyapi.weixin.qq.com/cgi-bin/webhook/send")
    WebHookResult send(@Param WebHookConfig webHookConfig, @RequestJson WebHookData data);
}
