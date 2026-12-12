package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.session;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.sessions;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.taskExampleLog;

class MaxSessionDurationFunctionTest {

    private final MaxSessionDurationFunction function = new MaxSessionDurationFunction();

    @Test
    void findsLongestSessionIgnoringShorterOnes() {
        // В логе из примера самая длинная сессия — с 22:15 до 08:00, это 585 минут.
        assertEquals(585L, function.apply(taskExampleLog()).getValue());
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
