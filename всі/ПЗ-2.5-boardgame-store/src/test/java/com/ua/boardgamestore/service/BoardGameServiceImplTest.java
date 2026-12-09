package com.ua.boardgamestore.service;

import com.ua.boardgamestore.domain.BoardGame;
import com.ua.boardgamestore.exception.BoardGameNotFoundException;
import com.ua.boardgamestore.repository.BoardGameRepository;
import com.ua.boardgamestore.service.mapper.BoardGameMapper;
import com.ua.boardgamestore.web.dto.BoardGameDetailDto;
import com.ua.boardgamestore.web.dto.BoardGameRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BoardGameServiceImplTest {

    private final BoardGameRepository repository = mock(BoardGameRepository.class);
    private final BoardGameMapper mapper = new BoardGameMapper();
    private final BoardGameService service = new BoardGameServiceImpl(repository, mapper);

    @Test
    void findById_returnsDetail() {
        when(repository.findById(1L)).thenReturn(Optional.of(game()));

        BoardGameDetailDto dto = service.findById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("Catan");
        assertThat(dto.genre()).isEqualTo("Стратегія");
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(BoardGameNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void findAll_withGenre_usesFilteredRepository() {
        when(repository.findByGenre("Стратегія")).thenReturn(List.of(game()));

        assertThat(service.findAll("Стратегія")).hasSize(1);
        verify(repository).findByGenre("Стратегія");
        verify(repository, never()).findAll();
    }

    @Test
    void findAll_withBlankGenre_usesAllGames() {
        when(repository.findAll()).thenReturn(List.of(game()));

        assertThat(service.findAll(" ")).hasSize(1);
        verify(repository).findAll();
        verify(repository, never()).findByGenre(any());
    }

    @Test
    void create_assignsIdThroughRepository() {
        when(repository.save(any(BoardGame.class))).thenAnswer(invocation -> {
            BoardGame saved = invocation.getArgument(0);
            saved.setId(6L);
            return saved;
        });

        BoardGameDetailDto dto = service.create(request());

        assertThat(dto.id()).isEqualTo(6L);
        assertThat(dto.title()).isEqualTo("Нова гра");
        ArgumentCaptor<BoardGame> captor = ArgumentCaptor.forClass(BoardGame.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPublisher()).isEqualTo("Видавець");
    }

    @Test
    void update_replacesExistingGame() {
        when(repository.findById(1L)).thenReturn(Optional.of(game()));
        when(repository.save(any(BoardGame.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BoardGameDetailDto dto = service.update(1L, request());

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("Нова гра");
        ArgumentCaptor<BoardGame> captor = ArgumentCaptor.forClass(BoardGame.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
    }

    @Test
    void update_throwsWhenMissing() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, request()))
                .isInstanceOf(BoardGameNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_existingGame() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_throwsWhenMissing() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(BoardGameNotFoundException.class);
    }

    private BoardGame game() {
        return new BoardGame(1L, "Catan", "Kosmos", new BigDecimal("1899.00"),
                3, 4, 75, new BigDecimal("2.30"), "/images/catan.jpg",
                "Класична стратегія колонізації острова.", "Стратегія");
    }

    private BoardGameRequest request() {
        return new BoardGameRequest("Нова гра", "Видавець", new BigDecimal("999.00"),
                2, 4, 30, new BigDecimal("1.50"), "/images/new.jpg",
                "Опис нової гри", "Дедукція");
    }
}
