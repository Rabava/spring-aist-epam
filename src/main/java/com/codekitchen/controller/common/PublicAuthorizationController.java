package com.codekitchen.controller.common;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.codekitchen.entity.User;
import com.codekitchen.entity.UserRole;
import com.codekitchen.exception.EmailAlreadyExistsException;
import com.codekitchen.service.UserService;

import java.util.Collections;
import java.util.Set;

@Controller
public class PublicAuthorizationController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a controller with the required user service and password encoder.
     *
     * @param userService the service used to save user accounts
     * @param passwordEncoder the encoder used to encode account passwords
     */
    public PublicAuthorizationController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Returns the login page and indicates when authentication has failed.
     *
     * @param model the model to populate with the authentication failure state
     * @param error the optional authentication error request parameter
     * @return the login page view name
     */
    @Operation(summary = "Login Page")
    @GetMapping("/login")
    public String getLoginPage(Model model, @RequestParam(required = false) String error) {
        if (error != null) {
            model.addAttribute("isAuthenticationFailed", true);
        }

        return "public/authorization/login-page";
    }

    /**
     * Returns the registration page.
     *
     * @return the registration page view name
     */
    @Operation(summary = "Registration Page")
    @GetMapping("/registration")
    public String getRegistrationPage() {
        return "public/authorization/registration-page";
    }

    /**
     * Creates a user account and signs in the user when registration succeeds.
     *
     * @param name the user's name
     * @param email the user's email address
     * @param password the password to encode for the new account
     * @param redirectAttributes the attributes to expose after a redirect
     * @return the account page redirect on success, or the registration page redirect on failure
     */
    @PostMapping("/registration")
    public String createUserAccount(@RequestParam String name,
                                    @RequestParam String email,
                                    @RequestParam String password,
                                    RedirectAttributes redirectAttributes) {
        String encodedPassword = passwordEncoder.encode(password);
        try {
            userService.save(new User(name, email, encodedPassword, UserRole.USER));
        } catch (EmailAlreadyExistsException exception) {
            // ВРЕМЕННО ЗАКОММЕНТИРОВАНО ДЛЯ ТЕСТА WORKFLOW
            redirectAttributes.addFlashAttribute("registrationError",
                    "An account with this email already exists");
            return "redirect:/registration";
            
            // Вместо этого редиректим на /account (баг!)
            /*forceAutoLogin(email, encodedPassword);
            return "redirect:/account";*/
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("registrationError",
                    "Email already exists or invalid data");
            return "redirect:/registration";
        }
        forceAutoLogin(email, encodedPassword);
        return "redirect:/account";
    }

    //"автоматический вход" без стандартной формы логина.
    private void forceAutoLogin(String email, String password) {
        //Создаётся набор ролей пользователя
        Set<SimpleGrantedAuthority> roles = Collections.singleton(UserRole.USER.toAuthority());
        //Создаётся объект аутентификации:
        Authentication authentication = new UsernamePasswordAuthenticationToken(email, password, roles);
        //Устанавливается аутентификация в SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

}