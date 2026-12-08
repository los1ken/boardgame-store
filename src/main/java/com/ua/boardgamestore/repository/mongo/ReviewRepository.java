package com.ua.boardgamestore.repository.mongo;

import com.ua.boardgamestore.domain.Review;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ReviewRepository extends MongoRepository<Review, String> {

    List<Review> findByGameIdOrderByCreatedAtDesc(Long gameId);

    List<Review> findByRepliesAuthorIgnoreCase(String author);
}
