package ru.otus.hw.dao.dto;

import com.opencsv.bean.AbstractCsvConverter;
import ru.otus.hw.domain.Answer;

public class AnswerCsvConverter extends AbstractCsvConverter {

    @Override
    public Object convertToRead(String value) {
        var valueArr = value.split("%");

        if (valueArr.length != 2 || valueArr[0].isBlank()) {
            throw new IllegalArgumentException(
                    "Expected answer in format text%true or text%false: " + value
            );
        }

        if (!valueArr[1].equals("true") && !valueArr[1].equals("false")) {
            throw new IllegalArgumentException(
                    "Expected true or false in answer " + value
            );
        }

        return new Answer(valueArr[0], Boolean.parseBoolean(valueArr[1]));
    }
}
