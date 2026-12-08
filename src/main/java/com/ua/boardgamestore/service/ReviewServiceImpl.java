package com.ua.boardgamestore.service;

import com.ua.boardgamestore.domain.Review;
import com.ua.boardgamestore.domain.ReviewReply;
import com.ua.boardgamestore.exception.BoardGameNotFoundException;
import com.ua.boardgamestore.exception.ReviewNotFoundException;
import com.ua.boardgamestore.repository.BoardGameRepository;
import com.ua.boardgamestore.repository.mongo.ReviewRepository;
import com.ua.boardgamestore.web.dto.ReviewDto;
import com.ua.boardgamestore.web.dto.ReviewReplyDto;
import com.ua.boardgamestore.web.dto.ReviewReplyRequest;
import com.ua.boardgamestore.web.dto.ReviewRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BoardGameRepository boardGameRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository, BoardGameRepository boardGameRepository) {
        this.reviewRepository = reviewRepository;
        this.boardGameRepository = boardGameRepository;
    }

    @Override
    public List<ReviewDto> findByGameId(Long gameId) {
        requireGame(gameId);
        return reviewRepository.findByGameIdOrderByCreatedAtDesc(gameId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public ReviewDto create(Long gameId, ReviewRequest request) {
        requireGame(gameId);
        Review review = new Review(gameId, request.author(), request.rating(), request.text(), Instant.now());
        return toDto(reviewRepository.save(review));
    }

    @Override
    public ReviewDto addReply(String reviewId, ReviewReplyRequest request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        review.addReply(new ReviewReply(request.author(), request.text(), Instant.now()));
        return toDto(reviewRepository.save(review));
    }

    @Override
    public List<ReviewDto> findByReplyAuthor(String author) {
        return reviewRepository.findByRepliesAuthorIgnoreCase(author).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public void delete(String reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new ReviewNotFoundException(reviewId);
        }
        reviewRepository.deleteById(reviewId);
    }

    private void requireGame(Long gameId) {
        if (boardGameRepository.findById(gameId).isEmpty()) {
            throw new BoardGameNotFoundException(gameId);
        }
    }

    private ReviewDto toDto(Review review) {
        List<ReviewReplyDto> replies = review.getReplies().stream()
                .map(reply -> new ReviewReplyDto(reply.getAuthor(), reply.getText(), reply.getCreatedAt()))
                .toList();
        return new ReviewDto(review.getId(), review.getGameId(), review.getAuthor(),
                review.getRating(), review.getText(), review.getCreatedAt(), replies);
    }
}
