package com.sky.base.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public interface LogMessage {
    Executor virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
    void print(String message);
    void printAsync(String message);
    void print(String message,boolean isRefresh);

    void refresh();

    default void println(String message){
        print(message+"\n");
    }

    default void printlnAsync(String message){
        this.printAsync((message+"\n"));
    }
    default void carryTimePrint(String message){
        String dateFormat = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"));
        String format = String.format("[%s]：%s", dateFormat, message);
        print(format);
    }
    void carryTimePrintAsync(String message);
    default void carryTimePrintln(String message){
        this.carryTimePrint(message+"\n");
    }
    default void carryTimePrintlnAsync(String message){
        this.carryTimePrintAsync(message+"\n");
    }
    void pushMessage(String title);
    void pushMessage(String title,String text);
    void end();
    void exceptionEnd(String  message);
}
