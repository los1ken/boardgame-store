package com.ua.boardgamestore.repository;

import com.ua.boardgamestore.domain.BoardGame;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BoardGameRepository {
    List<BoardGame> findAll();

    List<BoardGame> findByGenre(String genre);

    Page<BoardGame> searchPage(String genre, Pageable pageable);

    List<BoardGame> searchFullText(String query);

    List<DiscountedRow> findDiscounted();

    Page<DiscountedRow> findDiscountedPage(Pageable pageable);

    long countByGenreFunction(String genre);

    record DiscountedRow(Long id, String title, String publisher, BigDecimal price,
                         Integer minPlayers, Integer maxPlayers, String imageUrl) {
    }

    Optional<BoardGame> findById(Long id);

    BoardGame save(BoardGame boardGame);

    boolean deleteById(Long id);

    void deleteAll();
}
