package com.sky.job.plugin;

import java.net.URL;
import java.net.URLClassLoader;

public class PluginClassloader extends URLClassLoader {
    public PluginClassloader(URL url, ClassLoader parent) {
        super(new URL[]{url}, parent);
    }
}
