package com.sky.job.controller;


import com.sky.job.domain.R;
import com.sky.job.domain.User;
import com.sky.job.service.UserService;
import com.sky.job.utils.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserService  userService;
    @PostMapping("/login")
    public R<?> login(@RequestBody User user){
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
        );

        // 加载用户详情
        final UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());

        // 生成token
        final String token = jwtTokenUtil.generateToken(userDetails);

        return R.ok("登录成功","Bearer "+token);
    }

    @PostMapping("/register")
    public R<?> register(@RequestBody User user){
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        int i = userService.insertUser(user);
        if(i>0){
            return R.ok();
        }
        return R.error();
    }
}
