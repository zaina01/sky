package com.sky.job.plugin;


//import org.springframework.boot.loader.launch.LaunchedClassLoader;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PluginLibLoader
{
//    static final Map<PluginInfo, Map<String,LibDetails>> cache = new ConcurrentReferenceHashMap<>();
    static final Map<String, LibDetails> applicationCache = new ConcurrentHashMap<>();

//    /**
//     * 判断lib jar包是否存在
//     * @param libDetails
//     * @return
//     */
//    public static boolean isExistLib(LibDetails libDetails){
//        Set<PluginInfo> pluginInfos = cache.keySet();
//        for (PluginInfo pluginInfo : pluginInfos) {
//            Map<String, LibDetails> map = cache.get(pluginInfo);
//            if (map.containsKey(libDetails.getLibName())) {
//                throw new RuntimeException(String.format("插件依赖 %s 版本 %s 与已安装插件 %s 中存在同名依赖版本为 %s",libDetails.getLibName(),libDetails.getLibVersion(),pluginInfo.getName(),map.get(libDetails.getLibName()).getLibVersion()));
//            }
//        }
//        return false;
//    }
    public static LibDetails getLibNameAndVersion(String libName){
        if (!libName.endsWith(".jar"))throw new IllegalArgumentException("libName must end with .jar");
        int startIndex=libName.lastIndexOf("-")+1;
        int endIndex=libName.lastIndexOf(".");
        String version = libName.substring(startIndex,endIndex);
        if (Character.isUpperCase(version.charAt(0))){
            startIndex=libName.lastIndexOf("-",libName.lastIndexOf("-")-1)+1;
            version=  libName.substring(startIndex,endIndex);
        }
        String name=libName.substring(0,startIndex-1);
        return new LibDetails(name,version);
    }

//    public static void putLib(PluginInfo pluginInfo,LibDetails libDetails){
//        Map<String, LibDetails> pluginInfoCache = cache.computeIfAbsent(pluginInfo, k -> new ConcurrentReferenceHashMap<>());
//        pluginInfoCache.put(libDetails.getLibName(),libDetails);
//    }
//
//    public static void removeLib(PluginInfo pluginInfo){
//        cache.remove(pluginInfo);
//    }

    public static ResultLoader isExistApplicationLib(LibDetails libDetails){
        if (applicationCache.containsKey(libDetails.getLibName()) && !applicationCache.get(libDetails.getLibName()).getLibVersion().equals(libDetails.getLibVersion())){
            String message = String.format("插件依赖 %s 与主应用依赖版本不一致存在冲突该依赖未能加载,插件可能会运行失败!",libDetails.getLibName());
            return new ResultLoader(true,message);
        }
        return new ResultLoader(false,null);
    }
//    public static void putApplicationLib(ClassLoader classLoader){
//        System.out.println("classLoader"+classLoader);
//        if (classLoader instanceof LaunchedClassLoader launchedClassLoader) {
//            URL[] urls = launchedClassLoader.getURLs();
//            for (URL url : urls) {
//                String path = url.getPath();
//                if (path.contains("BOOT-INF/lib")) {
//                    int startIndex=path.lastIndexOf("lib/")+"lib/".length();
//                    int endIndex=path.lastIndexOf("jar")+"jar".length();
//                    String libName = path.substring(startIndex,endIndex);
//                    LibDetails libNameAndVersion = getLibNameAndVersion(libName);
//                    applicationCache.put(libNameAndVersion.getLibName(),libNameAndVersion);
//                }
//            }
//        }
//    }
}
