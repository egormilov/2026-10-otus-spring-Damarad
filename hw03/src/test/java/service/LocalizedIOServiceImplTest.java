package service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.otus.hw.service.IOService;
import ru.otus.hw.service.LocalizedIOServiceImpl;
import ru.otus.hw.service.LocalizedMessagesService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LocalizedIOServiceImplTest {
    @Mock
    private LocalizedMessagesService localizedMessagesService;

    @Mock
    private IOService ioService;

    @InjectMocks
    private LocalizedIOServiceImpl service;

    @Test
    void printsLocalizedMessage() {
        when(localizedMessagesService.getMessage(
                "ResultService.test.results"
        )).thenReturn("Результаты теста:");

        service.printLineLocalized("ResultService.test.results");

        verify(ioService).printLine("Результаты теста:");
    }
}
