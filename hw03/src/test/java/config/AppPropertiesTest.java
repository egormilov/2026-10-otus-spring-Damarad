package config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.otus.hw.config.AppProperties;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class AppPropertiesTest {

    @Test
    public void selectsRussianQuestionsFile() {
        var properties = new AppProperties();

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
