package com.ua.boardgamestore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewReplyRequest(
        @NotBlank @Size(max = 100) String author,
        @NotBlank @Size(max = 2000) String text
) {
}
