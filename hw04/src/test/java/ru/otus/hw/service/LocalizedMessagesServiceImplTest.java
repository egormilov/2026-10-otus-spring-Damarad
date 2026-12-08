package ru.otus.hw.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.MessageSource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.otus.hw.config.AppProperties;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class LocalizedMessagesServiceImplTest {
    @MockitoBean
    private AppProperties appProperties;

    @MockitoBean
    private MessageSource messageSource;

    @Autowired
    private LocalizedMessagesServiceImpl service;

    @Test
    void returnsMessageUsageCodeAndArgs() {
        var locale = Locale.forLanguageTag("ru-RU");
        Object[] args = {"Egor Milov"};
        var expected = "Студент: Egor Milov";

        when(appProperties.getLocale())
                .thenReturn(locale);

        when(messageSource.getMessage(
                "ResultService.student",
                args,
                locale
        )).thenReturn(expected);

        String actual = service.getMessage(
                "ResultService.student",
                args
        );

        assertEquals(expected, actual);
    }
}
