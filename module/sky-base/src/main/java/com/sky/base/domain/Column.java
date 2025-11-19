package com.sky.base.domain;

public class Column {
    private String key;
    private String dataKey;
    private String title;
    private String width="100";
    private String align="center";
    private boolean primaryKey=false;
        private boolean required=false;

    public Column(String dataKey, String title) {
        this.dataKey=dataKey;
        this.title=title;
    }
    public Column(String dataKey, String title, String width, String align) {
        this.dataKey=dataKey;
        this.key=dataKey;
        this.title=title;
        this.width=width;
        this.align=align;
    }
    public String getKey() {
        return key;
    }

    private void setKey(String key) {
        this.key = key;
    }

    public String getDataKey() {
        return dataKey;
    }

    public void setDataKey(String dataKey) {
        this.dataKey = dataKey;
        this.key=dataKey;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getWidth() {
        return width;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public String getAlign() {
        return align;
    }

    public void setAlign(String align) {
        this.align = align;
    }

    public boolean isPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(boolean primaryKey) {
        this.primaryKey = primaryKey;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    @Override
    public String toString() {
        return "Column{" +
                "key='" + key + '\'' +
                ", dataKey='" + dataKey + '\'' +
                ", title='" + title + '\'' +
                ", width='" + width + '\'' +
                ", align='" + align + '\'' +
                ", primaryKey=" + primaryKey +
                ", required=" + required +
                '}';
    }
}
