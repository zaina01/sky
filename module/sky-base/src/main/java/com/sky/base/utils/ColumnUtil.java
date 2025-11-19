package com.sky.base.utils;



import com.sky.base.annotation.ColumnInfo;
import com.sky.base.domain.Column;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class ColumnUtil {
    public static List<Column> generateColumnList(Class<?> clazz){
        List<Column> columns=new ArrayList<>();
        Field[] declaredFields = clazz.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            if (!declaredField.isAnnotationPresent(ColumnInfo.class)) continue;
            ColumnInfo columnInfo = declaredField.getAnnotation(ColumnInfo.class);
            String name = declaredField.getName();
            String title = columnInfo.value();
            String width = columnInfo.width();
            String align = columnInfo.align();
            boolean primaryKey = columnInfo.primaryKey();
            Column column=new Column(name,title,width,align);
            column.setPrimaryKey(primaryKey);
            column.setRequired(columnInfo.required());
            columns.add(column);
        }
        return columns;
    }
}
