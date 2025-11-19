package com.open.demo;


import com.sky.base.annotation.ColumnInfo;

public class Cat {
    @ColumnInfo(value = "id",primaryKey = true)
    private Integer id;
    @ColumnInfo("姓名")
    private String name;
    @ColumnInfo("年龄")
    private int age;
    @ColumnInfo("颜色")
    private String color;

    public Cat() {}

    public Cat(Integer id,String name, int age, String color) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Cat{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", color='" + color + '\'' +
                '}';
    }
}
