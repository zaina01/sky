package com.sky.loader.plugin;

public class ResultLoader {
    private final boolean exist;
    private final String message;

    public ResultLoader(boolean exist, String message) {
        this.exist = exist;
        this.message = message;
    }


    public boolean isExist() {
        return exist;
    }



    public String getMessage() {
        return message;
    }


    @Override
    public String toString() {
        return "ResultLoader{" +
                "exist=" + exist +
                ", message='" + message + '\'' +
                '}';
    }
}
