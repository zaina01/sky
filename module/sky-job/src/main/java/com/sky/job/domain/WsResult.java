package com.sky.job.domain;

public class WsResult<T>{
    private Integer code;
    private String msg;
    private T data;
    private String type;
    private WsResult(Integer code, String msg, T data, String type) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.type = type;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public T getData() {
        return data;
    }

    public String getType() {
        return type;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setData(T data) {
        this.data = data;
    }

    public void setType(String type) {
        this.type = type;
    }

    public static <T> WsResult<T> ok(String msg,T data,String type) {
        return new WsResult<>(200,msg,data,type);
    }
    public static <T> WsResult<T> ok(T data,String type){
        return WsResult.ok("ok",data,type);
    }

    public static <T> WsResult<T> error(String msg,String type) {
        return new WsResult<>(500,msg,null,type);
    }
    public static <T> WsResult<T> error(String type){
        return WsResult.error("error",type);
    }
    @Override
    public String toString() {
        return "WsResult{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                ", type='" + type + '\'' +
                '}';
    }
}
