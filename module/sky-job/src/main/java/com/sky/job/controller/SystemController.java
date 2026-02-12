package com.sky.job.controller;

import com.sky.job.domain.R;
import com.sky.job.service.impl.SelfRestartService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/system")
public class SystemController {
    private final SelfRestartService selfRestartService;

    public SystemController(SelfRestartService selfRestartService) {
        this.selfRestartService = selfRestartService;
    }

    @PostMapping("/restart")
    public R<?> restart(){
        return selfRestartService.restart();
    }
}
