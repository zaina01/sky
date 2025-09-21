package com.sky.base.service;


import java.util.List;

public interface TaskService<T,K> {
    void run(LogMessage logMessage);

    List<T> getAccounts(LogMessage logMessage);

     T  getAccount(K id);
     boolean addAccount(T formData);

    boolean deleteAccount(K id);

    default  boolean updateAccount(T formData){
        return false;
    }
    default List<T> AccountsSummary(){
        return null;
    }
}
