package com.codekitchen.service;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.codekitchen.entity.User;
import com.codekitchen.entity.UserRole;
import com.codekitchen.repository.UserRepository;

import com.codekitchen.exception.EmailAlreadyExistsException;
import com.codekitchen.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;

    /**
     * Creates a user service backed by the specified repository.
     *
     * @param userRepository the repository used to access users
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Finds a user by their identifier.
     *
     * @param id the user's identifier
     * @return an {@code Optional} containing the user if found, or empty otherwise
     */
    public Optional<User> findById(int id) {
        return userRepository.findById(id);
    }

    /**
     * Finds users whose roles are among the specified roles, ordered by identifier.
     *
     * @param roles the roles to match
     * @return users with a matching role, ordered by identifier
     */
    public List<User> findAllByRoleIn(Iterable<UserRole> roles) {
        return userRepository.findAllByRoleInOrderById(roles);
    }

    /**
     * Saves a user if no user with the same email address already exists.
     *
     * @param user the user to save
     * @throws EmailAlreadyExistsException if a user with the same email address exists
     */
    public void save(@NonNull User user) {
        if (userRepository.findByEmailIgnoreCase(user.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }
        userRepository.save(user);
    }

    /**
     * Updates the role of a user.
     *
     * @param id      the ID of the user whose role is to be updated
     * @param newRole the new role for the user
     */
    public void updateRole(int id, UserRole newRole) {
        User currentUser = getCurrentUser();
        // Only super admin can change user roles
        if (!currentUser.isSuperAdmin()) {
            throw new AccessDeniedException(
                    "Only super admin can change user roles");
        }
        if (newRole != UserRole.ADMIN) {
            throw new AccessDeniedException(
                    "Only promotion to ADMIN is allowed");
        }
        User targetUser = findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        // Super admin cannot change their own role
        if (currentUser.getId() == targetUser.getId()) {
            throw new AccessDeniedException(
                    "You cannot change your own role");
        }
        // Only regular users can be promoted
        if (!targetUser.isSimpleUser()) {
            throw new AccessDeniedException(
                    "Only regular users can be promoted to admin");
        }

        userRepository.updateRole(id, newRole);
    }

    /**
     * Deletes a user by their identifier.
     *
     * @param id the identifier of the user to delete
     */
    public void deleteById(int id) {
        userRepository.deleteById(id);
    }

    /**
     * Retrieves the user associated with the current security context.
     *
     * @return the authenticated user
     * @throws AuthenticationCredentialsNotFoundException if the security context
     *                                                    holds no authentication
     * @throws ResourceNotFoundException if the authenticated user's email is not found
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AuthenticationCredentialsNotFoundException(
                    "No authentication found in the security context");
        }
        String email = authentication.getName();
        return userRepository
            .findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Authenticated user = " + email + " was not found"));
    }

    /**
     * Deletes another user if the current user has sufficient administrative privileges.
     *
     * @param targetId the identifier of the user to delete
     * @throws AccessDeniedException if the current user lacks permission, attempts to
     *                               delete themselves, or targets a protected account
     * @throws ResourceNotFoundException if no user with the specified identifier
     *                                    exists
     */
    @Transactional
    public void deleteUserAsCurrentAdmin(int targetId) {
        User currentUser = getCurrentUser();      
        // Only admins and super admins can delete users
        if (!currentUser.isAdmin() && !currentUser.isSuperAdmin()) {
            throw new AccessDeniedException(
                    "Only admins can delete users");
        }
        User targetUser = findById(targetId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        // Users cannot delete themselves
        if (currentUser.getId() == targetUser.getId()) {
            throw new AccessDeniedException(
                    "You cannot delete your own account");
        }
        // Super admin accounts are protected
        if (targetUser.isSuperAdmin()) {
            throw new AccessDeniedException(
                    "Cannot delete super admin");
        }
        // Only super admin can delete another admin
        if (targetUser.isAdmin() && !currentUser.isSuperAdmin()) {
            throw new AccessDeniedException(
                    "Only super admin can delete admins");
        }

        userRepository.delete(targetUser);
    }

}
