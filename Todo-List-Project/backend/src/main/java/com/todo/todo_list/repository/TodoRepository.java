package com.todo.todo_list.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.todo.todo_list.entity.Todo;
import com.todo.todo_list.enums.TodoStatus;

public interface TodoRepository extends JpaRepository<Todo, Integer> {

    List<Todo> findByStatus(TodoStatus status);

    List<Todo> findByDeleted(boolean deleted);

    List<Todo> findByDueDateAfter(LocalDate date);

    List<Todo> findByDueDateBefore(LocalDate date);

    List<Todo> findByUserIdAndDeletedFalse(int userId);

    List<Todo> findByUserIdAndDeletedTrue(int userId);

    List<Todo> findByUserIdAndStatusAndDeletedFalse(int userId, TodoStatus status);

    List<Todo> findByUserIdAndDueDateAfterAndDeletedFalse(int userId, LocalDate date);

    // Admin count methods
    long countByStatusAndDeletedFalse(TodoStatus status);

    long countByDeletedTrue();

    long countByUserIdAndDeletedFalse(int userId);

    long countByUserIdAndStatusAndDeletedFalse(int userId, TodoStatus status);
}
