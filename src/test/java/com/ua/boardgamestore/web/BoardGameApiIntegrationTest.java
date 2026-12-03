package com.ua.boardgamestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.boardgamestore.AbstractIntegrationTest;
import com.ua.boardgamestore.repository.BoardGameRepository;
import com.ua.boardgamestore.web.dto.BoardGameRequest;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end інтеграційний тест усього застосунку з реальним PostgreSQL.
 * Кожен тест автономний: перед запуском сховище очищується, дані створюються через API.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BoardGameApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BoardGameRepository repository;

    @BeforeEach
    void clearState() {
        repository.deleteAll();
    }

    private long givenGame(String title, String genre, String price) throws Exception {
        BoardGameRequest request = new BoardGameRequest(
                title, "Тестовий видавець", new BigDecimal(price),
                2, 4, 60, new BigDecimal("2.00"), "/images/test.jpg",
                "Опис тестової гри", genre);
        String body = mockMvc.perform(post("/api/board-games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void getAll_returnsExactlyWhatTestCreated() throws Exception {
        givenGame("Гра A", "Стратегія", "100.00");
        givenGame("Гра B", "Дедукція", "200.00");

        mockMvc.perform(get("/api/board-games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void filter_byGenre_throughRealDb() throws Exception {
        givenGame("Catan", "Стратегія", "1899.00");
        givenGame("Azul", "Абстрактна", "1499.00");
        givenGame("Мафія", "Дедукція", "999.00");

        mockMvc.perform(get("/api/board-games").param("genre", "Стратегія"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Catan"));
    }

    @Test
    void searchEndpoint_usesFullTextWholeWords() throws Exception {
        givenGame("Catan", "Стратегія", "1899.00");
        givenGame("Azul", "Абстрактна", "1499.00");

        mockMvc.perform(get("/api/board-games/search").param("q", "Catan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Catan"));

        mockMvc.perform(get("/api/board-games/search").param("q", "Cat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/board-games/search").param("q", "Catan Azul"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void pageEndpoint_returnsPageMetadataAndSortsByPrice() throws Exception {
        givenGame("Дорога", "Стратегія", "3000.00");
        givenGame("Дешева", "Стратегія", "500.00");
        givenGame("Середня", "Стратегія", "1500.00");

        mockMvc.perform(get("/api/board-games/page")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "price")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Дешева"));
    }

    @Test
    void discountedEndpoint_returnsOnlyCheapGames() throws Exception {
        givenGame("Дорога", "Стратегія", "3000.00");
        givenGame("Дешева", "Стратегія", "500.00");

        mockMvc.perform(get("/api/board-games/discounted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Дешева"));

        mockMvc.perform(get("/api/board-games/count").param("genre", "Стратегія"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2));
    }

    @Test
    void getById_returnsGameWithDetails() throws Exception {
        long id = givenGame("Catan", "Стратегія", "1899.00");

        mockMvc.perform(get("/api/board-games/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.title").value("Catan"))
                .andExpect(jsonPath("$.genre").value("Стратегія"))
                .andExpect(jsonPath("$.minPlayers").value(2));
    }

    @Test
    void getById_missing_returns404WithErrorBody() throws Exception {
        mockMvc.perform(get("/api/board-games/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void createThenReadThenDelete_fullCycle() throws Exception {
        long id = givenGame("Мафія", "Дедукція", "999.00");

        mockMvc.perform(get("/api/board-games/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Мафія"));

        mockMvc.perform(delete("/api/board-games/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/board-games/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_changesPersistedGame() throws Exception {
        long id = givenGame("Стара назва", "Стратегія", "100.00");

        BoardGameRequest updated = new BoardGameRequest(
                "Нова назва", "Новий видавець", new BigDecimal("250.00"),
                3, 5, 90, new BigDecimal("2.50"), "/images/new.jpg",
                "Оновлений опис", "Дедукція");

        mockMvc.perform(put("/api/board-games/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Нова назва"))
                .andExpect(jsonPath("$.genre").value("Дедукція"));

        mockMvc.perform(get("/api/board-games/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Нова назва"));
    }

    @Test
    void create_invalid_returns400ThroughRealValidation() throws Exception {
        String invalidJson = """
                { "title": "", "publisher": "", "price": -5, "minPlayers": 0,
                  "maxPlayers": 0, "playingMinutes": 0, "complexity": 0,
                  "imageUrl": "", "description": "", "genre": "" }
                """;

        mockMvc.perform(post("/api/board-games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }
}
