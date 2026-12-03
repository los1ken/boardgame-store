package com.ua.boardgamestore.repository.jpa;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.repository.BoardGameRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    public Page<BoardGame> searchPage(String genre, Pageable pageable) {
        String pattern = (genre == null || genre.isBlank()) ? null : "%" + genre.trim().toLowerCase() + "%";
        return jpa.searchPage(pattern, pageable);
    }

    @Override
    public List<BoardGame> searchFullText(String query) {
        return jpa.searchFullText(query);
    }

    @Override
    public List<DiscountedRow> findDiscounted() {
        return jpa.findDiscounted().stream().map(JpaBoardGameRepositoryAdapter::toRow).toList();
    }

    @Override
    public Page<DiscountedRow> findDiscountedPage(Pageable pageable) {
        return jpa.findDiscountedPage(pageable).map(JpaBoardGameRepositoryAdapter::toRow);
    }

    @Override
    public long countByGenreFunction(String genre) {
        return jpa.countByGenreFunction(genre);
    }

    private static DiscountedRow toRow(Object[] row) {
        return new DiscountedRow(
                ((Number) row[0]).longValue(),
                (String) row[1],
                (String) row[2],
                new java.math.BigDecimal(row[3].toString()),
                ((Number) row[4]).intValue(),
                ((Number) row[5]).intValue(),
                (String) row[6]
        );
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
