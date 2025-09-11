package com.open.demo;


import com.sky.base.service.LogMessage;
import com.sky.base.service.TaskService;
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

    }

    @Override
    public List<Cat> getAccounts() {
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