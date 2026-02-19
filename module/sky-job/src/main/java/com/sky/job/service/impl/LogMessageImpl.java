package com.sky.job.service.impl;

import com.sky.base.service.LogMessage;
import com.sky.job.domain.JobLog;
import com.sky.job.service.JobLogService;
import com.sky.job.utils.MessageNotifyUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LogMessageImpl implements LogMessage {
    private final StringBuilder sb = new StringBuilder();
    private final StringBuilder msgStringBuilder = new StringBuilder();

    private final StringBuilder logBuffer=new StringBuilder();

    private final JobLog jobLog;
    private final JobLogService jobLogService;
    private final Lock lock = new ReentrantLock();
    private final List<CompletableFuture<Void>> sbFutures = new ArrayList<>();
    private final List<CompletableFuture<Void>> msgFutures = new ArrayList<>();
    private final JobLogChangeService jobLogChangeService;
    public LogMessageImpl(JobLogService jobLogService, JobLog jobLog,JobLogChangeService  jobLogChangeService) {
        this.jobLog = jobLog;
        this.jobLog.setStartTime(LocalDateTime.now());
        this.jobLogService = jobLogService;
        this.jobLogChangeService = jobLogChangeService;
        jobLogService.insertJobLog(jobLog);
    }

    @Override
    public void print(String message, boolean isRefresh) {
        lock.lock();
        try {
            sb.append(message);
            logBuffer.append(message);
        } finally {
            lock.unlock();
        }
        if (isRefresh || message.contains("\n")) {
            refresh();
        }
    }
    @Override
    public void refresh() {
        try {
            lock.lock();
            jobLog.setJobMessage(sb.toString());

//            jobLogService.updateJobLog(jobLog);
            jobLogChangeService.messageChange(jobLog);
            if (logBuffer.length() > 200) {
                jobLogService.updateJobLog(jobLog);
                logBuffer.setLength(0);
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void carryTimePrintAsync(String message) {
        CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> this.carryTimePrint(message), virtualThreadExecutor);
        sbFutures.add(voidCompletableFuture);
//        log.info("数量为{}",futures.size());
    }

    @Override
    public void print(String message) {
        this.print(message, false);
    }

    @Override
    public void printAsync(String message) {
        CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> print(message, false), virtualThreadExecutor);
        sbFutures.add(voidCompletableFuture);
    }


    @Override
    public void pushMessage(String title) {
        if (!msgFutures.isEmpty()) {
            CompletableFuture.allOf(msgFutures.toArray(new CompletableFuture[0])).join();
            msgFutures.clear();
        }
        this.pushMessage(title, msgStringBuilder.toString());
    }

    @Override
    public void pushMessage(String title, String text) {
        CompletableFuture<List<String>> listCompletableFuture = MessageNotifyUtils.sendAllMessageNotify(title, text);
        listCompletableFuture.thenAccept(list -> list.forEach(this::println));
    }

    @Override
    public void end() {
//        log.info("执行end");
        // 等待当前所有异步任务
        if (!sbFutures.isEmpty()) {
//            log.info("数量为{}",futures.size());
            CompletableFuture.allOf(sbFutures.toArray(new CompletableFuture[0])).join();
            sbFutures.clear();
        }
        lock.lock();
        try {
            // 在锁内设置状态、停止时间，并等待异步任务
            jobLog.setStatus("0");
            jobLog.setStopTime(LocalDateTime.now());
            // 更新数据库
            jobLog.setJobMessage(sb.toString());
//            log.info("更新前{}",jobLog.toString());
            jobLogService.updateJobLog(jobLog);
//            log.info("更新后{}",jobLog.toString());

        } finally {
            lock.unlock();
        }
    }

    @Override
    public void exceptionEnd(String message) {
        // 等待当前所有异步任务
        if (!sbFutures.isEmpty()) {
            CompletableFuture.allOf(sbFutures.toArray(new CompletableFuture[0])).join();
            sbFutures.clear();
        }
        lock.lock();
        try {
            // 在锁内设置状态、停止时间，并等待异步任务
            jobLog.setStatus("1");
            jobLog.setStopTime(LocalDateTime.now());
            sb.append(message);
            // 更新数据库
            jobLog.setJobMessage(sb.toString());
            jobLogService.updateJobLog(jobLog);

        } finally {
            lock.unlock();
        }
    }

    @Override
    public void addMessage(String message) {
        lock.lock();
        try {
            msgStringBuilder.append(message);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void addMessageAsync(String message) {
        CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> addMessage(message), virtualThreadExecutor);
        msgFutures.add(voidCompletableFuture);
    }

    @Override
    public void addCarryTimeMessageAsync(String message) {
        CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> addCarryTimeMessage(message), virtualThreadExecutor);
        msgFutures.add(voidCompletableFuture);
    }

    @Override
    public String getMessage() {
        return msgStringBuilder.toString();
    }

    @Override
    public String encodePhone(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() != 11) {
            return "";
        }
        String prefix = phoneNumber.substring(0, 2);
        String suffix = phoneNumber.substring(phoneNumber.length() - 3);
        return prefix + "******" + suffix;
    }

}


