package com.todo.todo_list.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.todo.todo_list.entity.ShortUrl;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Integer> {

    Optional<ShortUrl> findByShortCode(String shortCode);

    List<ShortUrl> findByUserId(int userId);

    boolean existsByShortCode(String shortCode);

}
