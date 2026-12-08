package com.ua.boardgamestore.repository;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.repository.jpa.BoardGameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тести запитів на рівні БД: @DataJpaTest проти реального PostgreSQL у Testcontainers.
 * Кожен тест відкочується, тому дані готує лише сам тест.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=validate")
class BoardGameJpaRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private BoardGameJpaRepository repository;

    @BeforeEach
    void clearSeededDataInsideTransaction() {
        repository.deleteAll();
        repository.flush();
    }

    private BoardGame game(String title, String genre, String price) {
        return new BoardGame(null, title, "Видавець", new BigDecimal(price),
                2, 4, 60, new BigDecimal("2.00"), "/images/test.jpg",
                "Опис " + title, genre);
    }

    @Test
    void page_returnsRequestedSizeAndTotalElements() {
        for (int i = 1; i <= 25; i++) {
            repository.save(game("Гра " + i, "Стратегія", "100.00"));
        }
        repository.flush();

        Page<BoardGame> page = repository.searchPage(null,
                PageRequest.of(0, 10, Sort.by("id")));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void filter_findsByGenreFragmentIgnoringCase() {
        repository.save(game("Catan", "Стратегія", "1899.00"));
        repository.save(game("Azul", "Абстрактна", "1499.00"));
        repository.flush();

        Page<BoardGame> page = repository.searchPage("%страт%", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("Catan");
    }

    @Test
    void search_findsByWord_notSubstring() {
        repository.save(game("Catan", "Стратегія", "1899.00"));
        repository.save(game("Azul", "Абстрактна", "1499.00"));
        repository.flush();

        assertThat(repository.searchFullText("Catan"))
                .extracting(BoardGame::getTitle)
                .containsExactly("Catan");
        assertThat(repository.searchFullText("Cat")).isEmpty();
    }

    @Test
    void search_ordersByRelevance_tsRank() {
        repository.save(new BoardGame(null, "Catan Catan", "Видавець", new BigDecimal("1899.00"),
                2, 4, 60, new BigDecimal("2.00"), "/images/test.jpg",
                "Catan Catan класика", "Стратегія"));
        repository.save(new BoardGame(null, "Azul", "Видавець", new BigDecimal("1499.00"),
                2, 4, 45, new BigDecimal("1.80"), "/images/test.jpg",
                "Опис Catan одного разу", "Абстрактна"));
        repository.flush();

        assertThat(repository.searchFullText("Catan"))
                .extracting(BoardGame::getTitle)
                .containsExactly("Catan Catan", "Azul");
    }
}
