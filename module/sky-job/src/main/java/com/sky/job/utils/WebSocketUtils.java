package com.sky.job.utils;

public class WebSocketUtils {
    // 获取主题的最后一部分
    public static String getTopicName(String destination) {
        if (destination == null || destination.isEmpty()) {
            return "";
        }

        int lastSlashIndex = destination.lastIndexOf("/");
        if (lastSlashIndex >= 0 && lastSlashIndex < destination.length() - 1) {
            return destination.substring(lastSlashIndex + 1);
        }
        return destination;
    }

    // 获取主题路径（去掉最后一部分）
    public static String getTopicPath(String destination) {
        if (destination == null || destination.isEmpty()) {
            return "";
        }

        int lastSlashIndex = destination.lastIndexOf("/");
        if (lastSlashIndex > 0) {
            return destination.substring(0, lastSlashIndex);
        }
        return "/";
    }
}
