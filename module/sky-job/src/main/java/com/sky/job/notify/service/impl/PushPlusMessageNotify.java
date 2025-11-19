package com.sky.job.notify.service.impl;

import com.sky.job.notify.domain.BaseResult;
import com.sky.job.notify.domain.PushPlusData;
import com.sky.job.notify.request.PushPlusRequest;
import com.sky.job.notify.service.MessageNotify;

public class PushPlusMessageNotify implements MessageNotify<PushPlusData> {
    private final PushPlusRequest request;
    private PushPlusData pushPlusData;

    public PushPlusMessageNotify(PushPlusRequest request) {
        this.request = request;
    }

    @Override
    public BaseResult notify(String title, String text) {
        try {
            PushPlusData clone = pushPlusData.clone();
            clone.setTitle(title);
            clone.setContent(text);
            return request.send(clone);
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void setData(PushPlusData pushPlusData) {
        this.pushPlusData = pushPlusData;
    }
}
