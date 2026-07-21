package com.todo.todo_list.service;

import java.util.List;

import com.todo.todo_list.dto.AdminStatsResponse;
import com.todo.todo_list.dto.AdminUserDetailResponse;
import com.todo.todo_list.dto.TodoResponse;
import com.todo.todo_list.dto.UserResponse;

public interface AdminService {

    AdminStatsResponse getSystemStats();

    List<AdminUserDetailResponse> getAllUsersWithStats();

    List<TodoResponse> getUserTodos(int userId);

    UserResponse changeUserRole(int userId, String newRole);

    void deleteUserAndTodos(int userId);
}

