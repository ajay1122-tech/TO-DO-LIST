package com.todo.todo_list.controller;

import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.todo.todo_list.dto.ShortUrlRequest;
import com.todo.todo_list.dto.ShortUrlResponse;
import com.todo.todo_list.service.ShortUrlService;

import jakarta.validation.Valid;

@RestController
@CrossOrigin("*")
public class ShortUrlController {

    @Autowired
    private ShortUrlService shortUrlService;

    @PostMapping("/short-urls")
    @ResponseStatus(HttpStatus.CREATED)
    public ShortUrlResponse createShortUrl(@RequestParam int userId,
                                           @Valid @RequestBody ShortUrlRequest request) {
        return shortUrlService.createShortUrl(userId, request);
    }

    @GetMapping("/short-urls")
    public List<ShortUrlResponse> getUserShortUrls(@RequestParam int userId) {
        return shortUrlService.getUserShortUrls(userId);
    }

    @DeleteMapping("/short-urls/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteShortUrl(@PathVariable int id) {
        shortUrlService.deleteShortUrl(id);
    }

    @GetMapping("/s/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String originalUrl = shortUrlService.redirect(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }
}
