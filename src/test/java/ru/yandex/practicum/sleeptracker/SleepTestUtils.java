package ru.yandex.practicum.sleeptracker;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Помощник для сборки сессий сна в тестах. */
final class SleepTestUtils {

    static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private SleepTestUtils() {
    }

    static SleepingSession session(String start, String end, SleepQuality quality) {
        return new SleepingSession(
                LocalDateTime.parse(start, FORMATTER),
                LocalDateTime.parse(end, FORMATTER),
                quality);
    }

    /** Ночная сессия: качество сна для классификации хронотипа не важно. */
    static SleepingSession night(String start, String end) {
        return session(start, end, SleepQuality.GOOD);
    }

    static List<SleepingSession> sessions(SleepingSession... sessionArray) {
        return List.of(sessionArray);
    }

    /** Лог из примера задания: четыре сессии, включая дневной сон. */
    static List<SleepingSession> taskExampleLog() {
        return sessions(
                session("01.10.25 22:15", "02.10.25 08:00", SleepQuality.GOOD),
                session("02.10.25 23:00", "03.10.25 08:00", SleepQuality.NORMAL),
                session("03.10.25 14:30", "03.10.25 15:20", SleepQuality.NORMAL),
                session("03.10.25 23:30", "04.10.25 06:20", SleepQuality.BAD));
    }
}
