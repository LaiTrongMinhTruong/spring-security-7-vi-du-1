package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.iotstar.service.UserService;

/**
 * Controller phuc vu trang chu cong khai ({@code /}) va trang ho so ca nhan ({@code /profile}).
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final UserService userService;

    /**
     * Trang chu: cho phep truy cap cong khai; neu da dang nhap se nap them {@code currentUser}
     * (da anh xa qua MapStruct) de hien thi thong tin chi tiet.
     */
    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("totalUsers", userService.countTotalUsers());
        model.addAttribute("activeUsers", userService.countActiveUsers());

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            userService.findByEmail(authentication.getName())
                    .ifPresent(userDto -> model.addAttribute("currentUser", userDto));
        }
        return "home";
    }

    /**
     * Trang ho so ca nhan: yeu cau da dang nhap ({@code authenticated()}).
     */
    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        userService.findByEmail(authentication.getName())
                .ifPresent(userDto -> model.addAttribute("currentUser", userDto));
        return "profile";
    }
}
