package com.codekitchen.controller.common;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.codekitchen.config.SecurityConfig;
import com.codekitchen.entity.User;
import com.codekitchen.exception.EmailAlreadyExistsException;
import com.codekitchen.repository.UserRepository;
import com.codekitchen.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(PublicAuthorizationController.class)
@Import(SecurityConfig.class)
class PublicAuthorizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @Test
    void should_redirectToRegistrationWithError_when_emailAlreadyExists() throws Exception {
        willThrow(new EmailAlreadyExistsException("john@test.com")).given(userService).save(any(User.class));

        mockMvc.perform(registrationRequest())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registration"))
                .andExpect(flash().attribute("registrationError", "An account with this email already exists"));
    }

    @Test
    void should_redirectToRegistrationWithError_when_databaseRejectsData() throws Exception {
        willThrow(new DataIntegrityViolationException("duplicate")).given(userService).save(any(User.class));

        mockMvc.perform(registrationRequest())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registration"))
                .andExpect(flash().attribute("registrationError", "Email already exists or invalid data"));
    }

    @Test
    void should_redirectToAccount_when_registrationSucceeds() throws Exception {
        mockMvc.perform(registrationRequest())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account"))
                .andExpect(flash().attributeCount(0));
    }

    private static MockHttpServletRequestBuilder registrationRequest() {
        return post("/registration")
                .param("name", "John")
                .param("email", "john@test.com")
                .param("password", "secret")
                .with(csrf());
    }
}
