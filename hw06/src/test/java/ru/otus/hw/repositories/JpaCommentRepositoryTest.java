package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Comment;
import ru.otus.hw.models.Genre;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@DisplayName("Репозиторий на основе Jpa для работы с комментариями")
@DataJpaTest
@Import(JpaCommentRepository.class)
public class JpaCommentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CommentRepository commentRepository;

    @DisplayName("получение комментария по id")
    @Test
    void shouldFindCommentById() {
        var actualComment = commentRepository.findById(1L)
                        .orElseThrow();

        assertThat(actualComment.getId()).isEqualTo(1L);
        assertThat(actualComment.getText()).isEqualTo("Comment_1");
    }

    @DisplayName("комментарий которого нет")
    @Test
    void shouldReturnEmptyOptionalWhenCommentNotFound() {
        var actualComment = commentRepository.findById(0L);

        assertThat(actualComment).isEmpty();
    }

    @DisplayName("все комментарии конкретной книги")
    @Test
    void shouldFindAllCommentsByBookId() {
        var actualComments = commentRepository.findAllByBookId(1L);

        assertThat(actualComments)
                .extracting(Comment::getId, Comment::getText)
                .containsExactlyInAnyOrder(
                        tuple(1L, "Comment_1"),
                        tuple(2L, "Comment_2")
                );
    }

    @DisplayName("вернуть книгу без комментариев")
    @Test
    void shouldReturnEmptyListWhenBookHasNoComments() {
        var book = Book.builder()
                .title("Book_without_comments")
                .author(entityManager.find(Author.class, 1L))
                .genres(List.of(entityManager.find(Genre.class, 1L)))
                .build();

        entityManager.persist(book);
        entityManager.flush();
        entityManager.clear();

        var actualComments = commentRepository.findAllByBookId(book.getId());

        assertThat(actualComments).isEmpty();
    }

    @DisplayName("cоздание нового комментария")
    @Test
    void shouldSaveNewComment() {
        var newComment = Comment.builder()
                .text("Comment_1")
                .book(entityManager.find(Book.class, 1L))
                .build();

        var returnedComment = commentRepository.save(newComment);

        entityManager.flush();
        entityManager.clear();

        var actualComment = entityManager.find(Comment.class, returnedComment.getId());

        assertThat(actualComment.getId()).isGreaterThan(0L);
    }

    @DisplayName("обновление комментария")
    @Test
    void shouldSaveUpdatedComment() {
        var oldComment = entityManager.find(Comment.class, 1L);

        entityManager.detach(oldComment);

        oldComment.setText("Comment_999");

        var updatedComment = commentRepository.save(oldComment);

        entityManager.flush();
        entityManager.clear();

        var actualComment = entityManager.find(Comment.class, updatedComment.getId());

        assertThat(actualComment.getText()).isEqualTo("Comment_999");
    }

    @DisplayName("Удаление комментария")
    @Test
    void shouldDeleteComment() {
        assertThat(entityManager.find(Comment.class, 1L)).isNotNull();

        commentRepository.deleteById(1L);

        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.find(Comment.class, 1L)).isNull();
    }
}
