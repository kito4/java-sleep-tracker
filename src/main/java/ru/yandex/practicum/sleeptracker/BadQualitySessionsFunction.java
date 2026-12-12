package ru.yandex.practicum.sleeptracker;

import java.util.List;

/** Количество сессий с плохим качеством сна. */
public class BadQualitySessionsFunction extends SleepAnalysisFunction {

    public BadQualitySessionsFunction() {
        super("Количество сессий с плохим качеством сна");
    }

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        long badSessions = sessions.stream()
                .filter(session -> session.getQuality() == SleepQuality.BAD)
                .count();
        return result(badSessions);
    }
}
