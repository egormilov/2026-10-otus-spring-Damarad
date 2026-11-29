package ru.otus.hw.aspect;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.otus.hw.domain.Question;
import ru.otus.hw.service.LocalizedIOService;

import java.util.List;

@Aspect
@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class QuestionLoadingAspect {
    private final LocalizedIOService ioService;

    @Pointcut("execution(* ru.otus.hw.dao.CsvQuestionDao.findAll(..))")
    private void questionLoad() {
    }

    @Before("questionLoad()")
    public void logBeforeLoading() {
        ioService.printLineLocalized("Aspect.log.before.loading");
    }

    @AfterReturning(value = "questionLoad()", returning = "questions")
    public void logAfterLoading(List<Question> questions) {
        ioService.printFormattedLineLocalized(
                "Aspect.log.after.loading",
                questions.size()
        );
    }
}
