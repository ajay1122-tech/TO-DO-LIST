package com.todo.todo_list.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.todo.todo_list.dto.TodoRequest;
import com.todo.todo_list.dto.TodoResponse;
import com.todo.todo_list.service.TodoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/todos")
@CrossOrigin("*")
public class TodoController {

    @Autowired
    private TodoService todoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse createTodo(@RequestParam int userId, @Valid @RequestBody TodoRequest request) {
        return todoService.createTodo(userId, request);
    }

    @GetMapping
    public List<TodoResponse> getAllTodos(@RequestParam int userId) {
        return todoService.getAllTodos(userId);
    }

    @GetMapping("/{id}")
    public TodoResponse getTodoById(@PathVariable int id) {
        return todoService.getTodoById(id);
    }

    @PutMapping("/{id}")
    public TodoResponse updateTodo(@PathVariable int id, @Valid @RequestBody TodoRequest request) {
        return todoService.updateTodo(id, request);
    }

    @PatchMapping("/{id}/complete")
    public TodoResponse markComplete(@PathVariable int id) {
        return todoService.markComplete(id);
    }

    @DeleteMapping("/{id}")
    public void deleteTodo(@PathVariable int id) {
        todoService.deleteTodo(id);
    }

    @GetMapping("/pending")
    public List<TodoResponse> getPendingTodos(@RequestParam int userId) {
        return todoService.getPendingTodos(userId);
    }

    @GetMapping("/completed")
    public List<TodoResponse> getCompletedTodos(@RequestParam int userId) {
        return todoService.getCompletedTodos(userId);
    }

    @GetMapping("/upcoming")
    public List<TodoResponse> getUpcomingTodos(@RequestParam int userId) {
        return todoService.getUpcomingTodos(userId);
    }

    @GetMapping("/deleted")
    public List<TodoResponse> getDeletedTodos(@RequestParam int userId) {
        return todoService.getDeletedTodos(userId);
    }
}
