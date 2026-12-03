package com.ua.boardgamestore.repository;

import com.ua.boardgamestore.domain.BoardGame;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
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
