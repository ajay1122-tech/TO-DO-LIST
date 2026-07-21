package com.todo.todo_list.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.todo.todo_list.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    User findByEmailId(String emailId);

    boolean existsByEmailId(String emailId);

}
