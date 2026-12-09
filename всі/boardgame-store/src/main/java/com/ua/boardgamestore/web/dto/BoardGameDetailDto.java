package com.ua.boardgamestore.web.dto;

import java.math.BigDecimal;

public record BoardGameDetailDto(Long id, String title, String publisher, BigDecimal price,
                                 Integer minPlayers, Integer maxPlayers, Integer playingMinutes,
                                 BigDecimal complexity, String imageUrl, String description, String genre) {
}
