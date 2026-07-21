package com.todo.todo_list.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.todo.todo_list.dto.LoginRequest;
import com.todo.todo_list.dto.LoginResponse;
import com.todo.todo_list.dto.UserRegisterRequest;
import com.todo.todo_list.dto.UserResponse;
import com.todo.todo_list.dto.UserUpdateRequest;
import com.todo.todo_list.entity.User;
import com.todo.todo_list.exception.DuplicateResourceException;
import com.todo.todo_list.exception.InvalidCredentialsException;
import com.todo.todo_list.exception.ResourceNotFoundException;
import com.todo.todo_list.repository.UserRepository;
import com.todo.todo_list.service.UserService;
import com.todo.todo_list.util.JwtUtil;
import com.todo.todo_list.util.UserMapper;

import com.todo.todo_list.util.SecurityUtil;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SecurityUtil securityUtil;

    @Override
    public UserResponse registerUser(UserRegisterRequest request) {

        if (userRepository.existsByEmailId(request.getEmailId())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmailId(request.getEmailId());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setMobileNumber(request.getMobileNumber());

        User saved = userRepository.save(user);
        return UserMapper.toResponse(saved);
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    public UserResponse getUserById(int id) {
        securityUtil.verifyUserAccess(id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return UserMapper.toResponse(user);
    }

    @Override
    public UserResponse updateUser(int id, UserUpdateRequest request) {
        securityUtil.verifyUserAccess(id);

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        // If email is changing, make sure the new one isn't already taken
        if (!existingUser.getEmailId().equalsIgnoreCase(request.getEmailId())
                && userRepository.existsByEmailId(request.getEmailId())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        existingUser.setName(request.getName());
        existingUser.setEmailId(request.getEmailId());
        existingUser.setMobileNumber(request.getMobileNumber());

        User saved = userRepository.save(existingUser);
        return UserMapper.toResponse(saved);
    }

    @Override
    public void deleteUser(int id) {
        securityUtil.verifyUserAccess(id);
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmailId(request.getEmailId());

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmailId());
        UserResponse userResponse = UserMapper.toResponse(user);

        return new LoginResponse("Login successful", token, userResponse);
    }
}
