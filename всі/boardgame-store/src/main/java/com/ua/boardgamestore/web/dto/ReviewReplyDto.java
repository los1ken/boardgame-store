package com.ua.boardgamestore.web.dto;

import java.time.Instant;

public record ReviewReplyDto(
        String author,
        String text,
        Instant createdAt
) {
}
