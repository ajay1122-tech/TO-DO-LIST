package com.todo.todo_list.service;

import java.util.List;

import com.todo.todo_list.dto.ShortUrlRequest;
import com.todo.todo_list.dto.ShortUrlResponse;

public interface ShortUrlService {

    ShortUrlResponse createShortUrl(int userId, ShortUrlRequest request);

    List<ShortUrlResponse> getUserShortUrls(int userId);

    void deleteShortUrl(int id);

    String redirect(String code);

}
