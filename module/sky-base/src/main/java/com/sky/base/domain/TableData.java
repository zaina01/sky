package com.sky.base.domain;

import java.util.List;

public class TableData<T> {
    private List<Column> columns;
    private T data;

    public List<Column> getColumns() {
        return columns;
    }

    public void setColumns(List<Column> columns) {
        this.columns = columns;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "TableData{" +
                "columns=" + columns +
                ", data=" + data +
                '}';
    }
}

