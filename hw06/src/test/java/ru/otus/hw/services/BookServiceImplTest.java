package ru.otus.hw.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.otus.hw.models.Genre;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Сервис для работы с книгами")
@SpringBootTest
public class BookServiceImplTest {
    @Autowired
    private BookService bookService;

    @DisplayName("получение авторов и жанров книги после вызова findById()")
    @Test
    void shouldLoadBookWithAuthorAndGenres() {
        var actualBook = bookService.findById(1L).orElseThrow();

        assertThat(actualBook.getAuthor().getFullName()).isEqualTo("Author_1");
        assertThat(actualBook.getGenres())
                .extracting(Genre::getName)
                .containsExactlyInAnyOrder("Genre_1", "Genre_2");
    }

    @DisplayName("получение авторов и жанров книги после вызова findAll()")
    @Test
    void shouldLoadAllBooksWithAuthorsAndGenres() {
        var actualBooks = bookService.findAll();

        assertThat(actualBooks)
                .hasSize(3)
                .allSatisfy(book -> {
                    assertThat(book.getAuthor().getFullName()).isNotBlank();
                    assertThat(book.getGenres())
                            .hasSize(2)
                            .allSatisfy(genre -> {
                                assertThat(genre.getName()).isNotBlank();
                            });
                });
    }
}
