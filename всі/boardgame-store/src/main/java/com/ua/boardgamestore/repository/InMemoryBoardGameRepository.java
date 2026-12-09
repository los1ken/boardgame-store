package com.ua.boardgamestore.repository;

import com.ua.boardgamestore.domain.BoardGame;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryBoardGameRepository implements BoardGameRepository {

    private final Map<Long, BoardGame> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<BoardGame> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<BoardGame> findByGenre(String genre) {
        return storage.values().stream()
                .filter(game -> genre.equalsIgnoreCase(game.getGenre()))
                .toList();
    }

    @Override
    public Page<BoardGame> searchPage(String genre, Pageable pageable) {
        List<BoardGame> filtered = storage.values().stream()
                .filter(game -> genre == null || genre.isBlank()
                        || game.getGenre().toLowerCase().contains(genre.trim().toLowerCase()))
                .sorted(Comparator.comparing(BoardGame::getId))
                .toList();
        return toPage(filtered, pageable);
    }

    @Override
    public List<BoardGame> searchFullText(String query) {
        List<String> words = java.util.Arrays.stream(query.toLowerCase().split("\\s+"))
                .filter(word -> !word.isBlank())
                .toList();
        return storage.values().stream()
                .filter(game -> words.stream().allMatch(word ->
                        (game.getTitle() + " " + game.getDescription()).toLowerCase().contains(word)))
                .sorted(Comparator.comparing(BoardGame::getId))
                .toList();
    }

    @Override
    public List<DiscountedRow> findDiscounted() {
        return discounted().stream()
                .map(game -> new DiscountedRow(game.getId(), game.getTitle(), game.getPublisher(),
                        game.getPrice(), game.getMinPlayers(), game.getMaxPlayers(), game.getImageUrl()))
                .toList();
    }

    @Override
    public Page<DiscountedRow> findDiscountedPage(Pageable pageable) {
        List<DiscountedRow> rows = findDiscounted();
        int start = (int) Math.min(pageable.getOffset(), rows.size());
        int end = Math.min(start + pageable.getPageSize(), rows.size());
        return new PageImpl<>(rows.subList(start, end), pageable, rows.size());
    }

    @Override
    public long countByGenreFunction(String genre) {
        return storage.values().stream()
                .filter(game -> game.getGenre().equalsIgnoreCase(genre))
                .count();
    }

    private List<BoardGame> discounted() {
        BigDecimal threshold = new BigDecimal("1500");
        return storage.values().stream()
                .filter(game -> game.getPrice().compareTo(threshold) < 0)
                .sorted(Comparator.comparing(BoardGame::getPrice))
                .toList();
    }

    private Page<BoardGame> toPage(List<BoardGame> items, Pageable pageable) {
        int start = (int) Math.min(pageable.getOffset(), items.size());
        int end = Math.min(start + pageable.getPageSize(), items.size());
        return new PageImpl<>(items.subList(start, end), pageable, items.size());
    }

    @Override
    public Optional<BoardGame> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public BoardGame save(BoardGame boardGame) {
        if (boardGame.getId() == null) {
            boardGame.setId(sequence.incrementAndGet());
        }
        storage.put(boardGame.getId(), boardGame);
        return boardGame;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        storage.clear();
        sequence.set(0);
    }
}
