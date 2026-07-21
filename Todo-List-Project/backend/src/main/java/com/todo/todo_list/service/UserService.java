package com.todo.todo_list.service;

import java.util.List;

import com.todo.todo_list.dto.LoginRequest;
import com.todo.todo_list.dto.LoginResponse;
import com.todo.todo_list.dto.UserRegisterRequest;
import com.todo.todo_list.dto.UserResponse;
import com.todo.todo_list.dto.UserUpdateRequest;

public interface UserService {

    UserResponse registerUser(UserRegisterRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(int id);

    UserResponse updateUser(int id, UserUpdateRequest request);

    void deleteUser(int id);

    LoginResponse login(LoginRequest request);

}
