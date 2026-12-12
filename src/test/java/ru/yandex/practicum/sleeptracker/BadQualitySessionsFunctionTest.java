package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.session;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.sessions;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.taskExampleLog;

class BadQualitySessionsFunctionTest {

    private final BadQualitySessionsFunction function = new BadQualitySessionsFunction();

    @Test
    void countsOnlyBadQualitySessions() {
        // В логе из примера плохое качество только у сессии с 23:30 до 06:20.
        assertEquals(1L, function.apply(taskExampleLog()).getValue());
    }

    @Test
    void returnsZeroWhenAllSessionsAreFine() {
        List<SleepingSession> log = sessions(
                session("01.10.25 22:15", "02.10.25 08:00", SleepQuality.GOOD),
                session("02.10.25 23:00", "03.10.25 08:00", SleepQuality.NORMAL));

        assertEquals(0L, function.apply(log).getValue());
    }

    @Test
    void returnsZeroForEmptyLog() {
        assertEquals(0L, function.apply(List.of()).getValue());
    }
}
