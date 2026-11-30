
package com.codekitchen.controller.secured;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.codekitchen.entity.User;
import com.codekitchen.entity.UserRole;
import com.codekitchen.service.UserService;

import java.util.Optional;

@Controller
@RequestMapping("/super-admin")
public class PrivateSuperAdminController {
    private final UserService userService;
    private static final String REDIRECT_ADMIN = "redirect:/admin";

    public PrivateSuperAdminController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/make-user-admin")
    public String makeUserAdmin(@RequestParam int id) {
        Optional<User> userToBeUpgradedOptional = userService.findById(id);
        if (userToBeUpgradedOptional.isEmpty()) {
            return REDIRECT_ADMIN;
        }

        User userToBeUpgraded = userToBeUpgradedOptional.get();
        if (userToBeUpgraded.isSuperAdmin()) return REDIRECT_ADMIN;

        userService.updateRole(id, UserRole.ADMIN);
        return REDIRECT_ADMIN;
    }
}
