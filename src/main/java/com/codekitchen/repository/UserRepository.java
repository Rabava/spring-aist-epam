package com.codekitchen.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.codekitchen.entity.User;
import com.codekitchen.entity.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    /**
     * Finds users with any of the specified roles, ordered by ID.
     *
     * @param roles the roles to match
     * @return the matching users, ordered by ID
     */
    List<User> findAllByRoleInOrderById(Iterable<UserRole> roles);
    /**
     * Finds a user by email address, ignoring case.
     *
     * @param email the email address to search for
     * @return an optional containing the matching user, or empty if none is found
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Updates the role of the user with the specified ID.
     *
     * @param id the ID of the user to update
     * @param newRole the role to assign
     */
    @Modifying
    @Query("UPDATE User SET role = :role WHERE id = :id")
    void updateRole(int id, @Param("role") UserRole newRole);
}