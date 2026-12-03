package com.ua.boardgamestore.repository.jpa;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.repository.BoardGameRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaBoardGameRepositoryAdapter implements BoardGameRepository {

    private final BoardGameJpaRepository jpa;

    public JpaBoardGameRepositoryAdapter(BoardGameJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<BoardGame> findAll() {
        return jpa.findAll();
    }

    @Override
    public List<BoardGame> findByGenre(String genre) {
        return jpa.findByGenreIgnoreCase(genre);
    }

    @Override
    public Optional<BoardGame> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public BoardGame save(BoardGame boardGame) {
        return jpa.save(boardGame);
    }

    @Override
    public boolean deleteById(Long id) {
        if (jpa.existsById(id)) {
            jpa.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public void deleteAll() {
        jpa.deleteAll();
    }
}
