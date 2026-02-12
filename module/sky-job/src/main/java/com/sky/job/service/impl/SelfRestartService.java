package com.sky.job.service.impl;

import com.sky.job.JobApplication;
import com.sky.job.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class SelfRestartService {
    private static final Logger log = LoggerFactory.getLogger(SelfRestartService.class);
    private final Boolean isDockerCompose = detectOnce();
    public R<?> restart(){
        if (isDockerCompose){
            CompletableFuture.runAsync(()->{
                try {
                    Thread.sleep(1000);
                    // 使用非0退出码，触发重启
                    System.exit(1);  // 或任何非0值
                } catch (InterruptedException e) {
                    log.error(e.getMessage(),e);
                    Thread.currentThread().interrupt();
                }
            });
            return R.ok();
        }else {
            return R.error("只支持docker-compose环境,并且配置了restart策略");
        }
    }
    private static boolean detectOnce() {
        //检查显式设置的环境变量
        if ("docker-compose".equals(System.getenv("APP_RUNTIME"))) {
            return true;
        }
        //检查Docker Compose环境变量
        return "docker-compose".equals(System.getenv("RUNTIME_ENV"));
    }
    /**
     * 获取当前运行的JAR文件路径
     */
    public String getCurrentJarPath() {
        String path = JobApplication.class.getProtectionDomain().getCodeSource().getLocation().getPath();
        if (!path.contains(".jar/!")) return null;
        return path.substring(0,path.indexOf("/!"));
    }
}
