package com.ua.boardgamestore.service;

import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;

import java.util.List;

public interface BoardGameService {
    List<BoardGameCardDto> findAll();

    BoardGameDetailDto findById(Long id);
}
