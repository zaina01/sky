package com.sky.job.controller;


import com.sky.job.domain.*;
import com.sky.job.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public R<LoginResponseDTO> login(@RequestBody @Valid LoginDTO loginDTO) {
        LoginResponseDTO responseDTO = userService.login(loginDTO);
        return R.ok(responseDTO);
    }

    @PostMapping("/register")
    public R<UserDTO> register(@RequestBody @Valid RegisterDTO registerDTO) {
        UserDTO user = userService.register(registerDTO);
        return R.ok(user);
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public R<UserDTO> changePassword(@RequestBody Map<String, String> passwordData) {
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");

        if (oldPassword == null || newPassword == null) {
            return R.error("参数不完整");
        }

        userService.changePassword(oldPassword, newPassword);
        return R.ok("密码修改成功");
    }
}
