package com.sky.job.exception;

public class ServiceException extends RuntimeException {
    private String message;
    private Integer code;
    @Override
    public String getMessage() {
        return message;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ServiceException(String message) {
        this.message = message;
    }
    public ServiceException(Integer code, String message) {
        this.message = message;
        this.code = code;
    }


}
