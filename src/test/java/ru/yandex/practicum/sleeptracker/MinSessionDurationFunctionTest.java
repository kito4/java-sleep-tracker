package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.session;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.sessions;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.taskExampleLog;

class MinSessionDurationFunctionTest {

    private final MinSessionDurationFunction function = new MinSessionDurationFunction();

    @Test
    void findsShortestSessionIgnoringLongerOnes() {
        // В логе из примера самая короткая сессия — дневной сон с 14:30 до 15:20.
        assertEquals(50L, function.apply(taskExampleLog()).getValue());
    }

    @Test
    void returnsDurationOfSingleSession() {
        List<SleepingSession> log = sessions(
                session("01.10.25 23:00", "02.10.25 04:00", SleepQuality.NORMAL));

        assertEquals(300L, function.apply(log).getValue());
    }

    @Test
    void returnsZeroForEmptyLog() {
        assertEquals(0L, function.apply(List.of()).getValue());
    }
}
