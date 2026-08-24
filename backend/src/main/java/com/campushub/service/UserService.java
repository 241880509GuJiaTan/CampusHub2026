package com.campushub.service;

import com.campushub.entity.User;
import com.campushub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 注册
    public User register(String account, String password, String nickname, String college, String phone) {
        if (userRepository.existsByAccount(account)) {
            throw new RuntimeException("账号已存在");
        }
        if (password == null || password.length() < 6) {
            throw new RuntimeException("密码长度至少6个字符");
        }
        User user = new User();
        user.setAccount(account);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setCollege(college);
        user.setPhone(phone);
        user.setCreditScore(100);
        user.setStatus("active");
        return userRepository.save(user);
    }

    // 登录
    public User login(String account, String rawPassword) {
        User user = userRepository.findByAccount(account)
                .orElseThrow(() -> new RuntimeException("账号不存在"));
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if ("disabled".equals(user.getStatus())) {
            throw new RuntimeException("账号已被禁用");
        }
        return user;
    }

    // 更新个人资料
    public User updateProfile(Long userId, String nickname, String avatar, String college, String phone) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        if (nickname != null) user.setNickname(nickname);
        if (avatar != null) user.setAvatar(avatar);
        if (college != null) user.setCollege(college);
        if (phone != null) user.setPhone(phone);
        return userRepository.save(user);
    }

    // 根据ID获取用户
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}