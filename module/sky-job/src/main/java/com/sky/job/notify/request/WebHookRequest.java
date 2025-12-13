package com.sky.job.notify.request;

import io.github.zaina01.request.annotation.Param;
import io.github.zaina01.request.annotation.Post;
import io.github.zaina01.request.annotation.Request;
import io.github.zaina01.request.annotation.RequestBody;
import com.sky.job.notify.domain.WebHookConfig;
import com.sky.job.notify.domain.WebHookData;
import com.sky.job.notify.domain.WebHookResult;

@Request
public interface WebHookRequest {
    @Post("https://qyapi.weixin.qq.com/cgi-bin/webhook/send")
    WebHookResult send(@Param WebHookConfig webHookConfig, @RequestBody WebHookData data);
}
