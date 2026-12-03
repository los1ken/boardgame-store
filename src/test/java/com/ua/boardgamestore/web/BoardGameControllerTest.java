package com.ua.boardgamestore.web;

import com.ua.boardgamestore.exception.BoardGameNotFoundException;
import com.ua.boardgamestore.service.BoardGameService;
import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import com.ua.boardgamestore.web.dto.BoardGameRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BoardGameController.class)
class BoardGameControllerTest {

    private static final String VALID_JSON = """
            {
              "title": "Мафія",
              "publisher": "Мафа",
              "price": 999.00,
              "minPlayers": 2,
              "maxPlayers": 4,
              "playingMinutes": 30,
              "complexity": 1.50,
              "imageUrl": "/images/mafia.jpg",
              "description": "Гра на дедукцію",
              "genre": "Дедукція"
            }
            """;

    private static final String INVALID_JSON = """
            {
              "title": "",
              "publisher": "Мафа",
              "price": -10.00,
              "minPlayers": 2,
              "maxPlayers": 4,
              "playingMinutes": 30,
              "complexity": 1.50,
              "imageUrl": "/images/mafia.jpg",
              "description": "Гра на дедукцію",
              "genre": "Дедукція"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BoardGameService boardGameService;

    @Test
    void list_returnsCards() throws Exception {
        when(boardGameService.findAll(null)).thenReturn(List.of(card()));

        mockMvc.perform(get("/api/board-games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Catan"))
                .andExpect(jsonPath("$[0].imageUrl").value("/images/catan.jpg"));
    }

    @Test
    void list_withGenre_passesFilterToService() throws Exception {
        when(boardGameService.findAll("Стратегія")).thenReturn(List.of(card()));

        mockMvc.perform(get("/api/board-games").param("genre", "Стратегія"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].genre").doesNotExist())
                .andExpect(jsonPath("$[0].title").value("Catan"));
        verify(boardGameService).findAll("Стратегія");
    }

    @Test
    void getOne_returnsDetail() throws Exception {
        when(boardGameService.findById(1L)).thenReturn(detail(1L, "Catan"));

        mockMvc.perform(get("/api/board-games/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Catan"))
                .andExpect(jsonPath("$.genre").value("Стратегія"));
    }

    @Test
    void getOne_missing_returnsStructured404() throws Exception {
        when(boardGameService.findById(999L)).thenThrow(new BoardGameNotFoundException(999L));

        mockMvc.perform(get("/api/board-games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Настільну гру з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void create_valid_returns201() throws Exception {
        when(boardGameService.create(any(BoardGameRequest.class))).thenReturn(detail(6L, "Мафія"));

        mockMvc.perform(post("/api/board-games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.title").value("Мафія"));
    }

    @Test
    void create_invalid_returnsStructured400() throws Exception {
        mockMvc.perform(post("/api/board-games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVALID_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Помилка валідації"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isNotEmpty());
        verify(boardGameService, never()).create(any());
    }

    @Test
    void update_valid_returns200() throws Exception {
        when(boardGameService.update(any(), any(BoardGameRequest.class))).thenReturn(detail(1L, "Мафія"));

        mockMvc.perform(put("/api/board-games/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Мафія"))
                .andExpect(jsonPath("$.genre").value("Стратегія"));
    }

    @Test
    void update_missing_returnsStructured404() throws Exception {
        when(boardGameService.update(any(), any(BoardGameRequest.class)))
                .thenThrow(new BoardGameNotFoundException(999L));

        mockMvc.perform(put("/api/board-games/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void delete_existing_returns204() throws Exception {
        mockMvc.perform(delete("/api/board-games/1"))
                .andExpect(status().isNoContent());
        verify(boardGameService).delete(1L);
    }

    @Test
    void delete_missing_returnsStructured404() throws Exception {
        doThrow(new BoardGameNotFoundException(999L)).when(boardGameService).delete(999L);

        mockMvc.perform(delete("/api/board-games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    private BoardGameCardDto card() {
        return new BoardGameCardDto(1L, "Catan", "Kosmos", new BigDecimal("1899.00"),
                3, 4, "/images/catan.jpg");
    }

    private BoardGameDetailDto detail(Long id, String title) {
        return new BoardGameDetailDto(id, title, "Kosmos", new BigDecimal("1899.00"),
                3, 4, 75, new BigDecimal("2.30"), "/images/catan.jpg",
                "Класична стратегія колонізації острова.", "Стратегія");
    }
}
