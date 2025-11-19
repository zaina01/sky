package com.sky.base.domain;



import com.sky.base.service.TaskService;

import java.util.List;

public class TaskInfo<T>{
    private List<Column> userColumns ;
    private List<Column> summaryColumns ;
    private TaskService<T> taskService;
    public TaskInfo(List<Column> userColumns,TaskService<T> taskService){
        this.userColumns = userColumns;
        this.taskService = taskService;
    }
    public  TaskInfo(List<Column> userColumns, List<Column> summaryColumns,TaskService<T> taskService){
        this.userColumns = userColumns;
        this.summaryColumns = summaryColumns;
        this.taskService = taskService;
    }

    public List<Column> getUserColumns() {
        return userColumns;
    }

    public void setUserColumns(List<Column> userColumns) {
        this.userColumns = userColumns;
    }

    public List<Column> getSummaryColumns() {
        return summaryColumns;
    }

    public void setSummaryColumns(List<Column> summaryColumns) {
        this.summaryColumns = summaryColumns;
    }

    public TaskService<T> getTaskService() {
        return taskService;
    }

    public void setTaskService(TaskService<T> taskService) {
        this.taskService = taskService;
    }

    @Override
    public String toString() {
        return "TaskInfo{" +
                "userColumns=" + userColumns +
                ", summaryColumns=" + summaryColumns +
                ", taskService=" + taskService +
                '}';
    }
}
