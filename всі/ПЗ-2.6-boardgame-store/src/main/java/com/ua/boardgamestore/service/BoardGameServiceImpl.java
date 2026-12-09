package com.ua.boardgamestore.service;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.exception.BoardGameNotFoundException;
import com.ua.boardgamestore.repository.BoardGameRepository;
import com.ua.boardgamestore.service.mapper.BoardGameMapper;
import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import com.ua.boardgamestore.web.dto.BoardGameRequest;
import com.ua.boardgamestore.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BoardGameServiceImpl implements BoardGameService {

    private final BoardGameRepository repository;
    private final BoardGameMapper mapper;

    public BoardGameServiceImpl(BoardGameRepository repository, BoardGameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<BoardGameCardDto> findAll(String genre) {
        List<BoardGame> games = (genre == null || genre.isBlank())
                ? repository.findAll()
                : repository.findByGenre(genre);
        return games.stream().map(mapper::toCard).toList();
    }

    @Override
    public PageDto<BoardGameCardDto> findPage(String genre, Pageable pageable) {
        Page<BoardGameCardDto> page = repository.searchPage(genre, pageable).map(mapper::toCard);
        return PageDto.from(page);
    }

    @Override
    public List<BoardGameCardDto> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return repository.searchFullText(query).stream()
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public List<BoardGameCardDto> findDiscounted() {
        return repository.findDiscounted().stream()
                .map(this::toCard)
                .toList();
    }

    @Override
    public PageDto<BoardGameCardDto> findDiscountedPage(Pageable pageable) {
        return PageDto.from(repository.findDiscountedPage(pageable).map(this::toCard));
    }

    @Override
    public long countByGenre(String genre) {
        return repository.countByGenreFunction(genre);
    }

    private BoardGameCardDto toCard(BoardGameRepository.DiscountedRow row) {
        return new BoardGameCardDto(row.id(), row.title(), row.publisher(), row.price(),
                row.minPlayers(), row.maxPlayers(), row.imageUrl());
    }

    @Override
    public BoardGameDetailDto findById(Long id) {
        BoardGame boardGame = repository.findById(id)
                .orElseThrow(() -> new BoardGameNotFoundException(id));
        return mapper.toDetail(boardGame);
    }

    @Override
    @Transactional
    public BoardGameDetailDto create(BoardGameRequest request) {
        BoardGame boardGame = mapper.toDomain(request);
        boardGame.setId(null);
        return mapper.toDetail(repository.save(boardGame));
    }

    @Override
    @Transactional
    public BoardGameDetailDto update(Long id, BoardGameRequest request) {
        repository.findById(id).orElseThrow(() -> new BoardGameNotFoundException(id));
        BoardGame boardGame = mapper.toDomain(request);
        boardGame.setId(id);
        return mapper.toDetail(repository.save(boardGame));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new BoardGameNotFoundException(id);
        }
    }
}
