package com.sky.job;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JobApplication {
    public static void main(String[] args) throws Exception {
        SpringApplication.run(JobApplication.class,args);
//        File file= new File("D:\\Files\\java\\plugins\\demo-0.0.1-SNAPSHOT.jar");
//        TaskService taskService = PluginJarLauncher.load(file, args).getTaskService();
//        System.out.println(taskService.getAccounts());
    }
}
