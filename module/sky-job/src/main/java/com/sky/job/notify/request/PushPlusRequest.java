package com.sky.job.notify.request;

import com.open.request.annotation.Post;
import com.open.request.annotation.Request;
import com.open.request.annotation.RequestJson;
import com.sky.job.notify.domain.BaseResult;
import com.sky.job.notify.domain.PushPlusData;

@Request
public interface PushPlusRequest {
    @Post("https://www.pushplus.plus/send")
    BaseResult send(@RequestJson PushPlusData data);
}
