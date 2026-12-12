package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.night;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.session;
import static ru.yandex.practicum.sleeptracker.SleepTestUtils.sessions;

class ChronotypeFunctionTest {

    private final ChronotypeFunction function = new ChronotypeFunction();

    @Test
    void detectsOwlWhenBedtimesAreLateAndWaketimesAreLate() {
        List<SleepingSession> log = sessions(
                night("23.10.25 23:30", "24.10.25 09:30"),
                night("24.10.25 23:40", "25.10.25 09:45"));

        SleepAnalysisResult result = function.apply(log);

        assertEquals(Chronotype.OWL, result.getValue());
        assertEquals("Ваш хронотип", result.getDescription());
    }

    @Test
    void detectsLarkWhenBedtimesAreEarlyAndWaketimesAreEarly() {
        List<SleepingSession> log = sessions(
                night("21.10.25 21:00", "22.10.25 06:30"),
                night("22.10.25 21:00", "23.10.25 06:30"));

        assertEquals(Chronotype.LARK, function.apply(log).getValue());
    }

    @Test
    void detectsDoveForMiddleSchedule() {
        List<SleepingSession> log = sessions(
                night("21.10.25 22:30", "22.10.25 07:30"),
                night("22.10.25 22:30", "23.10.25 07:30"));

        assertEquals(Chronotype.DOVE, function.apply(log).getValue());
    }

    @Test
    void tieBetweenTypesMeansDove() {
        List<SleepingSession> log = sessions(
                night("21.10.25 23:30", "22.10.25 09:30"),   // сова
                night("22.10.25 21:00", "23.10.25 06:30"));  // жаворонок

        assertEquals(Chronotype.DOVE, function.apply(log).getValue());
    }

    @Test
    void mostFrequentTypeWins() {
        List<SleepingSession> log = sessions(
                night("21.10.25 21:00", "22.10.25 06:30"),   // жаворонок
                night("22.10.25 21:00", "23.10.25 06:30"),   // жаворонок
                night("23.10.25 23:30", "24.10.25 09:30"));  // сова

        assertEquals(Chronotype.LARK, function.apply(log).getValue());
    }

    @Test
    void daytimeSessionsAreIgnored() {
        List<SleepingSession> log = sessions(
                night("21.10.25 23:30", "22.10.25 09:30"),
                session("22.10.25 14:00", "22.10.25 15:00", SleepQuality.NORMAL));

        assertEquals(Chronotype.OWL, function.apply(log).getValue());
    }

    @Test
    void sleeplessNightsAreIgnored() {
        List<SleepingSession> log = sessions(
                night("23.10.25 23:30", "24.10.25 09:30"),
                // Ночь 25.10 пользователь не спал совсем.
                night("25.10.25 23:40", "26.10.25 09:40"));

        assertEquals(Chronotype.OWL, function.apply(log).getValue());
    }

    @Test
    void bedtimesAndWaketimesExactlyAtThresholdsAreNotOwl() {
        List<SleepingSession> log = sessions(
                night("21.10.25 23:00", "22.10.25 09:00"));

        assertEquals(Chronotype.DOVE, function.apply(log).getValue());
    }

    @Test
    void bedtimesAndWaketimesExactlyAtThresholdsAreNotLark() {
        List<SleepingSession> log = sessions(
                night("21.10.25 22:00", "22.10.25 07:00"));

        assertEquals(Chronotype.DOVE, function.apply(log).getValue());
    }

    @Test
    void bedtimeAfterMidnightCountsAsLateAndNotAsEarly() {
        // Засыпание в 00:10 — это поздний отбой, поэтому ночь не может быть «жаворонком».
        List<SleepingSession> log = sessions(
                night("24.10.25 00:10", "24.10.25 06:20"));

        assertEquals(Chronotype.DOVE, function.apply(log).getValue());
    }

    @Test
    void bedtimeAfterMidnightCanStillBeOwl() {
        List<SleepingSession> log = sessions(
                night("24.10.25 00:30", "24.10.25 10:30"));

        assertEquals(Chronotype.OWL, function.apply(log).getValue());
    }

    @Test
    void fragmentedSleepUsesEarliestBedtimeAndLatestWaketime() {
        List<SleepingSession> log = sessions(
                night("23.10.25 23:05", "24.10.25 03:00"),
                night("24.10.25 05:00", "24.10.25 09:30"));

        assertEquals(Chronotype.OWL, function.apply(log).getValue());
    }

    @Test
    void logWithoutFullNightsDefaultsToDove() {
        List<SleepingSession> log = sessions(
                session("01.10.25 14:30", "01.10.25 15:20", SleepQuality.NORMAL));

        assertEquals(Chronotype.DOVE, function.apply(log).getValue());
    }

    @Test
    void emptyLogDefaultsToDove() {
        assertEquals(Chronotype.DOVE, function.apply(List.of()).getValue());
    }
}
