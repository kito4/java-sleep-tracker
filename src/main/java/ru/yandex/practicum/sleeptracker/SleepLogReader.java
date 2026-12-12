package ru.yandex.practicum.sleeptracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Читает лог сна умных часов. Каждая строка файла — одна сессия в формате
 * «дата и время засыпания;дата и время пробуждения;качество сна», например:
 * {@code 01.10.25 22:15;02.10.25 08:00;GOOD}.
 */
public final class SleepLogReader {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");
    private static final String FIELD_SEPARATOR = ";";
    private static final int FIELD_COUNT = 3;

    private SleepLogReader() {
    }

    /** Читает файл лога и возвращает сессии, упорядоченные по времени засыпания. */
    public static List<SleepingSession> read(Path logFile) throws IOException {
        try (Stream<String> lines = Files.lines(logFile)) {
            return lines.filter(line -> !line.isBlank())
                    .map(SleepLogReader::parseSession)
                    .sorted(Comparator.comparing(SleepingSession::getStart))
                    .toList();
        }
    }

    static SleepingSession parseSession(String line) {
        String[] fields = line.split(FIELD_SEPARATOR);
        if (fields.length != FIELD_COUNT) {
            throw new IllegalArgumentException("Некорректная строка лога сна: \"" + line + "\"");
        }
        LocalDateTime start = LocalDateTime.parse(fields[0].trim(), DATE_TIME_FORMATTER);
        LocalDateTime end = LocalDateTime.parse(fields[1].trim(), DATE_TIME_FORMATTER);
        SleepQuality quality = SleepQuality.valueOf(fields[2].trim());
        return new SleepingSession(start, end, quality);
    }
}
