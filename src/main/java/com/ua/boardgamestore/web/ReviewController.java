package com.ua.boardgamestore.web;

import com.ua.boardgamestore.service.ReviewService;
import com.ua.boardgamestore.web.dto.ReviewDto;
import com.ua.boardgamestore.web.dto.ReviewReplyRequest;
import com.ua.boardgamestore.web.dto.ReviewRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/board-games/{gameId}/reviews")
    public List<ReviewDto> list(@PathVariable Long gameId) {
        return reviewService.findByGameId(gameId);
    }

    @PostMapping("/board-games/{gameId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto create(@PathVariable Long gameId, @Valid @RequestBody ReviewRequest request) {
        return reviewService.create(gameId, request);
    }

    @PostMapping("/reviews/{reviewId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto addReply(@PathVariable String reviewId, @Valid @RequestBody ReviewReplyRequest request) {
        return reviewService.addReply(reviewId, request);
    }

    @GetMapping("/reviews/by-reply-author")
    public List<ReviewDto> byReplyAuthor(@RequestParam String author) {
        return reviewService.findByReplyAuthor(author);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable String reviewId) {
        reviewService.delete(reviewId);
        return ResponseEntity.noContent().build();
    }
}
