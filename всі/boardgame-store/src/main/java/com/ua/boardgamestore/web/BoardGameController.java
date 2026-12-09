package com.ua.boardgamestore.web;

import com.ua.boardgamestore.service.BoardGameService;
import com.ua.boardgamestore.web.dto.BoardGameCardDto;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import com.ua.boardgamestore.web.dto.BoardGameRequest;
import com.ua.boardgamestore.web.dto.PageDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/board-games")
public class BoardGameController {

    private final BoardGameService boardGameService;

    public BoardGameController(BoardGameService boardGameService) {
        this.boardGameService = boardGameService;
    }

    @GetMapping
    public List<BoardGameCardDto> list(@RequestParam(required = false) String genre) {
        return boardGameService.findAll(genre);
    }

    @GetMapping("/search")
    public List<BoardGameCardDto> search(@RequestParam String q) {
        return boardGameService.search(q);
    }

    @GetMapping("/page")
    public PageDto<BoardGameCardDto> page(
            @RequestParam(required = false) String genre,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = pageable(page, size, sort, direction, "id");
        return boardGameService.findPage(genre, pageable);
    }

    @GetMapping("/discounted")
    public List<BoardGameCardDto> discounted() {
        return boardGameService.findDiscounted();
    }

    @GetMapping("/discounted/page")
    public PageDto<BoardGameCardDto> discountedPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "price") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = pageable(page, size, sort, direction, "price");
        return boardGameService.findDiscountedPage(pageable);
    }

    @GetMapping("/count")
    public Map<String, Object> countByGenre(@RequestParam String genre) {
        return Map.of("genre", genre, "count", boardGameService.countByGenre(genre));
    }

    @GetMapping("/{id}")
    public BoardGameDetailDto getOne(@PathVariable Long id) {
        return boardGameService.findById(id);
    }

    private static final Set<String> SORTABLE = Set.of(
            "id", "title", "publisher", "price", "minPlayers", "maxPlayers",
            "playingMinutes", "complexity", "genre");

    private static Pageable pageable(int page, int size, String sort, String direction, String fallbackSort) {
        String property = SORTABLE.contains(sort) ? sort : fallbackSort;
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(dir, property));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoardGameDetailDto create(@Valid @RequestBody BoardGameRequest request) {
        return boardGameService.create(request);
    }

    @PutMapping("/{id}")
    public BoardGameDetailDto update(@PathVariable Long id, @Valid @RequestBody BoardGameRequest request) {
        return boardGameService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boardGameService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
