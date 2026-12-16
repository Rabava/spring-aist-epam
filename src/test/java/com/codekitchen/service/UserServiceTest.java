package com.codekitchen.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.codekitchen.exception.EmailAlreadyExistsException;
import com.codekitchen.exception.ResourceNotFoundException;
import com.codekitchen.entity.User;
import com.codekitchen.entity.UserRole;
import com.codekitchen.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String CALLER_EMAIL = "caller@test.com";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(CALLER_EMAIL, "n/a"));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    class GetCurrentUser {

        @Test
        void should_returnUser_when_emailMatchesAuthenticatedName() {
            User caller = user(1, UserRole.USER);
            givenCaller(caller);

            User result = userService.getCurrentUser();

            assertThat(result).isSameAs(caller);
        }

        @Test
        void should_throwNotFound_when_authenticatedUserDoesNotExist() {
            given(userRepository.findByEmailIgnoreCase(CALLER_EMAIL)).willReturn(Optional.empty());

            assertThatThrownBy(() -> userService.getCurrentUser())
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Authenticated user = " + CALLER_EMAIL + " was not found");
        }

        @Test
        void should_throwAuthCredentialsNotFound_when_noAuthentication() {
            SecurityContextHolder.clearContext();

            assertThatThrownBy(() -> userService.getCurrentUser())
                    .isInstanceOf(AuthenticationCredentialsNotFoundException.class)
                    .hasMessage("No authentication found in the security context");

            then(userRepository).should(never()).findByEmailIgnoreCase(any());
        }
    }

    @Nested
    class UpdateRole {

        @ParameterizedTest
        @EnumSource(value = UserRole.class, names = {"USER", "ADMIN"})
        void should_throwAccessDenied_when_callerIsNotSuperAdmin(UserRole callerRole) {
            givenCaller(user(1, callerRole));

            assertThatThrownBy(() -> userService.updateRole(2, UserRole.ADMIN))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("Only super admin can change user roles");

            then(userRepository).should(never()).updateRole(anyInt(), any());
        }

        @ParameterizedTest
        @EnumSource(value = UserRole.class, names = {"USER", "SUPER_ADMIN"})
        void should_throwAccessDenied_when_newRoleIsNotAdmin(UserRole newRole) {
            givenCaller(user(1, UserRole.SUPER_ADMIN));

            assertThatThrownBy(() -> userService.updateRole(2, newRole))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("Only promotion to ADMIN is allowed");

            then(userRepository).should(never()).updateRole(anyInt(), any());
        }

        @Test
        void should_throwNotFound_when_targetDoesNotExist() {
            givenCaller(user(1, UserRole.SUPER_ADMIN));
            given(userRepository.findById(99)).willReturn(Optional.empty());

            assertThatThrownBy(() -> userService.updateRole(99, UserRole.ADMIN))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found");

            then(userRepository).should(never()).updateRole(anyInt(), any());
        }

        @Test
        void should_throwAccessDenied_when_superAdminChangesOwnRole() {
            User caller = user(1, UserRole.SUPER_ADMIN);
            givenCaller(caller);
            given(userRepository.findById(1)).willReturn(Optional.of(caller));

            assertThatThrownBy(() -> userService.updateRole(1, UserRole.ADMIN))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("You cannot change your own role");

            then(userRepository).should(never()).updateRole(anyInt(), any());
        }

        @ParameterizedTest
        @EnumSource(value = UserRole.class, names = {"ADMIN", "SUPER_ADMIN"})
        void should_throwAccessDenied_when_targetIsNotRegularUser(UserRole targetRole) {
            givenCaller(user(1, UserRole.SUPER_ADMIN));
            given(userRepository.findById(2)).willReturn(Optional.of(user(2, targetRole)));

            assertThatThrownBy(() -> userService.updateRole(2, UserRole.ADMIN))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("Only regular users can be promoted to admin");

            then(userRepository).should(never()).updateRole(anyInt(), any());
        }

        @Test
        void should_promoteUserToAdmin_when_superAdminPromotesRegularUser() {
            givenCaller(user(1, UserRole.SUPER_ADMIN));
            given(userRepository.findById(2)).willReturn(Optional.of(user(2, UserRole.USER)));

            userService.updateRole(2, UserRole.ADMIN);

            then(userRepository).should().updateRole(2, UserRole.ADMIN);
        }
    }

    @Nested
    class DeleteUserAsCurrentAdmin {

        @Test
        void should_throwAccessDenied_when_callerIsRegularUser() {
            givenCaller(user(1, UserRole.USER));

            assertThatThrownBy(() -> userService.deleteUserAsCurrentAdmin(2))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("Only admins can delete users");

            then(userRepository).should(never()).findById(anyInt());
            then(userRepository).should(never()).delete(any());
        }

        @Test
        void should_throwNotFound_when_targetDoesNotExist() {
            givenCaller(user(1, UserRole.ADMIN));
            given(userRepository.findById(99)).willReturn(Optional.empty());

            assertThatThrownBy(() -> userService.deleteUserAsCurrentAdmin(99))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found");

            then(userRepository).should(never()).delete(any());
        }

        @ParameterizedTest
        @EnumSource(value = UserRole.class, names = {"ADMIN", "SUPER_ADMIN"})
        void should_throwAccessDenied_when_adminDeletesOwnAccount(UserRole callerRole) {
            User caller = user(1, callerRole);
            givenCaller(caller);
            given(userRepository.findById(1)).willReturn(Optional.of(caller));

            assertThatThrownBy(() -> userService.deleteUserAsCurrentAdmin(1))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("You cannot delete your own account");

            then(userRepository).should(never()).delete(any());
        }

        @ParameterizedTest
        @EnumSource(value = UserRole.class, names = {"ADMIN", "SUPER_ADMIN"})
        void should_throwAccessDenied_when_targetIsSuperAdmin(UserRole callerRole) {
            givenCaller(user(1, callerRole));
            given(userRepository.findById(2)).willReturn(Optional.of(user(2, UserRole.SUPER_ADMIN)));

            assertThatThrownBy(() -> userService.deleteUserAsCurrentAdmin(2))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("Cannot delete super admin");

            then(userRepository).should(never()).delete(any());
        }

        @Test
        void should_throwAccessDenied_when_adminDeletesAnotherAdmin() {
            givenCaller(user(1, UserRole.ADMIN));
            given(userRepository.findById(2)).willReturn(Optional.of(user(2, UserRole.ADMIN)));

            assertThatThrownBy(() -> userService.deleteUserAsCurrentAdmin(2))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessage("Only super admin can delete admins");

            then(userRepository).should(never()).delete(any());
        }

        @ParameterizedTest
        @EnumSource(value = UserRole.class, names = {"ADMIN", "SUPER_ADMIN"})
        void should_deleteTarget_when_adminDeletesRegularUser(UserRole callerRole) {
            User target = user(2, UserRole.USER);
            givenCaller(user(1, callerRole));
            given(userRepository.findById(2)).willReturn(Optional.of(target));

            userService.deleteUserAsCurrentAdmin(2);

            then(userRepository).should().delete(target);
            then(userRepository).should(never()).deleteById(anyInt());
        }

        @Test
        void should_deleteTarget_when_superAdminDeletesAdmin() {
            User target = user(2, UserRole.ADMIN);
            givenCaller(user(1, UserRole.SUPER_ADMIN));
            given(userRepository.findById(2)).willReturn(Optional.of(target));

            userService.deleteUserAsCurrentAdmin(2);

            then(userRepository).should().delete(target);
        }
    }

    @Nested
    class Save {

        @Test
        void should_throwEmailAlreadyExistsException_when_emailAlreadyInDb() {
            User newUser = user(3, UserRole.USER);
            given(userRepository.findByEmailIgnoreCase(newUser.getEmail()))
                    .willReturn(Optional.of(new User()));

            assertThatThrownBy(() -> userService.save(newUser))
                    .isInstanceOf(EmailAlreadyExistsException.class);

            then(userRepository).should(never()).save(any());
        }
    }

    @Nested
    class Delegation {

        @Test
        void should_returnRepositoryResult_when_findById() {
            User found = user(5, UserRole.USER);
            given(userRepository.findById(5)).willReturn(Optional.of(found));

            assertThat(userService.findById(5)).containsSame(found);
        }

        @Test
        void should_returnEmpty_when_findByIdMisses() {
            given(userRepository.findById(5)).willReturn(Optional.empty());

            assertThat(userService.findById(5)).isEmpty();
        }

        @Test
        void should_returnRepositoryResult_when_findAllByRoleIn() {
            List<UserRole> roles = List.of(UserRole.USER, UserRole.ADMIN);
            List<User> users = List.of(user(1, UserRole.USER), user(2, UserRole.ADMIN));
            given(userRepository.findAllByRoleInOrderById(roles)).willReturn(users);

            assertThat(userService.findAllByRoleIn(roles)).isEqualTo(users);
        }

        @Test
        void should_delegateToRepository_when_save() {
            User toSave = user(3, UserRole.USER);

            userService.save(toSave);

            then(userRepository).should().save(toSave);
        }

        @Test
        void should_delegateToRepository_when_deleteById() {
            userService.deleteById(7);

            then(userRepository).should().deleteById(7);
        }
    }

    private void givenCaller(User caller) {
        given(userRepository.findByEmailIgnoreCase(CALLER_EMAIL)).willReturn(Optional.of(caller));
    }

    private static User user(int id, UserRole role) {
        User user = new User("name" + id, "user" + id + "@test.com", "hash", role);
        user.setId(id);
        return user;
    }
}
