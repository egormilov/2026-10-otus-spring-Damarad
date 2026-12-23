package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Genre;

import java.util.Set;

import static org.assertj.core.api.AssertionsForClassTypes.tuple;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@DisplayName("Репозиторий на основе Jpa для работы с жанрами ")
@DataJpaTest
@Import(JpaGenreRepository.class)
public class JpaGenreRepositoryTest {
    @Autowired
    private JpaGenreRepository jpaGenreRepository;

    @DisplayName("должен получить все жанры")
    @Test
    public void shouldFindAllGenres() {
        var genres = jpaGenreRepository.findAll();

        assertThat(genres)
                .extracting(Genre::getId, Genre::getName)
                .containsExactlyInAnyOrder(
                        tuple(1L, "Genre_1"),
                        tuple(2L, "Genre_2"),
                        tuple(3L, "Genre_3"),
                        tuple(4L, "Genre_4"),
                        tuple(5L, "Genre_5"),
                        tuple(6L, "Genre_6")
                );
    }

    @DisplayName("должен получить только жанры с указанием id")
    @Test
    public void shouldFindOnlyGenresWithRequestedId() {
        var genres = jpaGenreRepository.findAllByIds(Set.of(2L, 5L));

        assertThat(genres)
                .extracting(Genre::getId, Genre::getName)
                .containsExactlyInAnyOrder(
                        tuple(2L, "Genre_2"),
                        tuple(5L, "Genre_5")
                );
    }
}
