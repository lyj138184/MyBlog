
package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.security.JwtTokenProvider;
import cn.poetize.blog.service.AuthService;
import cn.poetize.blog.service.dto.LoginRequest;
import cn.poetize.blog.service.dto.LoginResponse;
import cn.poetize.blog.service.dto.RegisterRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口，支持登录与注册。
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthService authService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider jwtTokenProvider,
                          AuthService authService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authService = authService;
    }

    /** 账号密码登录 */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户 '{}' 发起登录请求", request.username());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
            String userId = authentication.getName();
            String token = jwtTokenProvider.generateToken(userId);
            log.info("用户 '{}' 登录成功", request.username());
            return ApiResponse.success(new LoginResponse(token, jwtTokenProvider.getExpirationMillis()));
        } catch (AuthenticationException ex) {
            log.warn("用户 '{}' 登录失败：{}", request.username(), ex.getMessage());
            throw new IllegalArgumentException("Invalid username or password");
        }
    }

    /** 用户注册并自动登录 */
    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("开始注册新用户 '{}'", request.username());
        LoginResponse response = authService.register(request);
        log.info("用户 '{}' 注册成功", request.username());
        return ApiResponse.success(response);
    }
}
