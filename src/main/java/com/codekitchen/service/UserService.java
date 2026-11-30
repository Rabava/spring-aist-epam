package com.codekitchen.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.codekitchen.entity.User;
import com.codekitchen.entity.UserRole;
import com.codekitchen.repository.UserRepository;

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
        userRepository.save(user);
    }

    public void updateRole(int id, UserRole newRole) {
        userRepository.updateRole(id, newRole);
    }

    public void deleteById(int id) {
        userRepository.deleteById(id);
    }

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User with email = " + email + " not found"));
    }

    @Transactional
    public void deleteUserAsCurrentAdmin(int targetId) {
        User currentUser = getCurrentUser();
        User targetUser = findById(targetId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (targetUser.isSuperAdmin()) {
            throw new SecurityException("Cannot delete super admin");
        }
        
        if (targetUser.isAdmin() && !currentUser.isSuperAdmin()) {
            throw new SecurityException("Only super admin can delete admins");
        }

        deleteById(targetId);
    }
}
