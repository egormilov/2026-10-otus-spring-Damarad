package ru.otus.hw.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;


@Repository
@RequiredArgsConstructor
public class JdbcBookRepository implements BookRepository {
    private static final String DELETE_BOOK_BY_ID_SQL = """
            delete from books where id = :id
            """;

    private static final String FIND_BOOK_BY_ID = """
            select b.id, b.title, b.author_id, a.id as author_number, a.full_name, g.id as genre_number, g.name
            from books b 
            join authors a on b.author_id = a.id
            join books_genres bg on b.id = bg.book_id
            join genres g on bg.genre_id = g.id
            where b.id = :id;
            """;

    private static final String FIND_ALL_BOOKS = """
            select b.id, b.title, b.author_id, a.id as author_number, a.full_name 
            from books b 
            join authors a on b.author_id = a.id
            """;

    private static final String FIND_ALL_BOOK_GENRE_RELATIONS = """
            select book_id, genre_id from books_genres
            """;

    private static final String INSERT_BOOK = """
            insert into books(title, author_id) values (:title, :author_id)
            """;

    private static final String UPDATE_BOOK_BY_ID = """
            update books
            set title = :title, author_id = :author_id
            where id = :id
            """;

    private static final String INSERT_BOOK_GENRE_RELATIONS = """
            insert into books_genres(book_id, genre_id) values (:book_id, :genre_id)
            """;

    private static final String DELETE_BOOK_GENRE_RELATIONS_BY_ID = """
            delete from books_genres where book_id = :id
            """;

    private final NamedParameterJdbcOperations jdbcOperations;

    private final GenreRepository genreRepository;

    @Override
    public Optional<Book> findById(long id) {
        return Optional.ofNullable(
                jdbcOperations.query(
                        FIND_BOOK_BY_ID,
                        Map.of("id", id),
                        new BookResultSetExtractor()
                )
        );
    }

    @Override
    public List<Book> findAll() {
        var genres = genreRepository.findAll();
        var books = getAllBooksWithoutGenres();
        var relations = getAllGenreRelations();
        mergeBooksInfo(books, genres, relations);
        return books;
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == 0) {
            return insert(book);
        }
        return update(book);
    }

    @Override
    public void deleteById(long id) {
        jdbcOperations.update(
                        DELETE_BOOK_BY_ID_SQL,
                        Map.of("id", id)
                );
    }

    private List<Book> getAllBooksWithoutGenres() {
        return jdbcOperations.query(FIND_ALL_BOOKS, new BookRowMapper());
    }

    private List<BookGenreRelation> getAllGenreRelations() {
        return jdbcOperations.query(FIND_ALL_BOOK_GENRE_RELATIONS, (rs, num) ->
                new BookGenreRelation(rs.getLong("book_id"), rs.getLong("genre_id"))
        );
    }

    private void mergeBooksInfo(List<Book> booksWithoutGenres, List<Genre> genres,
                                List<BookGenreRelation> relations) {

        Map<Long, Genre> genresById = new HashMap<>();
        for (Genre genre : genres) {
            genresById.put(genre.getId(), genre);
        }

        Map<Long, List<Genre>> genresByBookId = new HashMap<>();
        for (BookGenreRelation relation : relations) {
            Genre genre = genresById.get(relation.genreId);

            genresByBookId
                    .computeIfAbsent(relation.bookId(), id -> new ArrayList<>())
                    .add(genre);
        }

        for (Book book : booksWithoutGenres) {
            book.setGenres(genresByBookId.getOrDefault(book.getId(), List.of()));
        }
    }

    private Book insert(Book book) {
        var keyHolder = new GeneratedKeyHolder();

        jdbcOperations.update(
                INSERT_BOOK,
                new MapSqlParameterSource()
                        .addValues(Map.of("title", book.getTitle()))
                        .addValues(Map.of("author_id", book.getAuthor().getId())),
                keyHolder);

        //noinspection DataFlowIssue
        book.setId(keyHolder.getKeyAs(Long.class));
        batchInsertGenresRelationsFor(book);
        return book;
    }

    private Book update(Book book) {
        int updated = jdbcOperations.update(
                UPDATE_BOOK_BY_ID,
                Map.of(
                        "title", book.getTitle(),
                        "author_id", book.getAuthor().getId(),
                        "id", book.getId()
                )
        );

        if (updated == 0) {
            throw new EntityNotFoundException("Was affected zero rows");
        }

        removeGenresRelationsFor(book);
        batchInsertGenresRelationsFor(book);

        return book;
    }

    private void batchInsertGenresRelationsFor(Book book) {
        var genres = book.getGenres();

        var relations = genres.stream()
                .map(genre -> Map.of(
                        "book_id", book.getId(),
                        "genre_id", genre.getId()

                ))
                .toArray(Map[]::new);

        jdbcOperations.batchUpdate(INSERT_BOOK_GENRE_RELATIONS, relations);
    }

    private void removeGenresRelationsFor(Book book) {
        jdbcOperations.update(DELETE_BOOK_GENRE_RELATIONS_BY_ID, Map.of("id", book.getId()));
    }

    private static class BookRowMapper implements RowMapper<Book> {

        @Override
        public Book mapRow(ResultSet rs, int rowNum) throws SQLException {
            var author = new Author(rs.getLong("author_number"), rs.getString("full_name"));

            return new Book(
                    rs.getLong("id"),
                    rs.getString("title"),
                    author,
                    List.of()
            );
        }
    }

    @SuppressWarnings("ClassCanBeRecord")
    @RequiredArgsConstructor
    private static class BookResultSetExtractor implements ResultSetExtractor<Book> {

        @Override
        public Book extractData(ResultSet rs) throws SQLException, DataAccessException {
            if (!rs.next()) {
                return null;
            }

            var author = new Author(rs.getLong("author_number"), rs.getString("full_name"));
            var book = new Book(rs.getLong("id"), rs.getString("title"), author, List.of());

            List<Genre> genres = new ArrayList<>();
            do {
                genres.add(new Genre(rs.getLong("genre_number"), rs.getString("name")));
            } while (rs.next());

            book.setGenres(genres);

            return book;
        }
    }

    private record BookGenreRelation(long bookId, long genreId) {
    }
}
