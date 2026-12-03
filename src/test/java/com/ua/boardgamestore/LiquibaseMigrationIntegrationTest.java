package com.ua.boardgamestore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void allChangeSetsApplied() {
        Integer applied = jdbc.queryForObject(
                "select count(*) from databasechangelog", Integer.class);

        assertThat(applied).isGreaterThanOrEqualTo(4);
    }

    @Test
    void boardGamesTableHasExpectedColumns() {
        Integer columns = jdbc.queryForObject("""
                select count(*) from information_schema.columns
                where table_name = 'board_games'
                  and column_name in ('id', 'title', 'publisher', 'price', 'min_players',
                                      'max_players', 'playing_minutes', 'complexity',
                                      'image_url', 'description', 'genre')
                """, Integer.class);

        assertThat(columns).isEqualTo(11);
    }

    @Test
    void discountedViewExistsAndIsQueryable() {
        Boolean exists = jdbc.queryForObject("""
                select exists(
                    select 1 from information_schema.views
                    where table_name = 'board_games_discounted'
                )
                """, Boolean.class);

        assertThat(exists).isTrue();
        assertThat(jdbc.queryForObject("select count(*) from board_games_discounted", Long.class))
                .isNotNull();
    }

    @Test
    void countByGenreFunctionExistsAndIsCallable() {
        Boolean exists = jdbc.queryForObject("""
                select exists(
                    select 1 from pg_proc
                    where proname = 'count_board_games_by_genre'
                )
                """, Boolean.class);

        assertThat(exists).isTrue();
        assertThat(jdbc.queryForObject(
                "select count_board_games_by_genre(?)", Long.class, "Невідомий"))
                .isZero();
    }
}
