package com.ua.boardgamestore.web.dto;

import java.math.BigDecimal;

public record BoardGameRequest(String title, String publisher, BigDecimal price,
                               Integer minPlayers, Integer maxPlayers, Integer playingMinutes,
                               BigDecimal complexity, String imageUrl, String description,
                               String genre) {
}
