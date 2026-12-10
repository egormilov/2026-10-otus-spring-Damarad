package ru.otus.hw.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.otus.hw.dao.QuestionDao;
import ru.otus.hw.domain.Answer;
import ru.otus.hw.domain.Question;
import ru.otus.hw.domain.Student;
import ru.otus.hw.service.LocalizedIOService;
import ru.otus.hw.service.TestServiceImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class TestServiceImplTest {
    @MockitoBean
    private LocalizedIOService ioService;

    @MockitoBean
    private QuestionDao questionDao;

    @Autowired
    private TestServiceImpl service;

    @Test
    void countsCorrectAnswer() {
        var student = new Student("Maksim", "Savin");
        var question = new Question("What is 2 + 2?", List.of(
                new Answer("3", false),
                new Answer("4", true)
        ));

        when(questionDao.findAll())
                .thenReturn(List.of(question));

        when(ioService.readIntForRangeWithPromptLocalized(
                eq(1),
                eq(2),
                anyString(),
                anyString()
        )).thenReturn(2);

        var result = service.executeTestFor(student);

        assertEquals(1, result.getRightAnswersCount());
    }

    @Test
    void countsIncorrectAnswer() {
        var student = new Student("Maksim", "Savin");
        var question = new Question("What is 2 + 2?", List.of(
                new Answer("3", false),
                new Answer("4", true)
        ));

        when(questionDao.findAll())
                .thenReturn(List.of(question));

        when(ioService.readIntForRangeWithPromptLocalized(
                eq(1),
                eq(2),
                anyString(),
                anyString()
        )).thenReturn(1);

        var result = service.executeTestFor(student);

        assertEquals(0, result.getRightAnswersCount());
        assertEquals(1, result.getAnsweredQuestions().size());
    }

    @Test
    public void accumulatesResultsAcrossMultipleQuestions() {
        var student = new Student("Kirill", "Skvorcov");

        var questions = createQuestions();

        when(questionDao.findAll())
                .thenReturn(questions);

        when(ioService.readIntForRangeWithPromptLocalized(
                eq(1), eq(2), anyString(), anyString()
        )).thenReturn(2, 1, 2);

        var result = service.executeTestFor(student);

        assertEquals(2, result.getRightAnswersCount());
        assertEquals(questions, result.getAnsweredQuestions());
    }

    private List<Question> createQuestions() {
        var firstQuestion = new Question(
                "Which collection does not allow duplicate elements?",
                List.of(
                        new Answer("ArrayList", false),
                        new Answer("HashSet", true)
                )
        );
        var secondQuestion = new Question(
                "Which keyword does a class use to implement an interface?",
                List.of(
                        new Answer("extends", false),
                        new Answer("implements", true)
                )
        );
        var thirdQuestion = new Question(
                "Which method compares the contents of two strings in Java?",
                List.of(
                        new Answer("==", false),
                        new Answer("equals()", true)
                )
        );

        return List.of(firstQuestion, secondQuestion, thirdQuestion);
    }
}