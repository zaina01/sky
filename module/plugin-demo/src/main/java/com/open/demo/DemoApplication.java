package com.open.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) throws URISyntaxException, IOException {
        ConfigurableApplicationContext run = SpringApplication.run(DemoApplication.class, args);
//        URI uri = DemoApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI();
//
//        System.out.println("uri=====>"+uri);
//        TaskServiceImpl bean = run.getBean(TaskServiceImpl.class);
//        System.out.println("bean===>"+bean);
////        List<Cat> accounts = bean.getAccounts();
////        System.out.println("accounts=====>"+accounts);
//
//        ClassPathResource classPathResource = new ClassPathResource("BOOT-INF/classpath.idx");
//        if (classPathResource.exists()) {
//            try (BufferedReader reader = new BufferedReader(new InputStreamReader(classPathResource.getInputStream()))) {
//                String line;
//                while ((line = reader.readLine()) != null) {
//                    String jarPath = line.trim().substring(2).replace("\"", "");
//                    System.out.println(jarPath);
//                }
//            }
//        }else {
//            System.out.println("false");
//        }


    }

}
