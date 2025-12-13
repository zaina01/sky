package com.sky.base.utils;



import com.sky.base.annotation.ColumnInfo;
import com.sky.base.domain.Column;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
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
    public static MethodHandle getPrimaryKeyMethod(Class<?> clazz) throws IllegalAccessException, NoSuchFieldException {
        MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(clazz,MethodHandles.lookup());
        Field[] declaredFields = clazz.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            if (!declaredField.isAnnotationPresent(ColumnInfo.class)) continue;
            ColumnInfo columnInfo = declaredField.getAnnotation(ColumnInfo.class);
            if (columnInfo.primaryKey()){
                return lookup.findGetter(clazz,declaredField.getName(),declaredField.getType());
            }
        }
        throw new IllegalArgumentException(clazz+"未指定primaryKey");
    }
}
