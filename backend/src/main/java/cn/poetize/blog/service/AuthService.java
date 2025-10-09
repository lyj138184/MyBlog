package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.LoginResponse;
import cn.poetize.blog.service.dto.RegisterRequest;

/**
 * 认证业务接口，补充注册等操作。
 */
public interface AuthService {

    /** 注册新用户并直接返回登录态 */
    LoginResponse register(RegisterRequest request);
}
