package com.sky.job.notify.domain;

import com.sky.base.annotation.ColumnInfo;

public class WebHookConfig {
    @ColumnInfo(value = "key",required=true)
    private String key;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    @Override
    public String toString() {
        return "WebHookConfig{" +
                "key='" + key + '\'' +
                '}';
    }
}
