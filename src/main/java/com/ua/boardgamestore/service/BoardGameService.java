package com.ua.boardgamestore.service;

import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import com.ua.boardgamestore.web.dto.BoardGameRequest;
import com.ua.boardgamestore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BoardGameService {
    List<BoardGameCardDto> findAll(String genre);

    PageDto<BoardGameCardDto> findPage(String genre, Pageable pageable);

    List<BoardGameCardDto> search(String query);

    List<BoardGameCardDto> findDiscounted();

    PageDto<BoardGameCardDto> findDiscountedPage(Pageable pageable);

    long countByGenre(String genre);

    BoardGameDetailDto findById(Long id);

    BoardGameDetailDto create(BoardGameRequest request);

    BoardGameDetailDto update(Long id, BoardGameRequest request);

    void delete(Long id);
}
