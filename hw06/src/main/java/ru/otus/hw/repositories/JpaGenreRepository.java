package ru.otus.hw.repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.otus.hw.models.Genre;

import java.util.List;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class JpaGenreRepository implements GenreRepository {
    private static final String FIND_ALL_GENRES_JPQL = """
            select g from Genre g
            """;

    private static final String FIND_ALL_GENRES_BY_ID = """
            select g from Genre g
            where g.id in (:ids)
            """;

    @PersistenceContext
    private final EntityManager entityManager;

    @Override
    public List<Genre> findAll() {
        return entityManager.createQuery(FIND_ALL_GENRES_JPQL, Genre.class)
                .getResultList();
    }

    @Override
    public List<Genre> findAllByIds(Set<Long> ids) {
        return entityManager.createQuery(FIND_ALL_GENRES_BY_ID, Genre.class)
                .setParameter("ids", ids)
                .getResultList();
    }
}
