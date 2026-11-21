package com.ua.boardgamestore.domain;

import java.math.BigDecimal;

public class BoardGame {
    private Long id;
    private String title;
    private String publisher;
    private BigDecimal price;
    private Integer minPlayers;
    private Integer maxPlayers;
    private Integer playingMinutes;
    private BigDecimal complexity;
    private String imageUrl;
    private String description;
    private String genre;

    public BoardGame() {
    }

    public BoardGame(Long id, String title, String publisher, BigDecimal price,
                     Integer minPlayers, Integer maxPlayers, Integer playingMinutes,
                     BigDecimal complexity, String imageUrl, String description, String genre) {
        this.id = id;
        this.title = title;
        this.publisher = publisher;
        this.price = price;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.playingMinutes = playingMinutes;
        this.complexity = complexity;
        this.imageUrl = imageUrl;
        this.description = description;
        this.genre = genre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getMinPlayers() {
        return minPlayers;
    }

    public void setMinPlayers(Integer minPlayers) {
        this.minPlayers = minPlayers;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(Integer maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public Integer getPlayingMinutes() {
        return playingMinutes;
    }

    public void setPlayingMinutes(Integer playingMinutes) {
        this.playingMinutes = playingMinutes;
    }

    public BigDecimal getComplexity() {
        return complexity;
    }

    public void setComplexity(BigDecimal complexity) {
        this.complexity = complexity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }
}
