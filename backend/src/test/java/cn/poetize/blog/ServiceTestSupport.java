package cn.poetize.blog;

import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 基础测试支持类：提供 Spring 上下文以及常用测试数据构造方法。
 */
@SpringBootTest
@Transactional
public abstract class ServiceTestSupport {

    private static final AtomicInteger USER_SEQUENCE = new AtomicInteger(0);

    @Autowired
    protected UserRepository userRepository;

    /**
     * 创建一个用于测试的用户实体，并持久化到数据库。
     */
    protected User createTestUser() {
        int index = USER_SEQUENCE.incrementAndGet();
        User user = new User();
        user.setUsername("tester" + index);
        user.setPassword("password");
        user.setEmail("tester" + index + "@example.com");
        user.setAvatar("https://cdn.example.com/avatar-" + index + ".png");
        user.setRole("USER");
        user.setNickname("测试用户" + index);
        user.setSignature("签名 " + index);
        user.setProfile("自动化测试账号 " + index);
        LocalDateTime now = LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        return userRepository.saveAndFlush(user);
    }
}
