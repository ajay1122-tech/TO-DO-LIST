package com.todo.todo_list.util;

import com.todo.todo_list.dto.UserResponse;
import com.todo.todo_list.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmailId(),
                user.getMobileNumber(),
                user.getRole());
    }

}
