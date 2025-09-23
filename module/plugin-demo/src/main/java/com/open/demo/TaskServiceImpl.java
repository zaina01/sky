package com.open.demo;


import com.sky.base.service.LogMessage;
import com.sky.base.service.TaskService;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class TaskServiceImpl implements TaskService<Cat,Integer> {
    private ServiceImpl service;
    public TaskServiceImpl(ServiceImpl service){
        this.service=service;
    }
    @Override
    public void run(LogMessage logMessage) {
        System.out.println(logMessage.toString());
        logMessage.print("aaaaa");
        System.out.println("toString===>");
        logMessage.print("11111");
    }

    @Override
    public List<Cat> getAccounts(LogMessage logMessage) {
        System.out.println(logMessage.toString());
        return service.getList();
    }

    @Override
    public Cat getAccount(Integer integer) {
        return service.get(integer);
    }

    @Override
    public boolean addAccount(Cat cat) {
        return service.add();
    }

    @Override
    public boolean deleteAccount(Integer integer) {
        return service.add();
    }
}