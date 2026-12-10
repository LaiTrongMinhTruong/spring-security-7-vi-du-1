package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test kiem thu day du luong Spring Security 7 cua Vi du 1:
 * dang nhap bang email, hien thi thong tin user tren header, phan quyen ADMIN/USER,
 * chan tai khoan bi khoa va dang xuat.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class SecurityFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicPages_areAccessibleWithoutLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("IOTSTAR SHOP")))
                .andExpect(content().string(containsString("Đăng nhập")));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đăng nhập hệ thống")));
    }

    @Test
    void protectedPages_redirectToLoginWhenAnonymous() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void adminEmailLogin_redirectsToDashboard() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "trungnh@hcmute.edu.vn")
                        .param("password", "123456")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void userEmailLogin_redirectsToHome() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "user@iotstar.vn")
                        .param("password", "123456")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void invalidCredentials_redirectToLoginError() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "trungnh@hcmute.edu.vn")
                        .param("password", "wrongpass")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    void disabledAccount_redirectsToLoginDisabled() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "locked@iotstar.vn")
                        .param("password", "123456")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?disabled=true"));
    }

    @Test
    void header_displaysAuthenticatedUserEmailAndRoleAuthorizationWorks() throws Exception {
        // ADMIN truy cap /dashboard thanh cong va header hien thi email
        mockMvc.perform(get("/dashboard")
                        .with(user("trungnh@hcmute.edu.vn").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("trungnh@hcmute.edu.vn")))
                .andExpect(content().string(containsString("Admin Dashboard")));

        // USER truy cap /profile thanh cong nhung bi 403 khi vao /dashboard
        mockMvc.perform(get("/profile")
                        .with(user("user@iotstar.vn").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("user@iotstar.vn")))
                .andExpect(content().string(containsString("Nguyễn Văn An")));

        mockMvc.perform(get("/dashboard")
                        .with(user("user@iotstar.vn").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void logout_redirectsToLoginWithLogoutParam() throws Exception {
        mockMvc.perform(post("/logout")
                        .with(user("trungnh@hcmute.edu.vn").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }
}
