package com.sky.job.service.impl;

import com.sky.job.domain.Notify;
import com.sky.job.mapper.NotifyMapper;
import com.sky.job.service.NotifyService;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class NotifyServiceImpl implements NotifyService {

    private final NotifyMapper notifyMapper;
    public NotifyServiceImpl(NotifyMapper notifyMapper) {
        this.notifyMapper = notifyMapper;
    }
    @Override
    public int insertNotify(Notify notify) {
        return notifyMapper.insertNotify(notify);
    }

    @Override
    public int deleteNotifyById(Long id) {
        return notifyMapper.deleteNotifyById(id);
    }

    @Override
    public Notify selectNotifyByName(String notifyName) {
        return notifyMapper.selectNotifyByName(notifyName);
    }

    @Override
    public int updateNotify(Notify notify) {
        return notifyMapper.updateNotify(notify);
    }

    @Override
    public Notify selectNotifyById(Long id) {
        return notifyMapper.selectNotifyById(id);
    }

    @Override
    public List<Notify> selectNotifyList(Notify notify) {
        return notifyMapper.selectNotifyList(notify);
    }
}
