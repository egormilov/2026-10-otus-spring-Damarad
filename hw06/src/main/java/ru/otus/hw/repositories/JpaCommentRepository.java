package ru.otus.hw.repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.otus.hw.models.Comment;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaCommentRepository implements CommentRepository {
    private static final String FIND_COMMENT_BY_ID_JPQL = """
            select c from Comment c 
            join fetch c.book 
            where c.id = :id
            """;

    private static final String FIND_ALL_COMMENTS_BY_BOOK_ID_JPQL = """
            select c from Comment c 
            join fetch c.book 
            where c.book.id = :bookId
            """;

    private static final String DELETE_COMMENT_BY_ID_JPQL = """
            delete from Comment c where c.id = :id
            """;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Comment> findById(long id) {
        return entityManager.createQuery(FIND_COMMENT_BY_ID_JPQL, Comment.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Comment> findAllByBookId(long bookId) {
        return entityManager.createQuery(FIND_ALL_COMMENTS_BY_BOOK_ID_JPQL, Comment.class)
                .setParameter("bookId", bookId)
                .getResultList();
    }

    @Override
    public Comment save(Comment comment) {
        if (comment.getId() == 0) {
            entityManager.persist(comment);
            return comment;
        }
        return entityManager.merge(comment);
    }

    @Override
    public void deleteById(long id) {
        entityManager.createQuery(DELETE_COMMENT_BY_ID_JPQL)
                .setParameter("id", id)
                .executeUpdate();
    }
}
