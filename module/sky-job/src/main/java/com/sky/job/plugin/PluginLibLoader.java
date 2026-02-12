package com.sky.job.plugin;


import org.springframework.boot.loader.launch.LaunchedClassLoader;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class PluginLibLoader
{
    public static LibDetails getLibDetails(String libName){
        if (!libName.endsWith(".jar"))throw new IllegalArgumentException("libName must end with .jar");
        int startIndex=libName.lastIndexOf("-")+1;
        int endIndex=libName.lastIndexOf(".");
        String version = libName.substring(startIndex,endIndex);
        if (Character.isUpperCase(version.charAt(0))){
            startIndex=libName.lastIndexOf("-",libName.lastIndexOf("-")-1)+1;
            version=  libName.substring(startIndex,endIndex);
        }
        String name=libName.substring(0,startIndex-1);
        return new LibDetails(name,version);
    }

    public static List<LibDetails> getApplicationLib(ClassLoader classLoader){
        List<LibDetails> libDetailsList=new ArrayList<>();
        if (classLoader instanceof LaunchedClassLoader launchedClassLoader) {
            URL[] urls = launchedClassLoader.getURLs();
            for (URL url : urls) {
                String path = url.getPath();
                if (path.contains("BOOT-INF/lib")) {
                    int startIndex=path.lastIndexOf("lib/")+"lib/".length();
                    int endIndex=path.lastIndexOf("jar")+"jar".length();
                    String libName = path.substring(startIndex,endIndex);
                    LibDetails libDetails = getLibDetails(libName);
                    libDetailsList.add(libDetails);
                }
            }
        }
        return libDetailsList;
    }
}
