package com.sky.job.controller;

import io.github.zaina01.request.json.Json;
import com.sky.base.annotation.ColumnInfo;
import com.sky.base.domain.Column;
import com.sky.base.utils.ColumnUtil;
import com.sky.job.domain.Notify;
import com.sky.job.domain.R;
import com.sky.job.notify.enums.NotifyEnum;
import com.sky.job.notify.service.MessageNotifyRegister;
import com.sky.job.service.NotifyService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/notify")
public class NotifyController {
    private final NotifyService notifyService;
    private final MessageNotifyRegister messageNotifyRegister;

    public NotifyController(NotifyService notifyService, MessageNotifyRegister messageNotifyRegister) {
        this.notifyService = notifyService;
        this.messageNotifyRegister = messageNotifyRegister;
    }

    @GetMapping("/services")
    public R<?> selectNotifyServices() {
        List<String> notifyNames = Arrays.stream(NotifyEnum.values()).map(NotifyEnum::name).toList();

//        Set<String> registerNotifyNames = messageNotifyRegister.getNotifyNames();
        List<Notify> notifies = notifyService.selectNotifyList(new Notify());
        Set<String> registerNotifyNames = notifies.stream().map(Notify::getNotifyName).collect(Collectors.toSet());
        List<String> list = notifyNames.stream().filter(notifyName -> !registerNotifyNames.contains(notifyName)).toList();
        return R.ok(list);
    }
    @GetMapping
    public R<?> selectNotifyList() {
        List<Notify> notifies = notifyService.selectNotifyList(new Notify());
        return R.ok(notifies);
    }
    @PostMapping("/{notifyName}")
    public R<?> addNotify(@PathVariable String notifyName) {
        if (notifyService.selectNotifyByName(notifyName) != null) {
            return R.error("不能重复添加");
        }
        Notify notify = new Notify();
        notify.setStatus("0");
        try {
            NotifyEnum notifyEnum = NotifyEnum.valueOf(notifyName);
            notify.setNotifyName(notifyEnum.name());
            int i = notifyService.insertNotify(notify);
            return i > 0 ? R.ok() : R.error();
        } catch (IllegalArgumentException e) {
            return R.error("未知的服务");
        }
    }

    @DeleteMapping("{notifyId}")
    public R<?> removeNotify(@PathVariable Long notifyId) {
        Notify notify = notifyService.selectNotifyById(notifyId);
        if (notify == null) {
            return R.error("未知错误");
        }
        int i = notifyService.deleteNotifyById(notifyId);
        if (i > 0) {
            messageNotifyRegister.removeMessageNotify(notify.getNotifyName());
            return R.ok();
        }
        return R.error();
    }
    @GetMapping("/data/{notifyId}")
    public R<?> getNotifyData(@PathVariable Long notifyId) {
        Notify notify = notifyService.selectNotifyById(notifyId);
        if (notify == null) {
            return R.error("未知错误");
        }
        String notifyName = notify.getNotifyName();
        NotifyEnum notifyEnum = NotifyEnum.valueOf(notifyName);
        Class<?> dataType = notifyEnum.getDataType();
        String data = notify.getData();
        if (data==null){
            try {
                return R.ok(dataType.getDeclaredConstructor().newInstance());
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                     NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }else{
            return R.ok(Json.parseObject(data,dataType));
        }
    }
    @GetMapping("/dataColumn/{notifyId}")
    public R<?> getNotifyDataColumn(@PathVariable Long notifyId) {
        Notify notify = notifyService.selectNotifyById(notifyId);
        if (notify == null) {
            return R.error("未知错误");
        }
        String notifyName = notify.getNotifyName();
        NotifyEnum notifyEnum = NotifyEnum.valueOf(notifyName);
        Class<?> dataType = notifyEnum.getDataType();
        List<Column> columns = ColumnUtil.generateColumnList(dataType);
        return R.ok(columns);
    }
    @PutMapping("{notifyId}")
    public R<?> updateNotifyData(@PathVariable Long notifyId, @RequestBody String data) throws Throwable {
        if (!StringUtils.hasText(data)) {
            return R.error("数据未知错误");
        }
        Notify notify = notifyService.selectNotifyById(notifyId);
        if (notify == null) {
            return R.error("未知错误");
        }
        String notifyName = notify.getNotifyName();
        NotifyEnum notifyEnum = NotifyEnum.valueOf(notifyName);
        Class<?> dataType = notifyEnum.getDataType();
        Object o = Json.parseObject(data, dataType);
        Field[] fields = dataType.getDeclaredFields();
        MethodHandles.Lookup lookup =MethodHandles.privateLookupIn(dataType,MethodHandles.lookup());
        for (Field field : fields) {
            ColumnInfo annotation = field.getAnnotation(ColumnInfo.class);
            if (annotation != null && annotation.required()) {
                MethodHandle getter = lookup.findGetter(dataType, field.getName(), field.getType());
                Object invoke = getter.invoke(o);
                if (invoke == null) {
                    return R.error(field.getName()+"是必须的");
                }
                if (invoke instanceof String) {
                    if (!StringUtils.hasText((String) invoke)){
                        return R.error(field.getName()+"不能是空文本");
                    }
                }

            }
        }
        notify.setData(Json.toJSONString(o));
        notify.setStatus("1");
        int i = notifyService.updateNotify(notify);
        messageNotifyRegister.removeMessageNotify(notifyName);
        messageNotifyRegister.registerMessageNotify(notifyName,NotifyEnum.valueOf(notifyName));
        return i > 0 ? R.ok() : R.error();
    }

    @PutMapping("/status/{notifyId}")
    public R<?> updateStatus(@PathVariable Long notifyId) {
        Notify notify = notifyService.selectNotifyById(notifyId);
        if (notify == null) {
            return R.error("未知错误");
        }
        String status = notify.getStatus();
        if (!StringUtils.hasText(status)){
         return R.error("状态异常");
        }
        if (status.equals("0")){
            return R.error("需要配置后才可启用");
        }
        notify.setStatus(status.equals("1") ? "2" : "1");
        String notifyName = notify.getNotifyName();
        int i = notifyService.updateNotify(notify);
        messageNotifyRegister.removeMessageNotify(notifyName);
        if (notify.getStatus().equals("1")) {
            messageNotifyRegister.registerMessageNotify(notifyName,NotifyEnum.valueOf(notifyName));
        }
        return i > 0 ? R.ok() : R.error();
    }
}
