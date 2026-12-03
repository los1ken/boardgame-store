package com.ua.boardgamestore.service;

import com.ua.boardgamestore.web.dto.ReviewDto;
import com.ua.boardgamestore.web.dto.ReviewRequest;

import java.util.List;

public interface ReviewService {

    List<ReviewDto> findByGameId(Long gameId);

    ReviewDto create(Long gameId, ReviewRequest request);

    void delete(String reviewId);
}
