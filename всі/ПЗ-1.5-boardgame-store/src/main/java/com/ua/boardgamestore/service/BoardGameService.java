package com.ua.boardgamestore.service;

import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import com.ua.boardgamestore.web.dto.BoardGameRequest;

import java.util.List;

public interface BoardGameService {
    List<BoardGameCardDto> findAll(String genre);

    BoardGameDetailDto findById(Long id);

    BoardGameDetailDto create(BoardGameRequest request);

    BoardGameDetailDto update(Long id, BoardGameRequest request);

    void delete(Long id);
}
