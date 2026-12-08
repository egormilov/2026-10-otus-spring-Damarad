package ru.otus.hw.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.otus.hw.config.AppProperties;
import ru.otus.hw.domain.Answer;
import ru.otus.hw.domain.Question;
import ru.otus.hw.exceptions.QuestionReadException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class CsvQuestionDaoTest {
    @MockitoBean
    private AppProperties appProperties;

    @Autowired
    private CsvQuestionDao csvQuestionDao;

    @Test
    public void readQuestionsAndAnswerFromCSV() {

        when(appProperties.getTestFileName())
                .thenReturn("questions.csv");

        var answersFromCsv = csvQuestionDao.findAll();
        var correctAnswers = List.of(
                new Question("Which method compares the contents of two strings in Java?", List.of(
                        new Answer("equals()", true),
                        new Answer("== operator", false),
                        new Answer("compareReferences()", false)
                )),
                new Question("Which collection does not allow duplicate elements?", List.of(
                        new Answer("ArrayList", false),
                        new Answer("HashSet", true),
                        new Answer("LinkedList", false)
                ))
        );
        assertEquals(correctAnswers, answersFromCsv);
    }

    @Test
    public void csvDoesNotExist() {
        when(appProperties.getTestFileName())
                .thenReturn("not-existent_file.csv");

        assertThrows(
                QuestionReadException.class,
                () -> csvQuestionDao.findAll()
        );
    }
}
