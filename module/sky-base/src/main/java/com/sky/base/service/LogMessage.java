package com.sky.base.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public interface LogMessage {

    void print(String message);
    void print(String message,boolean isRefresh);
    void refresh();
    default void println(String message){
        print(message+"\n");
    };
    default void carryTimePrint(String message){
        String dateFormat = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"));
        String format = String.format("[%s]：%s", dateFormat, message);
        print(format);
    };
    default void carryTimePrintln(String message){
        this.carryTimePrint(message+"\n");
    }

    void pushMessage(String title);
    void pushMessage(String title,String text);

}
