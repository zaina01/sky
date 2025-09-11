package com.open.demo;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ServiceImpl {
    public List<Cat> getList(){
        List<Cat> list = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Cat cat=new Cat(i,"小"+i,10+i,"#"+i);
            list.add(cat);
        }
        return list;
    }
    public boolean add(){
        return true;
    }
    public Cat get(Integer id){
        Cat cat=new Cat(111,"小白",2,"蓝色");
        return cat;
    }
}
