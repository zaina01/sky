package com.sky.job.notify.enums;

import com.sky.job.notify.service.MessageNotify;
import com.sky.job.notify.service.impl.PushPlusMessageNotify;
import com.sky.job.notify.service.impl.WebHookMessageNotify;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public enum NotifyEnum {
    PushPlus(PushPlusMessageNotify.class),
    WebHook(WebHookMessageNotify .class);
//    private final String notifyName;
    private final Class<? extends MessageNotify<?>> messageNotifyClass;
    private final Class<?> dataType;
    NotifyEnum(Class<? extends MessageNotify<?>> messageNotifyClass){
        this.messageNotifyClass = messageNotifyClass;
        Type[] genericInterfaces = messageNotifyClass.getGenericInterfaces();
        ParameterizedType parameterizedType = (ParameterizedType) genericInterfaces[0];
        Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
        this.dataType = (Class<?>) actualTypeArguments[0];
    }
//    NotifyEnum(String notifyName, Class<MessageNotify> messageNotifyClass){
//        this.notifyName = notifyName;
//        this.messageNotifyClass = messageNotifyClass;
//    }
//    public String getNotifyName(){
//        return notifyName;
//    }

    public Class<? extends MessageNotify<?>> getMessageNotifyClass() {
        return messageNotifyClass;
    }
    public Class<?> getDataType() {
        return dataType;
    }
}
