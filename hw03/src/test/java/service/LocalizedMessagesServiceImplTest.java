package service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import ru.otus.hw.config.LocaleConfig;
import ru.otus.hw.service.LocalizedMessagesServiceImpl;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LocalizedMessagesServiceImplTest {
    @Mock
    private LocaleConfig localeConfig;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private LocalizedMessagesServiceImpl service;

    @Test
    void returnsMessageUsageCodeAndArgs() {
        var locale = Locale.forLanguageTag("ru-RU");
        Object[] args = {"Egor Milov"};
        var expected = "Студент: Egor Milov";

        when(localeConfig.getLocale())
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
