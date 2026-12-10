package com.codekitchen.service;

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

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findById(int id) {
        return userRepository.findById(id);
    }

    public List<User> findAllByRoleIn(Iterable<UserRole> roles) {
        return userRepository.findAllByRoleInOrderById(roles);
    }

    public void save(@NonNull User user) {
        if (userRepository.findByEmailIgnoreCase(user.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }
        userRepository.save(user);
    }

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

    public void deleteById(int id) {
        userRepository.deleteById(id);
    }

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository
            .findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Authenticated user = " + email + " was not found"));
    }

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
