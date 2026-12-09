package com.ua.boardgamestore.service.mapper;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import com.ua.boardgamestore.web.dto.BoardGameRequest;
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

    public BoardGame toDomain(BoardGameRequest request) {
        BoardGame game = new BoardGame();
        game.setTitle(request.title());
        game.setPublisher(request.publisher());
        game.setPrice(request.price());
        game.setMinPlayers(request.minPlayers());
        game.setMaxPlayers(request.maxPlayers());
        game.setPlayingMinutes(request.playingMinutes());
        game.setComplexity(request.complexity());
        game.setImageUrl(request.imageUrl());
        game.setDescription(request.description());
        game.setGenre(request.genre());
        return game;
    }
}
