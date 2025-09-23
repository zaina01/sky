package com.open.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
       SpringApplication.run(DemoApplication.class, args);
//        URI uri = DemoApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI();
//
//        System.out.println("uri=====>"+uri);
//        TaskServiceImpl bean = run.getBean(TaskServiceImpl.class);
//        System.out.println("bean===>"+bean);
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
