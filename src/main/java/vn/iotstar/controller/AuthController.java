package vn.iotstar.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.iotstar.dto.LoginDTO;

/**
 * Controller xu ly trang dang nhap va trang thong bao tu choi truy cap (403).
 *
 * <p>Luong {@code POST /login} va {@code POST /logout} duoc Spring Security tu dong xu ly
 * theo cau hinh trong {@link vn.iotstar.config.SecurityConfig}.
 */
@Controller
public class AuthController {

    /**
     * Hien thi form dang nhap bang Email.
     * Neu nguoi dung da dang nhap roi thi dieu huong ve trang chu de tranh dang nhap lai.
     */
    @GetMapping("/login")
    public String login(Authentication authentication, Model model) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        model.addAttribute("loginDTO", new LoginDTO());
        return "auth/login";
    }

    /**
     * Trang thong bao 403 Access Denied khi tai khoan khong du quyen (vi du: USER vao /dashboard).
     */
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
