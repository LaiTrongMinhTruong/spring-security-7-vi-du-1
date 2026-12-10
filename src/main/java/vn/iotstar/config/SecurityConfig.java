package vn.iotstar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/**
 * Cau hinh bao mat trung tam bang Spring Security 7 cho Vi du 1.
 *
 * <p>Cac quy tac chinh:
 * <ul>
 *     <li>Dang nhap qua form tai {@code /login} voi tham so {@code email} va {@code password}.</li>
 *     <li>Dieu huong thong minh sau dang nhap: {@code ROLE_ADMIN} -&gt; {@code /dashboard},
 *         {@code ROLE_USER} -&gt; {@code /} (khac phuc loi 403 oan cua tai lieu goc khi USER login).</li>
 *     <li>Phan biet thong bao loi: sai thong tin ({@code ?error=true}) va tai khoan bi khoa ({@code ?disabled=true}).</li>
 *     <li>Bao ve CSRF mac dinh duoc giu nguyen cho ca form {@code /login} va {@code /logout}.</li>
 *     <li>Trang {@code /dashboard} chi cho phep {@code ROLE_ADMIN}; truy cap trai phep chuyen toi {@code /access-denied}.</li>
 * </ul>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Dieu huong sau khi dang nhap thanh cong theo vai tro cua nguoi dung.
     */
    @Bean
    AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return (request, response, authentication) -> {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch("ROLE_ADMIN"::equals);
            response.sendRedirect(request.getContextPath() + (isAdmin ? "/dashboard" : "/"));
        };
    }

    /**
     * Phan loai ly do dang nhap that bai de giao dien hien thi thong bao chinh xac.
     */
    @Bean
    AuthenticationFailureHandler loginFailureHandler() {
        return (request, response, exception) -> {
            if (exception instanceof DisabledException) {
                response.sendRedirect(request.getContextPath() + "/login?disabled=true");
            } else {
                response.sendRedirect(request.getContextPath() + "/login?error=true");
            }
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationSuccessHandler roleBasedSuccessHandler,
            AuthenticationFailureHandler loginFailureHandler) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/css/**", "/images/**", "/favicon.ico", "/error", "/access-denied").permitAll()
                        .requestMatchers("/dashboard", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/profile").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(roleBasedSuccessHandler)
                        .failureHandler(loginFailureHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }
}
