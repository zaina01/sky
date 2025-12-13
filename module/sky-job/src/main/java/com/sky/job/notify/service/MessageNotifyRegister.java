package com.sky.job.notify.service;

import io.github.zaina01.request.Configuration;
import io.github.zaina01.request.annotation.Request;
import io.github.zaina01.request.json.Json;
import com.sky.job.domain.Notify;
import com.sky.job.exception.ServiceException;
import com.sky.job.notify.enums.NotifyEnum;
import com.sky.job.service.NotifyService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
@Service
public class MessageNotifyRegister {
    private final NotifyService notifyService;
    private final Map<String, MessageNotify<?>> messageNotifyMap=new ConcurrentHashMap<>();
    private final Configuration configuration=new Configuration();

    public MessageNotifyRegister(NotifyService notifyService) {
        this.notifyService = notifyService;
    }

    public MessageNotify<?> registerMessageNotify(String NotifyName, NotifyEnum notifyEnum) {
        Notify notify = notifyService.selectNotifyByName(NotifyName);
        if (notify == null || !StringUtils.hasText(notify.getData())) {
            throw new ServiceException(NotifyName+"未查询到服务 或 未配置数据");
        }
        MessageNotify<?>  messageNotify=null;
        Class<? extends MessageNotify<?>> messageNotifyClass = notifyEnum.getMessageNotifyClass();
        Class<?> dataType = notifyEnum.getDataType();
        Constructor<?>[] declaredConstructors = messageNotifyClass.getDeclaredConstructors();
        for (Constructor<?> declaredConstructor : declaredConstructors) {
            if (declaredConstructor.getParameterCount() != 1) {
                continue;
            }
            Class<?> parameterType = declaredConstructor.getParameterTypes()[0];
            Request annotation = parameterType.getAnnotation(Request.class);
            if (annotation == null) {
                continue;
            }
            configuration.addRequest(parameterType);
            Object request = configuration.getRequest(parameterType);
            try {
                messageNotify= (MessageNotify<?>) declaredConstructor.newInstance(request);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException(e);
            }
            break;
        }
        if (messageNotify==null) {
            throw new ServiceException(messageNotifyClass+" 类没有符合条件的构造方法");
        }
        messageNotify.setData0(Json.parseObject(notify.getData(),dataType));
        return messageNotifyMap.put(NotifyName,messageNotify);
    }
    public MessageNotify<?> getMessageNotify(String NotifyName){
        return messageNotifyMap.get(NotifyName);
    }
    public Set<String> getNotifyNames(){
        return messageNotifyMap.keySet();
    }
    public List<MessageNotify<?>> getMessageNotifyList(){
        return new ArrayList<>(messageNotifyMap.values());
    }

    public MessageNotify<?> removeMessageNotify(String NotifyName){
        return messageNotifyMap.remove(NotifyName);
    }
}
