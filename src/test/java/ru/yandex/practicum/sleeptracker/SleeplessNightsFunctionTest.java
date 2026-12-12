package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.session;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.sessions;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.taskExampleLog;

class SleeplessNightsFunctionTest {

    private final SleeplessNightsFunction function = new SleeplessNightsFunction();

    @Test
    void everyNightCoveredMeansNoSleeplessNights() {
        // В логе из примера задания каждая потенциальная ночь пересекается какой-то сессией.
        assertEquals(0L, function.apply(taskExampleLog()).getValue());
    }

    @Test
    void countsMissedNightBetweenTwoSleptNights() {
        List<SleepingSession> log = sessions(
                session("01.10.25 22:00", "02.10.25 07:00", SleepQuality.GOOD),
                session("03.10.25 22:00", "04.10.25 07:00", SleepQuality.GOOD));

        // Потенциальные ночи: 02.10, 03.10 и 04.10; ночь 03.10 прошла без сна.
        assertEquals(1L, function.apply(log).getValue());
    }

    @Test
    void sleepOnlyInTheMorningCountsAsSleeplessNight() {
        // Пример из задания: сон только с 7:00 до 11:00 — ночь бессонная.
        List<SleepingSession> log = sessions(
                session("01.10.25 07:00", "01.10.25 11:00", SleepQuality.NORMAL));

        assertEquals(1L, function.apply(log).getValue());
    }

    @Test
    void sleepFromElevenTillThreeIsEnoughToCoverTheNight() {
        // Пример из задания: сон с 23:00 до 3:00 пересекает ночной интервал.
        List<SleepingSession> log = sessions(
                session("01.10.25 23:00", "02.10.25 03:00", SleepQuality.GOOD));

        assertEquals(0L, function.apply(log).getValue());
    }

    @Test
    void sleepFromTwoTillSevenIsEnoughToCoverTheNight() {
        // Пример из задания: сон с 2:00 до 7:00 — ночь не бессонная.
        List<SleepingSession> log = sessions(
                session("01.10.25 02:00", "01.10.25 07:00", SleepQuality.GOOD));

        assertEquals(0L, function.apply(log).getValue());
    }

    @Test
    void sessionEndingExactlyAtSixStillCoversTheNight() {
        List<SleepingSession> log = sessions(
                session("01.10.25 23:00", "02.10.25 06:00", SleepQuality.GOOD));

        assertEquals(0L, function.apply(log).getValue());
    }

    @Test
    void sessionStartingExactlyAtSixDoesNotCoverTheNight() {
        List<SleepingSession> log = sessions(
                session("01.10.25 06:00", "01.10.25 11:00", SleepQuality.NORMAL));

        assertEquals(1L, function.apply(log).getValue());
    }

    @Test
    void onlyDaytimeNapMeansNoPotentialNights() {
        // Первая сессия началась после полудня — первой потенциальной ночью считается
        // следующая, но последняя сессия закончилась раньше, поэтому ночей в логе нет.
        List<SleepingSession> log = sessions(
                session("01.10.25 14:30", "01.10.25 15:20", SleepQuality.NORMAL));

        assertEquals(0L, function.apply(log).getValue());
    }

    @Test
    void countsEveryNightInsideLongGap() {
        List<SleepingSession> log = sessions(
                session("01.10.25 22:00", "02.10.25 07:00", SleepQuality.GOOD),
                session("20.10.25 23:00", "21.10.25 07:00", SleepQuality.GOOD));

        // Потенциальные ночи со 02.10 по 21.10; покрыты только 02.10 и 21.10 — остальные 18 бессонные.
        assertEquals(18L, function.apply(log).getValue());
    }

    @Test
    void returnsZeroForEmptyLog() {
        assertEquals(0L, function.apply(List.of()).getValue());
    }
}
