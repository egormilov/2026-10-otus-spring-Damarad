package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Author;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;

@DisplayName("Репозиторий на основе Jpa для работы с авторами ")
@DataJpaTest
@Import(JpaAuthorRepository.class)
public class JpaAuthorRepositoryTest {

    @Autowired
    private AuthorRepository authorRepository;

    @DisplayName("Получение всех авторов")
    @Test
    void shouldFindAllAuthors() {
        var actualAuthors = authorRepository.findAll();

        assertThat(actualAuthors)
                .extracting(Author::getId, Author::getFullName)
                .containsExactlyInAnyOrder(
                        tuple(1L, "Author_1"),
                        tuple(2L, "Author_2"),
                        tuple(3L, "Author_3")
                );
    }

    @DisplayName("Получение существующего автора")
    @Test
    void shouldFindAuthorById() {
        var actualAuthor = authorRepository.findById(1L)
                        .orElseThrow();

        assertThat(actualAuthor.getId()).isEqualTo(1L);
        assertThat(actualAuthor.getFullName()).isEqualTo("Author_1");
    }

    @DisplayName("Получение отсутствующего автора")
    @Test
    void shouldReturnEmptyOptionalWhenAuthorNotFound() {
        var actualAuthor = authorRepository.findById(0L);

        assertThat(actualAuthor).isEmpty();
    }
}
