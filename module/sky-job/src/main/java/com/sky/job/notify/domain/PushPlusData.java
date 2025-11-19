package com.sky.job.notify.domain;

import com.sky.base.annotation.ColumnInfo;

public class PushPlusData implements Cloneable{
    @ColumnInfo(value = "token令牌",required=true)
    private String token;
    private String title;
    private String content;
    @ColumnInfo("topic群组编码")
    private String topic;
    @ColumnInfo("template发送模板")
    private String template;
    @ColumnInfo("channel发送渠道")
    private String channel;
    @ColumnInfo("webhook编码")
    private String webhook;
    @ColumnInfo("callbackUrl回调地址")
    private String callbackUrl;
    @ColumnInfo("to好友令牌")
    private String to;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getWebhook() {
        return webhook;
    }

    public void setWebhook(String webhook) {
        this.webhook = webhook;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    @Override
    public String toString() {
        return "PushPlusData{" +
                "token='" + token + '\'' +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", topic='" + topic + '\'' +
                ", template='" + template + '\'' +
                ", channel='" + channel + '\'' +
                ", webhook='" + webhook + '\'' +
                ", callbackUrl='" + callbackUrl + '\'' +
                ", to='" + to + '\'' +
                '}';
    }

    @Override
    public PushPlusData clone() throws CloneNotSupportedException {
        return (PushPlusData) super.clone();
    }
}
