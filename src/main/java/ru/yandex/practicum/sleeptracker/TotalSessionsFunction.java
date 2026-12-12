package ru.yandex.practicum.sleeptracker;

import java.util.List;

/** Общее количество сессий сна за период логирования. */
public class TotalSessionsFunction extends SleepAnalysisFunction {

    public TotalSessionsFunction() {
        super("Общее количество сессий сна за период");
    }

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        return result((long) sessions.size());
    }
}
