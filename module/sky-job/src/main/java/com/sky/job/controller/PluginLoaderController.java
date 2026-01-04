package com.sky.job.controller;

import com.sky.job.domain.PluginLoader;
import com.sky.job.domain.R;
import com.sky.job.service.PluginLoaderService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/plugin/loader")
@Validated
public class PluginLoaderController {
    private final PluginLoaderService pluginLoaderService;

    public  PluginLoaderController( PluginLoaderService pluginLoaderService) {
        this.pluginLoaderService = pluginLoaderService;
    }

    @GetMapping("/tree")
    public R<?> getTree(){
        PluginLoader tree = pluginLoaderService.getTree();
        if (tree != null) {
            return R.ok(List.of(tree));
        }
        return R.error();
    }

    @GetMapping("/{id}")
    public R<?> getPluginLoaderById(@PathVariable Long id){
        PluginLoader pluginLoader = pluginLoaderService.selectPluginLoaderById(id);
        return R.ok(pluginLoader);
    }

    @DeleteMapping("/{id}")
    public R<?> deletePluginLoader(@PathVariable Long id) {
        return pluginLoaderService.deletePluginLoader(id);
    }
    @PutMapping
    public R<?> editPluginLoader(@RequestBody PluginLoader pluginLoader) {
        int i = pluginLoaderService.updatePluginLoader(pluginLoader);
        if (i > 0) {
            return R.ok();
        }
        return R.error();
    }
    @PostMapping
    public R<?> addPluginLoader(@RequestBody PluginLoader pluginLoader){
        int i = pluginLoaderService.insertPluginLoader(pluginLoader);
        if (i > 0) {
            return R.ok();
        }
        return R.error();
    }

}
