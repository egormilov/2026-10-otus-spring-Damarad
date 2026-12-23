package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;

@DisplayName("Репозиторий на основе Jpa для работы с книгами ")
@DataJpaTest
@Import(JpaBookRepository.class)
class JpaBookRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BookRepository bookRepository;

    @DisplayName("должен загружать книгу по id")
    @Test
    void shouldReturnCorrectBookById() {
        var expectedBook = entityManager.find(Book.class, 1L);

        entityManager.clear();

        var actualBook = bookRepository.findById(1L)
                        .orElseThrow();

        assertThat(actualBook.getId()).isEqualTo(expectedBook.getId());
        assertThat(actualBook.getTitle()).isEqualTo(expectedBook.getTitle());
    }

    @DisplayName("должен возвращать пустой Optional для отсутствующей книги")
    @Test
    void shouldReturnEmptyOptionalWhenBookNotFound() {
        var actualBook = bookRepository.findById(0L);

        assertThat(actualBook).isEmpty();
    }

    @DisplayName("должен загружать список всех книг")
    @Test
    void shouldReturnCorrectBooksList() {
        var actualBooks = bookRepository.findAll();

        assertThat(actualBooks)
                .extracting(Book::getId, Book::getTitle, book -> book.getAuthor().getId())
                .containsExactlyInAnyOrder(
                        tuple(1L, "BookTitle_1", 1L),
                        tuple(2L, "BookTitle_2", 2L),
                        tuple(3L, "BookTitle_3", 3L)
                );
    }

    @DisplayName("должен сохранять новую книгу")
    @Test
    void shouldSaveNewBook() {
        var expectedBook = Book.builder()
                .title("BookTitle_10500")
                .author(entityManager.find(Author.class, 1L))
                .genres(
                        List.of(
                                entityManager.find(Genre.class, 1L),
                                entityManager.find(Genre.class, 2L)
                )).build();

        var returnedBook = bookRepository.save(expectedBook);

        assertThat(returnedBook.getId()).isGreaterThan(0);

        entityManager.flush();
        entityManager.clear();

        var actualBook = entityManager.find(Book.class, returnedBook.getId());

        assertThat(actualBook.getTitle()).isEqualTo("BookTitle_10500");
        assertThat(actualBook.getAuthor().getId()).isEqualTo(1L);
        assertThat(actualBook.getGenres())
                .extracting(Genre::getId)
                .containsExactlyInAnyOrder(1L, 2L);
    }

    @DisplayName("должен сохранять измененную книгу")
    @Test
    void shouldSaveUpdatedBook() {
        var oldBook = entityManager.find(Book.class, 1L);

        entityManager.detach(oldBook);

        oldBook.setTitle("updatedBook");
        oldBook.setAuthor(entityManager.find(Author.class, 2L));
        oldBook.setGenres(List.of(
                entityManager.find(Genre.class, 4L),
                entityManager.find(Genre.class, 5L)
        ));

        bookRepository.save(oldBook);

        entityManager.flush();
        entityManager.clear();

        var actualBook = entityManager.find(Book.class, 1L);

        assertThat(actualBook.getTitle()).isEqualTo("updatedBook");
        assertThat(actualBook.getAuthor().getId()).isEqualTo(2L);
        assertThat(actualBook.getGenres())
                .extracting(Genre::getId)
                .containsExactlyInAnyOrder(4L, 5L);
    }

    @DisplayName("должен удалять книгу по id ")
    @Test
    void shouldDeleteBook() {
        assertThat(entityManager.find(Book.class, 1L)).isNotNull();

        bookRepository.deleteById(1L);

        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.find(Book.class, 1L)).isNull();
    }
}