package com.todo.todo_list.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.todo.todo_list.dto.TodoRequest;
import com.todo.todo_list.dto.TodoResponse;
import com.todo.todo_list.entity.Todo;
import com.todo.todo_list.enums.TodoStatus;
import com.todo.todo_list.exception.ResourceNotFoundException;
import com.todo.todo_list.repository.TodoRepository;
import com.todo.todo_list.repository.UserRepository;
import com.todo.todo_list.service.TodoService;
import com.todo.todo_list.util.TodoMapper;

import com.todo.todo_list.util.SecurityUtil;

@Service
public class TodoServiceImpl implements TodoService {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SecurityUtil securityUtil;

    @Override
    public TodoResponse createTodo(int userId, TodoRequest request) {
        securityUtil.verifyUserAccess(userId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        Todo todo = TodoMapper.toEntity(request, userId);
        Todo saved = todoRepository.save(todo);
        return TodoMapper.toResponse(saved);
    }

    @Override
    public List<TodoResponse> getAllTodos(int userId) {
        securityUtil.verifyUserAccess(userId);
        return todoRepository.findByUserIdAndDeletedFalse(userId)
                .stream()
                .map(TodoMapper::toResponse)
                .toList();
    }

    @Override
    public TodoResponse getTodoById(int id) {
        Todo todo = findTodoOrThrow(id);
        securityUtil.verifyUserAccess(todo.getUserId());
        return TodoMapper.toResponse(todo);
    }

    @Override
    public TodoResponse updateTodo(int id, TodoRequest request) {
        Todo todo = findTodoOrThrow(id);
        securityUtil.verifyUserAccess(todo.getUserId());
        TodoMapper.updateEntity(todo, request);
        Todo saved = todoRepository.save(todo);
        return TodoMapper.toResponse(saved);
    }

    @Override
    public TodoResponse markComplete(int id) {
        Todo todo = findTodoOrThrow(id);
        securityUtil.verifyUserAccess(todo.getUserId());
        todo.setStatus(TodoStatus.COMPLETED);
        Todo saved = todoRepository.save(todo);
        return TodoMapper.toResponse(saved);
    }

    @Override
    public void deleteTodo(int id) {
        Todo todo = findTodoOrThrow(id);
        securityUtil.verifyUserAccess(todo.getUserId());
        todo.setDeleted(true);
        todoRepository.save(todo);
    }

    @Override
    public List<TodoResponse> getPendingTodos(int userId) {
        securityUtil.verifyUserAccess(userId);
        return todoRepository.findByUserIdAndStatusAndDeletedFalse(userId, TodoStatus.PENDING)
                .stream()
                .map(TodoMapper::toResponse)
                .toList();
    }

    @Override
    public List<TodoResponse> getCompletedTodos(int userId) {
        securityUtil.verifyUserAccess(userId);
        return todoRepository.findByUserIdAndStatusAndDeletedFalse(userId, TodoStatus.COMPLETED)
                .stream()
                .map(TodoMapper::toResponse)
                .toList();
    }

    @Override
    public List<TodoResponse> getUpcomingTodos(int userId) {
        securityUtil.verifyUserAccess(userId);
        return todoRepository.findByUserIdAndDueDateAfterAndDeletedFalse(userId, LocalDate.now())
                .stream()
                .map(TodoMapper::toResponse)
                .toList();
    }

    @Override
    public List<TodoResponse> getDeletedTodos(int userId) {
        securityUtil.verifyUserAccess(userId);
        return todoRepository.findByUserIdAndDeletedTrue(userId)
                .stream()
                .map(TodoMapper::toResponse)
                .toList();
    }

    private Todo findTodoOrThrow(int id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found with id: " + id));
    }
}
