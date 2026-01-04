package com.sky.job.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.job.domain.JobLog;
import com.sky.job.domain.PluginDependDetail;
import com.sky.job.domain.R;
import com.sky.job.service.PluginDependDetailService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plugin/depend/detail")
public class PluginDependDetailController {

    private final PluginDependDetailService pluginDependDetailService;

    public PluginDependDetailController(PluginDependDetailService pluginDependDetailService) {
        this.pluginDependDetailService = pluginDependDetailService;
    }

    @GetMapping("/list")
    public R<?> pluginDependList(PluginDependDetail pluginDependDetail, Integer pageNum, Integer pageSize) {
        try (Page<JobLog> _ = PageHelper.startPage(pageNum, pageSize)) {
            List<PluginDependDetail> pluginDepends = pluginDependDetailService.selectPluginDependDetails(pluginDependDetail);
            return R.ok(new PageInfo<>(pluginDepends));
        }
    }


    @DeleteMapping("/{id}")
    public R<?> removePluginDepend(@PathVariable Long id) {
        int i = pluginDependDetailService.deletePluginDependDetailById(id);
        if (i > 0) {
            return R.ok();
        }
        return R.error();
    }
}
