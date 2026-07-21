package com.todo.todo_list.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.todo.todo_list.dto.AdminStatsResponse;
import com.todo.todo_list.dto.AdminUserDetailResponse;
import com.todo.todo_list.dto.LoginResponse;
import com.todo.todo_list.dto.TodoResponse;
import com.todo.todo_list.dto.UserResponse;
import com.todo.todo_list.entity.User;
import com.todo.todo_list.enums.TodoStatus;
import com.todo.todo_list.exception.DuplicateResourceException;
import com.todo.todo_list.exception.ResourceNotFoundException;
import com.todo.todo_list.repository.TodoRepository;
import com.todo.todo_list.repository.UserRepository;
import com.todo.todo_list.service.AdminService;
import com.todo.todo_list.util.JwtUtil;
import com.todo.todo_list.util.TodoMapper;
import com.todo.todo_list.util.UserMapper;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public AdminStatsResponse getSystemStats() {
        long totalUsers = userRepository.count();
        long totalTodos = todoRepository.count();
        long completedTodos = todoRepository.countByStatusAndDeletedFalse(TodoStatus.COMPLETED);
        long pendingTodos = todoRepository.countByStatusAndDeletedFalse(TodoStatus.PENDING);
        long deletedTodos = todoRepository.countByDeletedTrue();

        return new AdminStatsResponse(totalUsers, totalTodos, completedTodos, pendingTodos, deletedTodos);
    }

    @Override
    public List<AdminUserDetailResponse> getAllUsersWithStats() {
        return userRepository.findAll().stream().map(user -> {
            long total = todoRepository.countByUserIdAndDeletedFalse(user.getId());
            long completed = todoRepository.countByUserIdAndStatusAndDeletedFalse(user.getId(), TodoStatus.COMPLETED);
            long pending = todoRepository.countByUserIdAndStatusAndDeletedFalse(user.getId(), TodoStatus.PENDING);
            return new AdminUserDetailResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmailId(),
                    user.getMobileNumber(),
                    user.getRole(),
                    total,
                    pending,
                    completed
            );
        }).collect(Collectors.toList());
    }

    @Override
    public List<TodoResponse> getUserTodos(int userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return todoRepository.findByUserIdAndDeletedFalse(userId)
                .stream()
                .map(TodoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse changeUserRole(int userId, String newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (!newRole.equals("ROLE_USER") && !newRole.equals("ROLE_ADMIN")) {
            throw new IllegalArgumentException("Invalid role: " + newRole + ". Must be ROLE_USER or ROLE_ADMIN");
        }

        user.setRole(newRole);
        User saved = userRepository.save(user);
        return UserMapper.toResponse(saved);
    }

    @Override
    public void deleteUserAndTodos(int userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        // Soft or hard delete all user todos then delete user
        todoRepository.findByUserIdAndDeletedFalse(userId).forEach(todo -> {
            todo.setDeleted(true);
            todoRepository.save(todo);
        });
        userRepository.deleteById(userId);
    }
}
