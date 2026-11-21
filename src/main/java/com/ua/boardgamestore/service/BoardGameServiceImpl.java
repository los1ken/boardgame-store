package com.ua.boardgamestore.service;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.exception.BoardGameNotFoundException;
import com.ua.boardgamestore.repository.BoardGameRepository;
import com.ua.boardgamestore.service.mapper.BoardGameMapper;
import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoardGameServiceImpl implements BoardGameService {

    private final BoardGameRepository repository;
    private final BoardGameMapper mapper;

    public BoardGameServiceImpl(BoardGameRepository repository, BoardGameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<BoardGameCardDto> findAll() {
        return repository.findAll().stream().map(mapper::toCard).toList();
    }

    @Override
    public BoardGameDetailDto findById(Long id) {
        BoardGame boardGame = repository.findById(id)
                .orElseThrow(() -> new BoardGameNotFoundException(id));
        return mapper.toDetail(boardGame);
    }
}
