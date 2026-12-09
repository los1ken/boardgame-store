package com.ua.boardgamestore.exception;

public class ReviewNotFoundException extends RuntimeException {

    public ReviewNotFoundException(String id) {
        super("Відгук не знайдено: " + id);
    }
}
