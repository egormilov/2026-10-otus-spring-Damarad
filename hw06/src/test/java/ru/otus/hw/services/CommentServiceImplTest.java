package ru.otus.hw.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Сервис для работы с комментариями")
@SpringBootTest
public class CommentServiceImplTest {
    @Autowired
    private CommentService commentService;

    @DisplayName("получение книги после вызова findById()")
    @Test
    void shouldLoadCommentWithBook() {
        var actualComment = commentService.findById(1L).orElseThrow();

        assertThat(actualComment.getText()).isEqualTo("Comment_1");
        assertThat(actualComment.getBook().getTitle()).isEqualTo("BookTitle_1");
    }

    @DisplayName("получение книги после вызова findAllByBookId()")
    @Test
    void shouldLoadAllCommentsWithBook() {
        var actualComments = commentService.findAllByBookId(1L);

        assertThat(actualComments)
                .hasSize(2)
                .allSatisfy(comment -> {
                    assertThat(comment.getBook().getTitle()).isEqualTo("BookTitle_1");
                });
    }
}
