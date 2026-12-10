package ru.otus.hw.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class LocalizedIOServiceImplTest {
    @MockitoBean(name = "localizedMessagesServiceImpl")
    private LocalizedMessagesService localizedMessagesService;

    @MockitoBean(name = "streamsIOService")
    private IOService ioService;

    @Autowired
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
