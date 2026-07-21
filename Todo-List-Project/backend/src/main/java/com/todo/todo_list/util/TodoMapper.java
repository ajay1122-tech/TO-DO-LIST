package com.todo.todo_list.util;

import com.todo.todo_list.dto.TodoRequest;
import com.todo.todo_list.dto.TodoResponse;
import com.todo.todo_list.entity.Todo;
import com.todo.todo_list.enums.TodoStatus;

public final class TodoMapper {

    private TodoMapper() {
    }

    public static Todo toEntity(TodoRequest request, int userId) {
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setDueDate(request.getDueDate());
        todo.setUserId(userId);
        todo.setStatus(TodoStatus.PENDING);
        todo.setDeleted(false);
        return todo;
    }

    public static void updateEntity(Todo todo, TodoRequest request) {
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setDueDate(request.getDueDate());
    }

    public static TodoResponse toResponse(Todo todo) {
        if (todo == null) {
            return null;
        }
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.getDueDate(),
                todo.getStatus(),
                todo.isDeleted(),
                todo.getUserId());
    }

}
