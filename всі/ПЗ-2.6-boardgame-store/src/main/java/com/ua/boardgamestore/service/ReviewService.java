package com.ua.boardgamestore.service;

import com.ua.boardgamestore.web.dto.ReviewDto;
import com.ua.boardgamestore.web.dto.ReviewReplyRequest;
import com.ua.boardgamestore.web.dto.ReviewRequest;

import java.util.List;

public interface ReviewService {

    List<ReviewDto> findByGameId(Long gameId);

    ReviewDto create(Long gameId, ReviewRequest request);

    ReviewDto addReply(String reviewId, ReviewReplyRequest request);

    List<ReviewDto> findByReplyAuthor(String author);

    void delete(String reviewId);
}
