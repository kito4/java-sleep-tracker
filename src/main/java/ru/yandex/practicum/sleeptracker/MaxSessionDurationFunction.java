package ru.yandex.practicum.sleeptracker;

import java.util.List;

/** Максимальная продолжительность сессии сна в минутах. */
public class MaxSessionDurationFunction extends SleepAnalysisFunction {

    public MaxSessionDurationFunction() {
        super("Максимальная продолжительность сессии, мин");
    }

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        long maxDuration = sessions.stream()
                .mapToLong(SleepingSession::getDurationMinutes)
                .max()
                .orElse(0);
        return result(maxDuration);
    }
}
