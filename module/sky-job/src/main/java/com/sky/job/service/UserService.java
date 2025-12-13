package com.sky.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.job.domain.User;
import org.springframework.security.core.userdetails.UserDetails;


import java.util.List;

public interface UserService extends IService<User> {
    List<User> selectUserList(User user);

    User selectUserById(Long id);
    
    int insertUser(User user);


    int updateUser(User user);
    
    int deleteUserById(Long id);

    User selectUserByName(String username);
}
