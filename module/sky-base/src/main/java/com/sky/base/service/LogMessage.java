package com.sky.base.service;

public interface LogMessage {

    public void info(String message) ;
    public void error(String message) ;
    public void warn(String message) ;
    public void success(String message) ;
    public String getMessage() ;
}
