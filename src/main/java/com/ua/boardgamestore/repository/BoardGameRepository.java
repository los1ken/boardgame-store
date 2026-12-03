package com.ua.boardgamestore.repository;

import com.ua.boardgamestore.domain.BoardGame;

import java.util.List;
import java.util.Optional;

public interface BoardGameRepository {
    List<BoardGame> findAll();

    List<BoardGame> findByGenre(String genre);

    Optional<BoardGame> findById(Long id);

    BoardGame save(BoardGame boardGame);

    boolean deleteById(Long id);

    void deleteAll();
}
