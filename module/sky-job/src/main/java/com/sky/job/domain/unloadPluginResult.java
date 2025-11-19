package com.sky.job.domain;

public class unloadPluginResult {
    private String type;
    private boolean result;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean getResult() {
        return result;
    }

    public void setResult(boolean result) {
        this.result = result;
    }

    @Override
    public String toString() {
        return "PluginResult{" +
                "type='" + type + '\'' +
                ", result='" + result + '\'' +
                '}';
    }
}
