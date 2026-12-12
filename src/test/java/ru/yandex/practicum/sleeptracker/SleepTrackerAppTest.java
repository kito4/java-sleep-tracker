package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Интеграционные проверки запуска приложения: main читает лог и печатает все метрики. */
class SleepTrackerAppTest {

    @TempDir
    Path tempDir;

    @Test
    void printsAllAnalysisResultsForLog() throws IOException {
        Path logFile = tempDir.resolve("sleep_log.txt");
        Files.writeString(logFile, """
                01.10.25 22:15;02.10.25 08:00;GOOD
                02.10.25 23:00;03.10.25 08:00;NORMAL
                03.10.25 14:30;03.10.25 15:20;NORMAL
                03.10.25 23:30;04.10.25 06:20;BAD
                """);

        String output = runApp(logFile.toString());

        assertTrue(output.contains("Общее количество сессий сна за период: 4"));
        assertTrue(output.contains("Минимальная продолжительность сессии, мин: 50"));
        assertTrue(output.contains("Максимальная продолжительность сессии, мин: 585"));
        assertTrue(output.contains("Средняя продолжительность сессии, мин: 396.3"));
        assertTrue(output.contains("Количество сессий с плохим качеством сна: 1"));
        assertTrue(output.contains("Количество бессонных ночей: 0"));
        assertTrue(output.contains("Ваш хронотип: голубь"));
    }

    @Test
    void printsHintWhenPathIsMissing() {
        String output = runApp();

        assertTrue(output.contains("Укажите путь к файлу с логом сна"));
    }

    @Test
    void printsErrorMessageForMissingFile() {
        String output = runApp(tempDir.resolve("no_such_log.txt").toString());

        assertTrue(output.contains("Не удалось прочитать файл с логом сна"));
    }

    private String runApp(String... args) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            SleepTrackerApp.main(args);
        } finally {
            System.setOut(originalOut);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
