package com.todo.todo_list.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.todo.todo_list.entity.User;
import com.todo.todo_list.exception.InvalidCredentialsException;
import com.todo.todo_list.repository.UserRepository;

@Component
public class SecurityUtil {

    private final UserRepository userRepository;

    public SecurityUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String getAuthenticatedEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new InvalidCredentialsException("User is not authenticated");
        }
        return authentication.getName();
    }

    public User getAuthenticatedUser() {
        String email = getAuthenticatedEmail();
        User user = userRepository.findByEmailId(email);
        if (user == null) {
            throw new InvalidCredentialsException("Authenticated user not found");
        }
        return user;
    }

    public void verifyUserAccess(int userId) {
        User authenticatedUser = getAuthenticatedUser();
        // Admins can access any user's data
        if ("ROLE_ADMIN".equals(authenticatedUser.getRole())) {
            return;
        }
        if (authenticatedUser.getId() != userId) {
            throw new InvalidCredentialsException("Unauthorized access to requested user data");
        }
    }

    public boolean isAdmin() {
        User authenticatedUser = getAuthenticatedUser();
        return "ROLE_ADMIN".equals(authenticatedUser.getRole());
    }
}
