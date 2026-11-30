package com.codekitchen.controller.secured;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.codekitchen.entity.User;
import com.codekitchen.entity.UserRole;
import com.codekitchen.service.UserService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class PrivateAdminController {
    private final UserService userService;
    private static final String REDIRECT_ADMIN = "redirect:/admin";

    public PrivateAdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String getManagementPage(Model model) {
        User user = userService.getCurrentUser();

        model.addAttribute("userName", user.getName());
        if (user.isSuperAdmin()) {
            List<User> candidatesToDelete = userService.findAllByRoleIn(Arrays.asList(UserRole.USER, UserRole.ADMIN));
            List<User> candidatesToUpgrade = candidatesToDelete.stream()
                    .filter(candidate -> candidate.isSimpleUser())
                    .collect(Collectors.toList());
            model.addAttribute("candidatesToDelete", candidatesToDelete);
            model.addAttribute("candidatesToUpgrade", candidatesToUpgrade);
        } else {
            List<User> candidatesToDelete = userService.findAllByRoleIn(Collections.singleton(UserRole.USER));
            model.addAttribute("candidatesToDelete", candidatesToDelete);
        }

        return "private/admin/management-page";
    }

    @PostMapping("/delete-user")
    public String deleteUser(@RequestParam int id) {
        Optional<User> userToBeDeletedOptional = userService.findById(id);
        if (userToBeDeletedOptional.isEmpty()) {
            return REDIRECT_ADMIN;
        }

        User userToBeDeleted = userToBeDeletedOptional.get();
        User currentUser = userService.getCurrentUser();

        if (userToBeDeleted.isSuperAdmin()) return REDIRECT_ADMIN;
        if (userToBeDeleted.isAdmin() && !currentUser.isSuperAdmin()) return REDIRECT_ADMIN;

        userService.deleteById(id);
        return REDIRECT_ADMIN;
    }
}