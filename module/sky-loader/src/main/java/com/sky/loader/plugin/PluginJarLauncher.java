package com.sky.loader.plugin;


import org.springframework.boot.loader.launch.Archive;
import org.springframework.boot.loader.launch.JarLauncher;
import org.springframework.boot.loader.launch.LaunchedClassLoader;
import org.springframework.boot.loader.net.protocol.Handlers;

import java.io.File;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PluginJarLauncher extends JarLauncher {
    private final List<String> result=new ArrayList<>();
    private ClassLoader  classLoader;

    public List<String> getResult() {
        return result;
    }

    public ClassLoader getClassLoader() {
        return classLoader;
    }

    protected PluginJarLauncher(Archive archive) throws Exception {
        super(archive);
    }
    public static PluginJarLauncher load(File pluginJarFile) throws Exception {
        Archive archive = Archive.create(pluginJarFile);
        PluginJarLauncher pluginJarLauncher = new PluginJarLauncher(archive);
        pluginJarLauncher.classLoader = pluginJarLauncher.createLoader();
        return pluginJarLauncher;
    }
    protected ClassLoader createLoader() throws Exception {
        if (!isExploded()) {
            Handlers.register();
        }
        try {
            return createClassLoader(getClassPathUrls());
        } catch (UncheckedIOException ex) {
            throw ex.getCause();
        }
    }

    @Override
    protected ClassLoader createClassLoader(Collection<URL> urls) throws Exception {
        return createClassLoader(urls.toArray(new URL[0]));
    }

    private ClassLoader createClassLoader(URL[] urls) {
        ClassLoader parent = getClass().getClassLoader();
        return new LaunchedClassLoader(isExploded(), getArchive(), urls, parent);
    }



    @Override
    protected boolean isLibraryFileOrClassesDirectory(Archive.Entry entry) {
        String name = entry.name();
        if (entry.isDirectory()) {
            return name.equals("BOOT-INF/classes/");
        }
        if (name.startsWith("BOOT-INF/lib/")){
            name = name.substring("BOOT-INF/lib/".length());

            LibDetails libDetails = PluginLibLoader.getLibNameAndVersion(name);
            ResultLoader existApplicationLib = PluginLibLoader.isExistApplicationLib(libDetails);
//            boolean existLib = PluginLibLoader.isExistLib(libDetails);
            if (existApplicationLib.isExist()){
                this.result.add(existApplicationLib.getMessage());
            }
            return true;
//            if (!existLib) {
//                PluginLibLoader.putLib(pluginInfo,libDetails);
//                return true;
//            }
        }
        return false;
    }

    @Override
    public String getMainClass() throws Exception {
        return super.getMainClass();
    }
}

