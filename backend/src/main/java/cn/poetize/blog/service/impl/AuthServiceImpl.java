package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.repository.UserRepository;
import cn.poetize.blog.security.JwtTokenProvider;
import cn.poetize.blog.service.AuthService;
import cn.poetize.blog.service.dto.LoginResponse;
import cn.poetize.blog.service.dto.RegisterRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证业务实现，提供注册并自动登录的能力。
 */
@Slf4j
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            log.warn("注册失败：用户名 '{}' 已存在", request.username());
            throw new IllegalArgumentException("用户名已存在");
        }
        if (request.email() != null && !request.email().isBlank() && userRepository.existsByEmail(request.email())) {
            log.warn("注册失败：邮箱 '{}' 已存在", request.email());
            throw new IllegalArgumentException("邮箱已被使用");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEmail(request.email());
        user.setRole("USER");
        user.setNickname(request.nickname());
        LocalDateTime now = LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        User saved = userRepository.save(user);
        log.info("新用户 '{}' 注册成功，ID={}", saved.getUsername(), saved.getId());
        String token = jwtTokenProvider.generateToken(String.valueOf(saved.getId()));
        return new LoginResponse(token, jwtTokenProvider.getExpirationMillis());
    }
}
