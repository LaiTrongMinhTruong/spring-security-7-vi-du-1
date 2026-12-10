package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

/**
 * Khoi tao du lieu mau (roles va tai khoan demo) ngay khi ung dung khoi dong.
 *
 * <p>Cac tai khoan duoc tao theo nguyen tac idempotent (chi tao neu chua ton tai trong DB):
 * <ul>
 *     <li><b>ADMIN</b>: {@code trungnh@hcmute.edu.vn} / {@code 123456} (co the tuy bien qua bien moi truong)</li>
 *     <li><b>USER</b>: {@code user@iotstar.vn} / {@code 123456} (dung de kiem thu phan quyen truy cap)</li>
 *     <li><b>DISABLED USER</b>: {@code locked@iotstar.vn} / {@code 123456} (kiem thu tu choi tai khoan bi khoa)</li>
 * </ul>
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_EMAIL:trungnh@hcmute.edu.vn}") String adminEmail,
            @Value("${ADMIN_PASSWORD:123456}") String adminPassword) {
        return args -> {
            Role userRole = roleRepository.findByNameIgnoreCase("USER")
                    .orElseGet(() -> roleRepository.save(new Role("USER")));
            Role adminRole = roleRepository.findByNameIgnoreCase("ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role("ADMIN")));

            seedUserIfAbsent(userRepository, passwordEncoder,
                    adminEmail, "System Administrator", adminPassword, adminRole, true);

            seedUserIfAbsent(userRepository, passwordEncoder,
                    "user@iotstar.vn", "Nguyễn Văn An", "123456", userRole, true);

            seedUserIfAbsent(userRepository, passwordEncoder,
                    "locked@iotstar.vn", "Tài Khoản Tạm Khóa", "123456", userRole, false);
        };
    }

    private void seedUserIfAbsent(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            String email,
            String fullName,
            String rawPassword,
            Role role,
            boolean enabled) {
        String normalizedEmail = email.trim().toLowerCase();
        if (!userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            User user = User.builder()
                    .email(normalizedEmail)
                    .fullName(fullName)
                    .password(passwordEncoder.encode(rawPassword))
                    .role(role)
                    .enabled(enabled)
                    .build();
            userRepository.save(user);
        }
    }
}
