package com.sky.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.job.domain.*;
import com.sky.job.exception.ServiceException;
import com.sky.job.mapper.UserMapper;
import com.sky.job.service.UserService;
import com.sky.job.utils.JwtTokenUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper,User> implements UserService {
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final PasswordEncoder passwordEncoder;
    public UserServiceImpl(UserMapper userMapper, AuthenticationManager authenticationManager, JwtTokenUtil jwtTokenUtil, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    public List<User> selectUserList(User user) {
        return userMapper.selectUserList(user);
    }

    @Override
    public User selectUserById(Long id) {
        return userMapper.selectUserById(id);
    }

    @Override
    synchronized
    @Transactional
    public UserDTO register(RegisterDTO registerDTO) {

        if (userMapper.selectCountByUsername(registerDTO.getUsername())>0) {
            throw new RuntimeException("用户名已存在");
        }
        // 检查邮箱是否存在
        if (userMapper.selectCountByEmail(registerDTO.getEmail())>0) {
            throw new RuntimeException("邮箱已被注册");
        }

        int i = userMapper.selectUserCount();
        if (i>0){
            throw new ServiceException("目前账号只能注册一个");
        }
        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        userMapper.insertUser(user);
        return UserDTO.fromEntity(user);
    }

    @Override
    public UserDTO  updateUser(UserDTO userDTO) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userMapper.selectUserByName(username);
        if (user == null) throw new ServiceException("用户不存在");

        if (userDTO.getEmail() != null) {
            // 检查邮箱是否已被使用
            User userByEmail = userMapper.selectUserByEmail(userDTO.getEmail());
            if (userByEmail!= null&& !userByEmail.getUserId().equals(user.getUserId())) {
                throw new ServiceException("邮箱已被使用");
            }
            user.setEmail(userDTO.getEmail());
        }

        if (userDTO.getPhone() != null) {
            // 检查手机号是否已被使用
            User existingUser = userMapper.selectUserByPhone(userDTO.getPhone());
            if (existingUser!=null && !existingUser.getUserId().equals(user.getUserId())) {
                throw new ServiceException("手机号已被使用");
            }
            user.setPhone(userDTO.getPhone());
        }

        userMapper.updateUser(user);
        return UserDTO.fromEntity(user);
    }
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userMapper.selectUserByName(username);
        if (user == null) throw new ServiceException("用户不存在");

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new ServiceException("原密码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateUser(user);
    }
    @Transactional
    public UserDTO updateAvatar(String avatarUrl) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userMapper.selectUserByName(username);
        if (user == null) throw new ServiceException("用户不存在");
        user.setAvatar(avatarUrl);
        userMapper.updateUser(user);
        return UserDTO.fromEntity(user);
    }

    @Override
    public int deleteUserById(Long id) {
        return userMapper.deleteUserById(id);
    }

    @Override
    public User selectUserByName(String username) {
        return userMapper.selectUserByName(username);
    }

    @Override
    public LoginResponseDTO login(LoginDTO loginDTO) {
        //执行认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );
        //保存认证上下文
        SecurityContextHolder.getContext().setAuthentication(authentication);
        //从认证结果中获取 UserDetails
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        User user = userMapper.selectUserByName(userDetails.getUsername());
        if (user == null) throw new ServiceException("用户不存在");
        String token = jwtTokenUtil.generateToken(userDetails);

        UserDTO userDTO = UserDTO.fromEntity(user);

        return new LoginResponseDTO(token,userDTO, jwtTokenUtil.getExpiration());
    }

    @Override
    public UserDTO getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userMapper.selectUserByName(username);
        if (user == null) throw new ServiceException("用户不存在");

        return UserDTO.fromEntity(user);
    }
}
