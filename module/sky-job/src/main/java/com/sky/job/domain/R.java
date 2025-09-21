package com.sky.job.domain;

public class R {
    private Integer code;
    private String msg;
    private Object data;
    private R(Integer code, String msg, Object data) {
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

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public static R ok() {
        return R.ok("操作成功");
    }
    public static R ok(String msg) {
        return R.ok(msg,null);
    }
    public static R ok(Object data) {
        return R.ok( "操作成功", data);
    }
    public static R ok(String msg,Object data) {
        return new R(200, msg, data);
    }
    public static R error() {
        return R.error("操作失败");
    }
    public static R error(String msg) {
        return R.error( msg, null);
    }
    public static R error(int code, String msg) {
        return new R(code, msg, null);
    }
    public static R error(String msg,Object data) {
        return new R(500, msg, data);
    }
}
