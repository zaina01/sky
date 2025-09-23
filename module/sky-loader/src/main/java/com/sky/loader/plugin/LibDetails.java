package com.sky.loader.plugin;

public class LibDetails {
    private String libName;
    private String libVersion;
    public LibDetails(String libName, String libVersion) {
        this.libName = libName;
        this.libVersion = libVersion;
    }
    public String getLibName() {
        return libName;
    }

    public void setLibName(String libName) {
        this.libName = libName;
    }

    public String getLibVersion() {
        return libVersion;
    }

    public void setLibVersion(String libVersion) {
        this.libVersion = libVersion;
    }

    @Override
    public String toString() {
        return "LibDetails{" +
                "libName='" + libName + '\'' +
                ", libVersion='" + libVersion + '\'' +
                '}';
    }
}
