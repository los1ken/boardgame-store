package com.ua.boardgamestore.repository.jpa;

import com.ua.boardgamestore.domain.BoardGame;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BoardGameJpaRepository extends JpaRepository<BoardGame, Long> {

    List<BoardGame> findByGenreIgnoreCase(String genre);

    @Query(value = """
            select b from BoardGame b
            where (:genrePattern is null or lower(b.genre) like cast(:genrePattern as string))
            """,
            countQuery = """
            select count(b) from BoardGame b
            where (:genrePattern is null or lower(b.genre) like cast(:genrePattern as string))
            """)
    Page<BoardGame> searchPage(@Param("genrePattern") String genrePattern, Pageable pageable);

    @Query(value = """
            select * from board_games
            where search_vector @@ plainto_tsquery('simple', :q)
            order by ts_rank(search_vector, plainto_tsquery('simple', :q)) desc, id
            """, nativeQuery = true)
    List<BoardGame> searchFullText(@Param("q") String query);

    @Query(value = """
            select id, title, publisher, price, min_players, max_players, image_url
            from board_games_discounted
            order by price
            """, nativeQuery = true)
    List<Object[]> findDiscounted();

    @Query(value = "select count(*) from board_games_discounted", nativeQuery = true)
    long countDiscounted();

    @Query(value = """
            select id, title, publisher, price, min_players, max_players, image_url
            from board_games_discounted
            """,
            countQuery = "select count(*) from board_games_discounted",
            nativeQuery = true)
    Page<Object[]> findDiscountedPage(Pageable pageable);

    @Query(value = "select count_board_games_by_genre(:genre)", nativeQuery = true)
    long countByGenreFunction(@Param("genre") String genre);
}
