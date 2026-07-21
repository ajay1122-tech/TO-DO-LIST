package com.todo.todo_list.service;

import java.util.List;

import com.todo.todo_list.dto.TodoRequest;
import com.todo.todo_list.dto.TodoResponse;

public interface TodoService {

    TodoResponse createTodo(int userId, TodoRequest request);

    List<TodoResponse> getAllTodos(int userId);

    TodoResponse getTodoById(int id);

    TodoResponse updateTodo(int id, TodoRequest request);

    TodoResponse markComplete(int id);

    void deleteTodo(int id);

    List<TodoResponse> getPendingTodos(int userId);

    List<TodoResponse> getCompletedTodos(int userId);

    List<TodoResponse> getUpcomingTodos(int userId);

    List<TodoResponse> getDeletedTodos(int userId);

}
