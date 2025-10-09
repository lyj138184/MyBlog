package cn.poetize.blog.service;

import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.repository.UserRepository;
import cn.poetize.blog.security.JwtTokenProvider;
import cn.poetize.blog.service.dto.LoginResponse;
import cn.poetize.blog.service.dto.RegisterRequest;
import cn.poetize.blog.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setup() {
        when(passwordEncoder.encode("secret"))
                .thenReturn("encoded-secret");
        when(jwtTokenProvider.generateToken("8"))
                .thenReturn("token-value");
        when(jwtTokenProvider.getExpirationMillis()).thenReturn(3_600_000L);
    }

    @Test
    void registerCreatesUserAndReturnsToken() {
        RegisterRequest request = new RegisterRequest("sara", "secret", "sara@example.com", "Sara");

        when(userRepository.existsByUsername("sara")).thenReturn(false);
        when(userRepository.existsByEmail("sara@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            ReflectionTestUtils.setField(user, "id", 8L);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(user.getCreateTime());
            return user;
        });

        LoginResponse response = authService.register(request);

        assertThat(response.token()).isEqualTo("token-value");
        assertThat(response.expiresIn()).isEqualTo(3_600_000L);
    }
}
