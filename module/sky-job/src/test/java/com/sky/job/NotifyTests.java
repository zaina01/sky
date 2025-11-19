package com.sky.job;

import com.open.request.annotation.Request;
import com.open.request.json.Json;
import com.sky.job.domain.Notify;
import com.sky.job.notify.service.MessageNotify;
import com.sky.job.notify.domain.PushPlusData;
import com.sky.job.notify.enums.NotifyEnum;
import com.sky.job.notify.service.MessageNotifyRegister;
import com.sky.job.service.NotifyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.ConcurrentHashMap;

@SpringBootTest
public class NotifyTests {
    @Autowired
    private NotifyService notifyService;
    @Autowired
    private MessageNotifyRegister messageNotifyRegister;
    @Test
    void insert(){
        PushPlusData pushPlusData = new PushPlusData();
        pushPlusData.setToken("token");
        pushPlusData.setChannel("channel");
        String jsonString = Json.toJSONString(pushPlusData);
        Notify notify = new Notify();
        notify.setNotifyName("pushPlus");
        notify.setData(jsonString);
        int i = notifyService.insertNotify(notify);
        System.out.println(i);
    }
    @Test
    void selectById(){
        Notify notify = notifyService.selectNotifyById(1L);
        System.out.println(notify);
    }
    @Test
    void  updateNotify(){
        Notify notify = notifyService.selectNotifyById(1L);
        PushPlusData pushPlusData = new PushPlusData();
        pushPlusData.setToken("token1");
        pushPlusData.setChannel("channel1");
        String jsonString = Json.toJSONString(pushPlusData);
        notify.setData(jsonString);
        notifyService.updateNotify(notify);
    }
    @Test
    void testNotifyEnum() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        Constructor<?>[] declaredConstructors = NotifyEnum.PushPlus.getMessageNotifyClass().getDeclaredConstructors();
        for (Constructor<?> declaredConstructor : declaredConstructors) {
            if (declaredConstructor.getParameterCount() != 1) {
                continue;
            }
            Class<?> parameterType = declaredConstructor.getParameterTypes()[0];
            Request annotation = parameterType.getAnnotation(Request.class);
            if (annotation == null) {
                continue;
            }
            System.out.println(parameterType);

//            System.out.println(declaredConstructor);
        }
//        configuration.getRequest()

        //        List<String> notifyNames = Arrays.stream(NotifyEnum.values()).map(NotifyEnum::name).toList();
//        Configuration configuration = new Configuration();
//        configuration.addRequest(PushPlusRequest.class);
//        PushPlusRequest request = configuration.getRequest(PushPlusRequest.class);
//
//        messageNotifyRegister.registerMessageNotify(NotifyEnum.PushPlus.name(),NotifyEnum.PushPlus.getMessageNotifyClass().getConstructor(PushPlusRequest.class).newInstance(request));
//        Set<String> registerNotifyNames = messageNotifyRegister.getNotifyNames();
//        List<String> list = notifyNames.stream().filter(notifyName -> !registerNotifyNames.contains(notifyName)).toList();
//        System.out.println(list);
    }
    @Test
    void getNotifyDataColumnTest(){
        Class<? extends MessageNotify> messageNotifyClass = NotifyEnum.PushPlus.getMessageNotifyClass();
        System.out.println(messageNotifyClass);
    }
    @Test
    void testKeySet(){
        ConcurrentHashMap<String,Integer> concurrentHashMap = new ConcurrentHashMap<>();
        concurrentHashMap.put("111",1);
        concurrentHashMap.put("333",3);
        concurrentHashMap.put("222",2);
        concurrentHashMap.put("555",5);
        concurrentHashMap.put("666",6);

        System.out.println(concurrentHashMap.keys().toString());
        System.out.println(concurrentHashMap.values());
    }

}
