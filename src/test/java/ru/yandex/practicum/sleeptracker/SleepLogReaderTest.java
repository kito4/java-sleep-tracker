package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.FORMATTER;

class SleepLogReaderTest {

    @TempDir
    Path tempDir;

    @Test
    void readsSessionsFromFile() throws IOException {
        Path logFile = tempDir.resolve("sleep_log.txt");
        Files.writeString(logFile, """
                01.10.25 22:15;02.10.25 08:00;GOOD
                02.10.25 23:00;03.10.25 08:00;NORMAL
                """);

        List<SleepingSession> sessions = SleepLogReader.read(logFile);

        assertEquals(2, sessions.size());
        SleepingSession first = sessions.get(0);
        assertEquals(LocalDateTime.parse("01.10.25 22:15", FORMATTER), first.getStart());
        assertEquals(LocalDateTime.parse("02.10.25 08:00", FORMATTER), first.getEnd());
        assertEquals(SleepQuality.GOOD, first.getQuality());
        assertEquals(SleepQuality.NORMAL, sessions.get(1).getQuality());
    }

    @Test
    void sortsSessionsByStartTime() throws IOException {
        Path logFile = tempDir.resolve("sleep_log.txt");
        Files.writeString(logFile, """
                02.10.25 23:00;03.10.25 08:00;NORMAL
                01.10.25 22:15;02.10.25 08:00;GOOD
                """);

        List<SleepingSession> sessions = SleepLogReader.read(logFile);

        assertEquals(LocalDateTime.parse("01.10.25 22:15", FORMATTER), sessions.get(0).getStart());
        assertEquals(LocalDateTime.parse("02.10.25 23:00", FORMATTER), sessions.get(1).getStart());
    }

    @Test
    void skipsBlankLines() throws IOException {
        Path logFile = tempDir.resolve("sleep_log.txt");
        Files.writeString(logFile, "\n01.10.25 22:15;02.10.25 08:00;GOOD\n   \n");

        assertEquals(1, SleepLogReader.read(logFile).size());
    }

    @Test
    void throwsOnMalformedLine() throws IOException {
        Path logFile = tempDir.resolve("sleep_log.txt");
        Files.writeString(logFile, "01.10.25 22:15;02.10.25 08:00\n");

        assertThrows(IllegalArgumentException.class, () -> SleepLogReader.read(logFile));
    }

    @Test
    void throwsOnUnknownQuality() throws IOException {
        Path logFile = tempDir.resolve("sleep_log.txt");
        Files.writeString(logFile, "01.10.25 22:15;02.10.25 08:00;PERFECT\n");

        assertThrows(IllegalArgumentException.class, () -> SleepLogReader.read(logFile));
    }

    @Test
    void returnsEmptyListForEmptyFile() throws IOException {
        Path logFile = tempDir.resolve("sleep_log.txt");
        Files.writeString(logFile, "");

        assertEquals(List.of(), SleepLogReader.read(logFile));
    }
}
