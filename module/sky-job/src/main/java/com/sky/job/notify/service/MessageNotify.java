package com.sky.job.notify.service;

import com.sky.job.notify.domain.BaseResult;

public interface MessageNotify<T> {
    BaseResult notify(String title, String text);
    default void setData0(Object data){
        this.setData((T) data);
    }
    void setData(T data);
}
