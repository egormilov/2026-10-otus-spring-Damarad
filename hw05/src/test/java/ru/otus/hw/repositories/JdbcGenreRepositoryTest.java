package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Genre;

import java.util.Set;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@JdbcTest
@Import(JdbcGenreRepository.class)
public class JdbcGenreRepositoryTest {
    @Autowired
    private JdbcGenreRepository jdbcGenreRepository;

    @DisplayName("должен получить все жанры")
    @Test
    public void shouldFindAllGenres() {
        var genres = jdbcGenreRepository.findAll();

        assertThat(genres).containsExactlyInAnyOrder(
                new Genre(1L, "Genre_1"),
                new Genre(2L, "Genre_2"),
                new Genre(3L, "Genre_3"),
                new Genre(4L, "Genre_4"),
                new Genre(5L, "Genre_5"),
                new Genre(6L, "Genre_6")
        );
    }

    @DisplayName("должен получить только жанры с указанием id")
    @Test
    public void shouldFindOnlyGenresWithRequestedId() {
        var genres = jdbcGenreRepository.findAllByIds(Set.of(2L, 5L));

        assertThat(genres).containsExactlyInAnyOrder(
                new Genre(2L, "Genre_2"),
                new Genre(5L, "Genre_5")
        );
    }
}
