package com.sky.job;


import com.sky.job.utils.SpringContextHolder;
import com.sky.loader.manager.PluginManager;
import com.sky.loader.plugin.PluginContainer;
import com.sky.loader.plugin.PluginLibLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication(scanBasePackages = "com.sky")
public class JobApplication {
    public static void main(String[] args) {
        SpringApplication.run(JobApplication.class,args);
    }
}
