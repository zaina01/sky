package com.sky.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.job.domain.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper  extends BaseMapper<User> {
    List<User> selectUserList(User job);
    User selectUserById(Long userId);
    int insertUser(User job);
    int updateUser(User job);
    int deleteUserById(Long userId);
    int selectUserCount();
    User selectUserByName(String username);

    int selectCountByUsername(String username);
    int selectCountByEmail(String email);
    User selectUserByEmail(String email);
    int selectCountByPhone(String phone);
    User selectUserByPhone(String phone);
}
