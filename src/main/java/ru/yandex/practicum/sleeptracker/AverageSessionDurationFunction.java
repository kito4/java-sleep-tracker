package ru.yandex.practicum.sleeptracker;

import java.util.List;

/** Средняя продолжительность сессии сна в минутах (с точностью до одного знака). */
public class AverageSessionDurationFunction extends SleepAnalysisFunction {

    /** На сколько делим при округлении среднего до одного знака после запятой. */
    private static final int DECIMAL_FACTOR = 10;

    public AverageSessionDurationFunction() {
        super("Средняя продолжительность сессии, мин");
    }

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        double average = sessions.stream()
                .mapToLong(SleepingSession::getDurationMinutes)
                .average()
                .orElse(0);
        double roundedAverage = Math.round(average * DECIMAL_FACTOR) / (double) DECIMAL_FACTOR;
        return result(roundedAverage);
    }
}
