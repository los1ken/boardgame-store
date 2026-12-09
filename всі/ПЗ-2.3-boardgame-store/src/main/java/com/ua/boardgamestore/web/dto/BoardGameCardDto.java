package com.ua.boardgamestore.web.dto;

import java.math.BigDecimal;

public record BoardGameCardDto(Long id, String title, String publisher, BigDecimal price,
                               Integer minPlayers, Integer maxPlayers, String imageUrl) {
}
