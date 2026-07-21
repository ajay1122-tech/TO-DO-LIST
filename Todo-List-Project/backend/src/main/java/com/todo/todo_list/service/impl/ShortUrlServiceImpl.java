package com.todo.todo_list.service.impl;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.todo.todo_list.dto.ShortUrlRequest;
import com.todo.todo_list.dto.ShortUrlResponse;
import com.todo.todo_list.entity.ShortUrl;
import com.todo.todo_list.exception.ResourceNotFoundException;
import com.todo.todo_list.repository.ShortUrlRepository;
import com.todo.todo_list.repository.UserRepository;
import com.todo.todo_list.service.ShortUrlService;

import com.todo.todo_list.util.SecurityUtil;

@Service
public class ShortUrlServiceImpl implements ShortUrlService {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;
    private static final String BASE_URL = "http://localhost:8080/s/";

    private final SecureRandom random = new SecureRandom();

    @Autowired
    private ShortUrlRepository shortUrlRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SecurityUtil securityUtil;

    @Override
    public ShortUrlResponse createShortUrl(int userId, ShortUrlRequest request) {
        securityUtil.verifyUserAccess(userId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        String code = generateUniqueCode();

        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setShortCode(code);
        shortUrl.setOriginalUrl(request.getOriginalUrl());
        shortUrl.setUserId(userId);
        shortUrl.setCreatedAt(LocalDateTime.now());
        shortUrl.setClickCount(0);

        ShortUrl saved = shortUrlRepository.save(shortUrl);
        return toResponse(saved);
    }

    @Override
    public List<ShortUrlResponse> getUserShortUrls(int userId) {
        securityUtil.verifyUserAccess(userId);
        return shortUrlRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public void deleteShortUrl(int id) {
        ShortUrl shortUrl = shortUrlRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found with id: " + id));
        securityUtil.verifyUserAccess(shortUrl.getUserId());
        shortUrlRepository.deleteById(id);
    }

    @Override
    public String redirect(String code) {
        ShortUrl shortUrl = shortUrlRepository.findByShortCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found for code: " + code));

        shortUrl.setClickCount(shortUrl.getClickCount() + 1);
        shortUrlRepository.save(shortUrl);

        return shortUrl.getOriginalUrl();
    }

    private String generateUniqueCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
            }
            code = sb.toString();
        } while (shortUrlRepository.existsByShortCode(code));
        return code;
    }

    private ShortUrlResponse toResponse(ShortUrl entity) {
        return new ShortUrlResponse(
                entity.getId(),
                entity.getShortCode(),
                BASE_URL + entity.getShortCode(),
                entity.getOriginalUrl(),
                entity.getClickCount(),
                entity.getCreatedAt());
    }
}
