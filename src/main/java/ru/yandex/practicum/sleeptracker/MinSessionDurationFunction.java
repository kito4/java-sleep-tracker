package ru.yandex.practicum.sleeptracker;

import java.util.List;

/** Минимальная продолжительность сессии сна в минутах. */
public class MinSessionDurationFunction extends SleepAnalysisFunction {

    public MinSessionDurationFunction() {
        super("Минимальная продолжительность сессии, мин");
    }

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        long minDuration = sessions.stream()
                .mapToLong(SleepingSession::getDurationMinutes)
                .min()
                .orElse(0);
        return result(minDuration);
    }
}
