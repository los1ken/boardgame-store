package com.ua.boardgamestore.exception;

public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long id) {
        super("Настільну гру з id=" + id + " не знайдено");
    }
}
