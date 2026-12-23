package ru.otus.hw.repositories;

import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.otus.hw.models.Book;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaBookRepository implements BookRepository {
    private static final String DELETE_BOOK_BY_ID_JPQL = """
            delete from Book b where b.id = :id
            """;

    private static final String FIND_ALL_BOOKS_JPQL = """
            select b from Book b
            """;

    private static final String BOOK_GRAPH_NAME = "book_with_author_and_genres";

    @PersistenceContext
    private final EntityManager entityManager;

    @Override
    public Optional<Book> findById(long id) {
        return Optional.ofNullable(entityManager.find(
                Book.class,
                id,
                Map.of("jakarta.persistence.fetchgraph", getEntityGraph())
        ));
    }

    @Override
    public List<Book> findAll() {
        return entityManager.createQuery(FIND_ALL_BOOKS_JPQL, Book.class)
                .setHint("jakarta.persistence.fetchgraph", getEntityGraph())
                .getResultList();
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == 0) {
            entityManager.persist(book);
            return book;
        }
        return entityManager.merge(book);
    }

    @Override
    public void deleteById(long id) {
        var book = entityManager.find(Book.class, 1L);

        if (book != null) {
            entityManager.remove(book);
        }
    }

    private EntityGraph<?> getEntityGraph() {
        return entityManager.getEntityGraph(BOOK_GRAPH_NAME);
    }
}
