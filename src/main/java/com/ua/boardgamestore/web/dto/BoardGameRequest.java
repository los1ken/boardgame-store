package com.ua.boardgamestore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BoardGameRequest(
        @NotBlank(message = "назва обов'язкова") String title,
        @NotBlank(message = "видавець обов'язковий") String publisher,
        @NotNull(message = "ціна обов'язкова") @Positive(message = "ціна має бути додатною") BigDecimal price,
        @NotNull(message = "мінімальна кількість гравців обов'язкова") @Positive(message = "мінімальна кількість гравців має бути додатною") Integer minPlayers,
        @NotNull(message = "максимальна кількість гравців обов'язкова") @Positive(message = "максимальна кількість гравців має бути додатною") Integer maxPlayers,
        @NotNull(message = "тривалість обов'язкова") @Positive(message = "тривалість має бути додатною") Integer playingMinutes,
        @NotNull(message = "складність обов'язкова") @Positive(message = "складність має бути додатною") BigDecimal complexity,
        @NotBlank(message = "зображення обов'язкове") String imageUrl,
        @NotBlank(message = "опис обов'язковий") String description,
        @NotBlank(message = "жанр обов'язковий") String genre
) {
}
