package com.sky.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.job.domain.*;

import java.util.List;

public interface UserService extends IService<User> {
    List<User> selectUserList(User user);

    User selectUserById(Long id);

    UserDTO register(RegisterDTO registerDTO);


    UserDTO updateUser(UserDTO userDTO);
    UserDTO updateAvatar(String avatarUrl);
    void changePassword(String oldPassword, String newPassword);
    int deleteUserById(Long id);

    User selectUserByName(String username);

    LoginResponseDTO login(LoginDTO loginDTO);

    UserDTO getCurrentUser();
}
