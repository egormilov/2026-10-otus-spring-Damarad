package ru.otus.hw.shell;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import ru.otus.hw.service.TestRunnerService;

@ShellComponent
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class QuizCommands {

    private final TestRunnerService testRunnerService;

    @ShellMethod(key = "start-test", value = "Start student quiz")
    public void startTest() {
        testRunnerService.run();
    }
}