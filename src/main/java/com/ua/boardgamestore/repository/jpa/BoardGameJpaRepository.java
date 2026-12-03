package com.ua.boardgamestore.repository.jpa;

import com.ua.boardgamestore.domain.BoardGame;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoardGameJpaRepository extends JpaRepository<BoardGame, Long> {

    List<BoardGame> findByGenreIgnoreCase(String genre);
}
