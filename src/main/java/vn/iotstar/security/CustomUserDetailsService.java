package vn.iotstar.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.iotstar.entity.User;
import vn.iotstar.repository.UserRepository;

/**
 * Trien khai {@link UserDetailsService} cho luong dang nhap bang Email cua Vi du 1.
 *
 * <p>Spring Security tu dong goi {@link #loadUserByUsername(String)} khi nguoi dung submit
 * form {@code POST /login}. Gia tri {@code username} o day chinh la {@code email} nho cau hinh
 * {@code usernameParameter("email")} trong {@link vn.iotstar.config.SecurityConfig}.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailWithRole(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản với email: " + email));

        // .roles(...) se tu dong them tien to ROLE_ (vi du: "ADMIN" -> "ROLE_ADMIN")
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().getName())
                .disabled(!user.isEnabled())
                .build();
    }
}
