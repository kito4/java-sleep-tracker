package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.session;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.sessions;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.taskExampleLog;

class AverageSessionDurationFunctionTest {

    private final AverageSessionDurationFunction function = new AverageSessionDurationFunction();

    @Test
    void computesAverageAcrossAllSessions() {
        // Продолжительности из примера задания: 585, 540, 50 и 410 минут — среднее 396,25.
        assertEquals(396.3, (double) function.apply(taskExampleLog()).getValue(), 0.0001);
    }

    @Test
    void roundsAverageToOneDecimalPlace() {
        // Сессии по 100, 100 и 50 минут — среднее 83,333... округляется до 83,3.
        List<SleepingSession> log = sessions(
                session("01.10.25 23:00", "02.10.25 00:40", SleepQuality.GOOD),
                session("02.10.25 23:00", "03.10.25 00:40", SleepQuality.GOOD),
                session("03.10.25 23:00", "03.10.25 23:50", SleepQuality.GOOD));

        assertEquals(83.3, (double) function.apply(log).getValue(), 0.0001);
    }

    @Test
    void returnsZeroForEmptyLog() {
        assertEquals(0.0, (double) function.apply(List.of()).getValue(), 0.0001);
    }
}
