package cn.poetize.blog.security;

import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .or(() -> tryFindById(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        String role = user.getRole() == null ? "USER" : user.getRole();
        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);
        return org.springframework.security.core.userdetails.User
                .withUsername(String.valueOf(user.getId()))
                .password(user.getPassword())
                .authorities(List.of(authority))
                .accountLocked(false)
                .disabled(false)
                .build();
    }

    private java.util.Optional<User> tryFindById(String identifier) {
        try {
            Long id = Long.parseLong(identifier);
            return userRepository.findById(id);
        } catch (NumberFormatException ex) {
            return java.util.Optional.empty();
        }
    }
}
