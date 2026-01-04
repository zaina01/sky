package com.sky.job.domain;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class JarFileUploadRequest {
    @NotNull(message = "文件不能为空")
    private MultipartFile file;
    @NotNull(message = "加载器不能为空")
    private Long pluginLoaderId;
    // 自定义验证方法
    @AssertTrue(message = "文件不能为空")
    public boolean isFileNotEmpty() {
        return file != null && !file.isEmpty();
    }
    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public Long getPluginLoaderId() {
        return pluginLoaderId;
    }

    public void setPluginLoaderId(Long pluginLoaderId) {
        this.pluginLoaderId = pluginLoaderId;
    }
}
