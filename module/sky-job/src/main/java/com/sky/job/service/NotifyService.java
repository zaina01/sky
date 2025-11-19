package com.sky.job.service;

import com.sky.job.domain.Notify;

import java.util.List;

public interface NotifyService {
    int insertNotify(Notify notify);

    int deleteNotifyById(Long id);


    Notify selectNotifyByName(String notifyName);

    int updateNotify(Notify notify);

    Notify selectNotifyById(Long id);

    List<Notify> selectNotifyList(Notify  notify);
}
