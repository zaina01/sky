package com.sky.job.utils;

import io.github.zaina01.request.json.Json;
import com.sky.job.notify.domain.BaseResult;
import com.sky.job.notify.service.MessageNotify;
import com.sky.job.notify.service.MessageNotifyRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class MessageNotifyUtils {
    private static final Logger log = LoggerFactory.getLogger(MessageNotifyUtils.class);

    public static CompletableFuture<List<String>> sendAllMessageNotify(String title, String text){
        MessageNotifyRegister messageNotifyRegister = SpringContextHolder.getBean(MessageNotifyRegister.class);
        List<MessageNotify<?>> messageNotifyList = messageNotifyRegister.getMessageNotifyList();
        List<CompletableFuture<BaseResult>>  futures = new ArrayList<>();
        Set<String> notifyNames = messageNotifyRegister.getNotifyNames();
        LinkedList<String> notifyNamesList = new LinkedList<>(notifyNames);
        messageNotifyList.forEach(messageNotify -> {
            CompletableFuture<BaseResult> baseResultCompletableFuture = CompletableFuture.supplyAsync(() -> messageNotify.notify(title, text));
            futures.add(baseResultCompletableFuture);
        });
        CompletableFuture<Void> all  = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        // 任务成功，返回正常结果
        return all.thenApply(_ -> futures.stream().map(future->future.handle((result, throwable)->{
            String notifyName = notifyNamesList.removeFirst();
            if (throwable != null) {
                // 异步任务执行过程中发生异常，返回一个表示失败的兜底结果
                BaseResult baseResult = new BaseResult();
                baseResult.setCode(500);
                baseResult.setMsg(throwable.getMessage());
                log.error("{}:{}", notifyName, Json.toJSONString(baseResult));
                return notifyName+":"+baseResult.getMsg();
            }
            // 任务成功，返回正常结果
            return notifyName+":"+result.getMsg();
        })).map(CompletableFuture::join).toList());
    }
}
