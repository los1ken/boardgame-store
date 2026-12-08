package com.ua.boardgamestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.boardgamestore.AbstractIntegrationTest;
import com.ua.boardgamestore.repository.BoardGameRepository;
import com.ua.boardgamestore.repository.mongo.ReviewRepository;
import com.ua.boardgamestore.web.dto.BoardGameRequest;
import com.ua.boardgamestore.web.dto.ReviewReplyRequest;
import com.ua.boardgamestore.web.dto.ReviewRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReviewApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BoardGameRepository boardGameRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @BeforeEach
    void clearState() {
        boardGameRepository.deleteAll();
        reviewRepository.deleteAll();
    }

    private long givenGame(String title) throws Exception {
        BoardGameRequest request = new BoardGameRequest(
                title, "Видавець", new BigDecimal("999.00"),
                2, 4, 60, new BigDecimal("2.00"), "/images/test.jpg",
                "Опис тестової гри", "Стратегія");
        String body = mockMvc.perform(post("/api/board-games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private String givenReview(long gameId, String author, int rating) throws Exception {
        String body = mockMvc.perform(post("/api/board-games/" + gameId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReviewRequest(author, rating, "Текст відгуку"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asText();
    }

    private void givenReply(String reviewId, String author) throws Exception {
        mockMvc.perform(post("/api/reviews/" + reviewId + "/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReviewReplyRequest(author, "Текст відповіді"))))
                .andExpect(status().isCreated());
    }

    @Test
    void reviews_areStoredInMongoAndReturnedNewestFirst() throws Exception {
        long gameId = givenGame("Catan");

        givenReview(gameId, "Перший", 4);
        Thread.sleep(10);
        givenReview(gameId, "Другий", 5);

        mockMvc.perform(get("/api/board-games/" + gameId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].author").value("Другий"))
                .andExpect(jsonPath("$[1].author").value("Перший"))
                .andExpect(jsonPath("$[0].gameId").value((int) gameId));
    }

    @Test
    void reviews_areIsolatedPerGame() throws Exception {
        long first = givenGame("Catan");
        long second = givenGame("Azul");
        givenReview(first, "Гравець", 5);

        mockMvc.perform(get("/api/board-games/" + second + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deleteReview_removesDocumentAndSecondDeleteReturns404() throws Exception {
        long gameId = givenGame("Catan");
        String reviewId = givenReview(gameId, "Гравець", 5);

        mockMvc.perform(delete("/api/reviews/" + reviewId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/board-games/" + gameId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(delete("/api/reviews/" + reviewId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createReview_missingGame_returns404() throws Exception {
        mockMvc.perform(post("/api/board-games/9999/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReviewRequest("Гравець", 5, "Текст"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createReview_invalidRating_returns400() throws Exception {
        long gameId = givenGame("Catan");

        mockMvc.perform(post("/api/board-games/" + gameId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReviewRequest("Гравець", 9, "Текст"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void addReply_isStoredAsNestedDocumentInsideReview() throws Exception {
        long gameId = givenGame("Catan");
        String reviewId = givenReview(gameId, "Олена", 5);

        mockMvc.perform(post("/api/reviews/" + reviewId + "/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReviewReplyRequest("Іван", "Погоджуюсь"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(reviewId))
                .andExpect(jsonPath("$.replies.length()").value(1))
                .andExpect(jsonPath("$.replies[0].author").value("Іван"))
                .andExpect(jsonPath("$.replies[0].text").value("Погоджуюсь"));

        mockMvc.perform(get("/api/board-games/" + gameId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].replies[0].author").value("Іван"));
    }

    @Test
    void findByReplyAuthor_returnsOnlyReviewsWithSuchReply() throws Exception {
        long firstGame = givenGame("Catan");
        long secondGame = givenGame("Azul");
        String firstReview = givenReview(firstGame, "Олена", 5);
        String secondReview = givenReview(secondGame, "Богдан", 4);
        givenReply(firstReview, "Ivan");
        givenReply(secondReview, "Maria");

        mockMvc.perform(get("/api/reviews/by-reply-author").param("author", "ivan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(firstReview));
    }

    @Test
    void addReply_missingReview_returns404() throws Exception {
        mockMvc.perform(post("/api/reviews/does-not-exist/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReviewReplyRequest("Іван", "Текст"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void addReply_blankAuthor_returns400() throws Exception {
        long gameId = givenGame("Catan");
        String reviewId = givenReview(gameId, "Олена", 5);

        mockMvc.perform(post("/api/reviews/" + reviewId + "/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReviewReplyRequest(" ", "Текст"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }
}
