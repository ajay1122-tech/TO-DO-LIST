package com.todo.todo_list.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.todo.todo_list.dto.AdminStatsResponse;
import com.todo.todo_list.dto.AdminUserDetailResponse;
import com.todo.todo_list.dto.TodoResponse;
import com.todo.todo_list.dto.UserResponse;
import com.todo.todo_list.entity.User;
import com.todo.todo_list.exception.InvalidCredentialsException;
import com.todo.todo_list.service.AdminService;
import com.todo.todo_list.util.SecurityUtil;
import com.todo.todo_list.util.UserMapper;

@RestController
@RequestMapping("/admin")
@CrossOrigin("*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private SecurityUtil securityUtil;

    private void requireAdmin() {
        if (!securityUtil.isAdmin()) {
            throw new InvalidCredentialsException("Access denied: Admin role required");
        }
    }

    @GetMapping("/stats")
    public AdminStatsResponse getSystemStats() {
        requireAdmin();
        return adminService.getSystemStats();
    }

    @GetMapping("/users")
    public List<AdminUserDetailResponse> getAllUsersWithStats() {
        requireAdmin();
        return adminService.getAllUsersWithStats();
    }

    @GetMapping("/users/{userId}/todos")
    public List<TodoResponse> getUserTodos(@PathVariable int userId) {
        requireAdmin();
        return adminService.getUserTodos(userId);
    }

    @PutMapping("/users/{userId}/role")
    public UserResponse changeUserRole(@PathVariable int userId, @RequestBody Map<String, String> body) {
        requireAdmin();
        String newRole = body.get("role");
        return adminService.changeUserRole(userId, newRole);
    }

    @DeleteMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable int userId) {
        requireAdmin();
        adminService.deleteUserAndTodos(userId);
    }
}

