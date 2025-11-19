package com.sky.job.mapper;

import com.sky.job.domain.Notify;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NotifyMapper {
    int insertNotify(Notify notify);

    int deleteNotifyById(Long id);

    int updateNotify(Notify notify);

    Notify selectNotifyById(Long id);

    List<Notify> selectNotifyList(Notify  notify);

    Notify selectNotifyByName(String notifyName);
}
