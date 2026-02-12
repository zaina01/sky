package com.sky.job.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.job.domain.JarFileUploadRequest;
import com.sky.job.domain.JobLog;
import com.sky.job.domain.PluginDepend;
import com.sky.job.domain.R;
import com.sky.job.service.PluginDependService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plugin/depend")
public class PluginDependController {

    private final PluginDependService pluginDependService;

    public PluginDependController(PluginDependService pluginDependService) {
        this.pluginDependService = pluginDependService;
    }

    @GetMapping("/list")
    public R<?> pluginDependList(PluginDepend pluginDepend, Integer pageNum,Integer pageSize) {
        try (Page<JobLog> _ = PageHelper.startPage(pageNum, pageSize)) {
            List<PluginDepend> pluginDepends = pluginDependService.selectPluginDependAll(pluginDepend);
            return R.ok(new PageInfo<>(pluginDepends));
        }
    }



    @DeleteMapping("/{dependId}")
    public R<?> removePluginDepend(@PathVariable Long dependId) {
        int i = pluginDependService.deletePluginDependById(dependId);
        if (i > 0) {
            return R.ok();
        }
        return R.error();
    }

    @PostMapping
    public R<?> addPluginDepend(@RequestBody PluginDepend pluginDepend) {
        return pluginDependService.addPluginDepend(pluginDepend);
    }

    @PostMapping("/lib")
    public R<?> addPluginLib(@Valid JarFileUploadRequest jarFileUploadRequest) {
        return pluginDependService.addPluginLib(jarFileUploadRequest);
    }
}
