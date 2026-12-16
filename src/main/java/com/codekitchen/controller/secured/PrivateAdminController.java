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
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class PrivateAdminController {
    private final UserService userService;
    private static final String REDIRECT_ADMIN = "redirect:/admin";

    /**
     * Creates the admin controller with its user service.
     *
     * @param userService the service used for user operations
     */
    public PrivateAdminController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Displays the admin management page with users available for the current admin's actions.
     *
     * @param model the model to populate with the current user's name and user candidates
     * @return the admin management page view name
     */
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

    /**
     * Deletes the specified user on behalf of the current admin.
     *
     * @param id the ID of the user to delete
     * @return the redirect to the admin page
     */
    @PostMapping("/delete-user")
    public String deleteUser(@RequestParam int id) {
        userService.deleteUserAsCurrentAdmin(id);

        return REDIRECT_ADMIN;
    }
}