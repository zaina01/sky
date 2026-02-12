package com.sky.job.domain;

public class R<T> {
    private Integer code;
    private String msg;
    private T data;
    private R(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public static R<?> ok() {
        return R.ok("操作成功");
    }
    public static <T> R<T> ok(String msg) {
        return R.ok(msg,null);
    }
    public static <T> R<T> ok(T data) {
        return R.ok( "操作成功", data);
    }
    public static <T> R<T> ok(String msg,T data) {
        return new R<>(200, msg, data);
    }
    public static R<?> error() {
        return R.error("操作失败");
    }
    public static <T> R<T> error(String msg) {
        return R.error( msg, null);
    }
    public static R<?> error(int code, String msg) {
        return new R<>(code, msg, null);
    }
    public static <T> R<T> error(String msg,T data) {
        return new R<>(500, msg, data);
    }

    @Override
    public String toString() {
        return "R{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}
