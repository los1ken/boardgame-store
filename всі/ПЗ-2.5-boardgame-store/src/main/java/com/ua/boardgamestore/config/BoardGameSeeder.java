package com.ua.boardgamestore.config;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.repository.BoardGameRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BoardGameSeeder implements ApplicationRunner {

    private final BoardGameRepository repository;

    public BoardGameSeeder(BoardGameRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }
        repository.save(new BoardGame(null, "Catan", "Kosmos", new BigDecimal("1899.00"),
                3, 4, 75, new BigDecimal("2.30"), "/images/catan.jpg",
                "Класична стратегія колонізації острова з торгівлею ресурсами.", "Стратегія"));
        repository.save(new BoardGame(null, "Ticket to Ride", "Days of Wonder", new BigDecimal("1699.00"),
                2, 5, 60, new BigDecimal("1.90"), "/images/ticket-to-ride.jpg",
                "Гра про залізничні подорожі Європою та виконання маршрутних завдань.", "Подорожі"));
        repository.save(new BoardGame(null, "Azul", "Next Move Games", new BigDecimal("1499.00"),
                2, 4, 35, new BigDecimal("1.80"), "/images/azul.jpg",
                "Абстрактна гра, у якій гравці добирають плитки для оздоблення палацу.", "Абстрактна"));
        repository.save(new BoardGame(null, "Wingspan", "Stonemaier Games", new BigDecimal("2499.00"),
                1, 5, 70, new BigDecimal("2.40"), "/images/wingspan.jpg",
                "Гра про птахів, у якій потрібно будувати заповідник і розвивати парк.", "Птахівництво"));
        repository.save(new BoardGame(null, "Carcassonne", "Asmodee", new BigDecimal("1299.00"),
                2, 5, 45, new BigDecimal("1.70"), "/images/carcassonne.jpg",
                "Покладайте ландшафтні плитки, будуйте міста та контролюйте шляхи.", "Пазл"));
    }
}
