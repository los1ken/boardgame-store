package com.ua.boardgamestore.domain;

import java.time.Instant;

/**
 * Вкладений документ відповіді на відгук. Живе масивом {@code replies} усередині
 * документа {@link Review} — без окремої колекції та JOIN (перевага документної моделі).
 */
public class ReviewReply {

    private String author;

    private String text;

    private Instant createdAt;

    public ReviewReply() {
    }

    public ReviewReply(String author, String text, Instant createdAt) {
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
