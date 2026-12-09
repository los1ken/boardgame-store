package com.ua.boardgamestore.repository;

import com.ua.boardgamestore.AbstractIntegrationTest;
import com.ua.boardgamestore.domain.BoardGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BoardGameRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private BoardGameRepository repository;

    @BeforeEach
    void clear() {
        repository.deleteAll();
    }

    private BoardGame game(String title, String genre, String price) {
        return new BoardGame(null, title, "Видавець", new BigDecimal(price),
                2, 4, 60, new BigDecimal("2.00"), "/images/" + title + ".jpg",
                "Опис " + title, genre);
    }

    @Test
    void searchPage_filtersAndPaginatesInDatabase() {
        repository.save(game("Catan", "Стратегія", "1899.00"));
        repository.save(game("Splendor", "Стратегія", "1599.00"));
        repository.save(game("Azul", "Абстрактна", "1499.00"));

        Page<BoardGame> firstPage = repository.searchPage(null,
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "title")));

        assertThat(firstPage.getTotalElements()).isEqualTo(3);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(firstPage.getContent().get(0).getTitle()).isEqualTo("Azul");
    }

    @Test
    void searchPage_twentyFiveRowsPageSizeTenHasThreePages() {
        for (int i = 1; i <= 25; i++) {
            repository.save(game("Гра " + i, i % 2 == 0 ? "Стратегія" : "Дедукція",
                    (100 + i) + ".00"));
        }

        Page<BoardGame> first = repository.searchPage(null,
                PageRequest.of(0, 10, Sort.by("title")));
        Page<BoardGame> second = repository.searchPage(null,
                PageRequest.of(1, 10, Sort.by("title")));
        Page<BoardGame> third = repository.searchPage(null,
                PageRequest.of(2, 10, Sort.by("title")));

        assertThat(first.getContent()).hasSize(10);
        assertThat(first.getTotalElements()).isEqualTo(25);
        assertThat(first.getTotalPages()).isEqualTo(3);
        assertThat(second.getContent()).hasSize(10);
        assertThat(third.getContent()).hasSize(5);
    }

    @Test
    void searchPage_filtersByGenreFragmentIgnoringCase() {
        repository.save(game("Catan", "Стратегія", "1899.00"));
        repository.save(game("Azul", "Абстрактна", "1499.00"));

        Page<BoardGame> page = repository.searchPage("страт", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("Catan");
    }

    @Test
    void searchFullText_matchesWholeWordsAndRequiresAllTerms() {
        repository.save(game("Catan", "Стратегія", "1899.00"));
        repository.save(game("Azul", "Абстрактна", "1499.00"));

        assertThat(repository.searchFullText("Catan"))
                .extracting(BoardGame::getTitle)
                .containsExactly("Catan");
        assertThat(repository.searchFullText("Cat")).isEmpty();
        assertThat(repository.searchFullText("Catan Azul")).isEmpty();
    }

    @Test
    void discountedView_returnsOnlyCheapGamesSortedByPrice() {
        repository.save(game("Catan", "Стратегія", "1899.00"));
        repository.save(game("Azul", "Абстрактна", "1499.00"));
        repository.save(game("Dobble", "Реакція", "499.00"));

        List<BoardGameRepository.DiscountedRow> rows = repository.findDiscounted();

        assertThat(rows).extracting(BoardGameRepository.DiscountedRow::title)
                .containsExactly("Dobble", "Azul");
    }

    @Test
    void discountedViewPage_returnsPageMetadata() {
        repository.save(game("Dobble", "Реакція", "499.00"));
        repository.save(game("Azul", "Абстрактна", "1499.00"));
        repository.save(game("Catan", "Стратегія", "1899.00"));

        Page<BoardGameRepository.DiscountedRow> page = repository.findDiscountedPage(
                PageRequest.of(0, 1, Sort.by("price")));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).title()).isEqualTo("Dobble");
    }

    @Test
    void countByGenreFunction_usesDatabaseFunction() {
        repository.save(game("Catan", "Стратегія", "1899.00"));
        repository.save(game("Splendor", "Стратегія", "1599.00"));
        repository.save(game("Azul", "Абстрактна", "1499.00"));

        assertThat(repository.countByGenreFunction("Стратегія")).isEqualTo(2);
        assertThat(repository.countByGenreFunction("Невідомий")).isZero();
    }
}
