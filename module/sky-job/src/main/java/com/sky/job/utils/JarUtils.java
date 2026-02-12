package com.sky.job.utils;

import java.io.File;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.ProtectionDomain;

public class JarUtils {
    private JarUtils() {
        // 工具类，防止实例化
    }

    /**
     * 获取 JAR 包基本信息
     */
    public static JarInfo getJarInfo(Class<?> clazz) {
        try {
            String jarPath = getJarPath(clazz);
            if (jarPath == null) {
                return new JarInfo(false, null, null, null);
            }

            File jarFile = new File(jarPath);
            String directory = jarFile.getParent();
            String fileName = jarFile.getName();
            boolean isJar = jarPath.toLowerCase().endsWith(".jar");

            return new JarInfo(isJar, jarPath, directory, fileName);
        } catch (Exception e) {
            return new JarInfo(false, null, null, null);
        }
    }

    /**
     * 获取 JAR 包路径
     */
    private static String getJarPath(Class<?> clazz) {
        ProtectionDomain protectionDomain = clazz.getProtectionDomain();
        URL location = protectionDomain.getCodeSource().getLocation();

        if (location == null) {
            return null;
        }
        String path = URLDecoder.decode(
                location.getPath(),
                StandardCharsets.UTF_8
        );
        if (!path.contains(".jar/!")) return null;
        return path.substring(0,path.indexOf("/!"));
    }

    /**
     * JAR 包信息类
     */
    public static class JarInfo {
        private final boolean isJar;
        private final String fullPath;
        private final String directory;
        private final String fileName;

        public JarInfo(boolean isJar, String fullPath, String directory, String fileName) {
            this.isJar = isJar;
            this.fullPath = fullPath;
            this.directory = directory;
            this.fileName = fileName;
        }

        // Getters
        public boolean isJar() { return isJar; }
        public String getFullPath() { return fullPath; }
        public String getDirectory() { return directory; }
        public String getFileName() { return fileName; }

        @Override
        public String toString() {
            return String.format("JarInfo[isJar=%s, file=%s, dir=%s]",
                    isJar, fileName, directory);
        }
    }
}
