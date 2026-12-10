package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.iotstar.service.UserService;

/**
 * Controller cho khu vuc quan tri ({@code /dashboard}), duoc bao ve hai lop:
 * cau hinh URL trong {@link vn.iotstar.config.SecurityConfig} va {@link PreAuthorize}.
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public String dashboard(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        model.addAttribute("totalUsers", userService.countTotalUsers());
        model.addAttribute("activeUsers", userService.countActiveUsers());
        model.addAttribute("adminCount", userService.countUsersByRole("ADMIN"));
        model.addAttribute("memberCount", userService.countUsersByRole("USER"));
        return "dashboard";
    }
}
