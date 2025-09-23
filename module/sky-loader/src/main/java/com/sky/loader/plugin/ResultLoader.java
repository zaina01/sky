package com.sky.loader.plugin;

public class ResultLoader {
    private boolean exist;
    private String message;

    public ResultLoader(boolean exist, String message) {
        this.exist = exist;
        this.message = message;
    }


    public boolean isExist() {
        return exist;
    }

    public void setExist(boolean exist) {
        this.exist = exist;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ResultLoader{" +
                "exist=" + exist +
                ", message='" + message + '\'' +
                '}';
    }
}
