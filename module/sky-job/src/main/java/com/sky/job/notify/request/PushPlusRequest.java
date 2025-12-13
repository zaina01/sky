package com.sky.job.notify.request;

import io.github.zaina01.request.annotation.Post;
import io.github.zaina01.request.annotation.Request;
import io.github.zaina01.request.annotation.RequestBody;
import com.sky.job.notify.domain.BaseResult;
import com.sky.job.notify.domain.PushPlusData;

@Request
public interface PushPlusRequest {
    @Post("https://www.pushplus.plus/send")
    BaseResult send(@RequestBody PushPlusData data);
}
