package ru.otus.hw.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
public class AppPropertiesTest {

    @Autowired
    private AppProperties properties;

    @Test
    public void selectsRussianQuestionsFile() {
        properties.setFileNameByLocaleTag(Map.of(
                "en-US", "questions.csv",
                "ru-RU", "questions_ru.csv"
        ));

        properties.setLocale("ru-RU");

        assertEquals("questions_ru.csv", properties.getTestFileName());
    }

    @Test
    public void selectsEnglishQuestionsFile() {
        var properties = new AppProperties();

        properties.setFileNameByLocaleTag(Map.of(
                "en-US", "questions.csv",
                "ru-RU", "questions_ru.csv"
        ));

        properties.setLocale("en-US");

        assertEquals("questions.csv", properties.getTestFileName());
    }
}
