package com.sky.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.job.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

@Mapper
public interface UserMapper  extends BaseMapper<User> {
    List<User> selectUserList(User job);
    User selectUserById(Long id);
    int insertUser(User job);
    int updateUser(User job);
    int deleteUserById(Long id);
    int selectUserCount();
    User selectUserByName(String username);
}
