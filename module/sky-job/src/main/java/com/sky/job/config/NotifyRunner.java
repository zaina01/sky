package com.sky.job.config;

import com.sky.job.domain.Notify;
import com.sky.job.notify.domain.WebHookConfig;
import com.sky.job.notify.enums.NotifyEnum;
import com.sky.job.notify.service.MessageNotifyRegister;
import com.sky.job.service.NotifyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotifyRunner implements ApplicationRunner {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final MessageNotifyRegister messageNotifyRegister;
    private final NotifyService  notifyService;
    public NotifyRunner(MessageNotifyRegister messageNotifyRegister, NotifyService notifyService) {
        this.messageNotifyRegister = messageNotifyRegister;
        this.notifyService = notifyService;
    }


    @Override
    public void run(ApplicationArguments args) throws Exception {
        List<Notify> notifies = notifyService.selectNotifyList(new Notify());
        notifies.stream().filter(notify -> notify.getUpdateTime()!=null).forEach(notify -> {
            String notifyName = notify.getNotifyName();
            NotifyEnum notifyEnum = NotifyEnum.valueOf(notifyName);
            messageNotifyRegister.registerMessageNotify(notifyName,notifyEnum);
        });
    }
}
