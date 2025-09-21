package com.sky.job.utils;


import com.sky.job.exception.ServiceException;
import org.springframework.scheduling.support.CronExpression;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CronUtils {

    /**
     * 验证 Cron 表达式是否有效
     */
    public static boolean isValid(String cron) {
        return CronExpression.isValidExpression(cron);
    }
    /**
     *  验证 Cron 表达式是否有效带异常信息
     */
    public static void parse(String cron) {
        try {
            CronExpression.parse(cron);
        }catch (Exception e){
            throw new ServiceException(e.getMessage());
        }

    }

    /**
     * 获取下次执行时间（返回 java.util.Date）
     */
    public static LocalDateTime getNextExecution(String cron) {
        return getNextExecution(cron, LocalDateTime.now());
    }

    /**
     * 从指定时间开始计算下次执行时间
     */
    public static LocalDateTime getNextExecution(String cron, LocalDateTime afterTime) {
        return CronExpression.parse(cron)
                .next(afterTime);
    }

    /**
     * 获取未来多次执行时间
     */
    public static List<LocalDateTime> getNextExecutions(String cron, int count) {
        List<LocalDateTime> executions = new ArrayList<>();
        LocalDateTime base = LocalDateTime.now();
        CronExpression expression = CronExpression.parse(cron);

        for (int i = 0; i < count; i++) {
            base = expression.next(base);
            if (base == null) break;
            executions.add(base);
            base = base.plusSeconds(1); // 避免重复
        }
        return executions;
    }
}

