package com.ua.boardgamestore.service.mapper;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import org.springframework.stereotype.Component;

@Component
public class BoardGameMapper {

    public BoardGameCardDto toCard(BoardGame game) {
        return new BoardGameCardDto(game.getId(), game.getTitle(), game.getPublisher(), game.getPrice(),
                game.getMinPlayers(), game.getMaxPlayers(), game.getImageUrl());
    }

    public BoardGameDetailDto toDetail(BoardGame game) {
        return new BoardGameDetailDto(game.getId(), game.getTitle(), game.getPublisher(), game.getPrice(),
                game.getMinPlayers(), game.getMaxPlayers(), game.getPlayingMinutes(), game.getComplexity(),
                game.getImageUrl(), game.getDescription(), game.getGenre());
    }
}
