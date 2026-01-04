package com.sky.job.controller;

import com.sky.job.domain.R;
import com.sky.job.utils.CronUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/cron")
public class CronController {

    @GetMapping("/isValid")
    public R<?>  isValid( String cron){
        CronUtils.parse(cron);
        return R.ok();
    }
    @GetMapping("/nextExecutions/{count}")
    public R<?> getNextExecutions(@PathVariable Integer count,String cron){
        if (count>6) count=6;
        try {
            List<LocalDateTime> nextExecutions = CronUtils.getNextExecutions(cron, count);
            return R.ok(nextExecutions);
        }catch (Exception e){
            return R.error(e.getMessage());
        }
    }
}
