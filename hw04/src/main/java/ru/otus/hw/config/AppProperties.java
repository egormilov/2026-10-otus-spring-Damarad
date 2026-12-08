package ru.otus.hw.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Locale;
import java.util.Map;

@ConfigurationProperties("test")
@Setter
public class AppProperties implements TestConfig, TestFileNameProvider, LocaleConfig {

    @Getter
    private int rightAnswersCountToPass;

    @Getter
    private Locale locale;

    private Map<String, String> fileNameByLocaleTag;

    public void setLocale(String locale) {
        this.locale = Locale.forLanguageTag(locale);
    }

    @Override
    public String getTestFileName() {
        String localeTag = locale.toLanguageTag();
        String fileName = fileNameByLocaleTag.get(localeTag);

        if (fileName == null) {
            throw new IllegalArgumentException(
                    "No question file configured for locale " + localeTag
            );
        }

        return fileName;
    }
}
