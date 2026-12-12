package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.session;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.sessions;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.taskExampleLog;

class TotalSessionsFunctionTest {

    private final TotalSessionsFunction function = new TotalSessionsFunction();

    @Test
    void countsAllSessionsInLog() {
        SleepAnalysisResult result = function.apply(taskExampleLog());

        assertEquals(4L, result.getValue());
        assertEquals("Общее количество сессий сна за период", result.getDescription());
    }

    @Test
    void countsSingleSession() {
        List<SleepingSession> log = sessions(
                session("01.10.25 22:15", "02.10.25 08:00", SleepQuality.GOOD));

        assertEquals(1L, function.apply(log).getValue());
    }

    @Test
    void returnsZeroForEmptyLog() {
        assertEquals(0L, function.apply(List.of()).getValue());
    }
}
