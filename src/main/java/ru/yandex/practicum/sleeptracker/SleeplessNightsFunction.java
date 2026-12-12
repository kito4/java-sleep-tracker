package ru.yandex.practicum.sleeptracker;

import java.util.List;

/**
 * Количество бессонных ночей за период логирования. Бессонной считается ночь,
 * с утренним интервалом [00:00; 06:00] которой не пересекается ни одна сессия сна.
 */
public class SleeplessNightsFunction extends SleepAnalysisFunction {

    public SleeplessNightsFunction() {
        super("Количество бессонных ночей");
    }

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        long sleeplessNights = NightUtils.nightsInRange(sessions).stream()
                .filter(night -> sessions.stream()
                        .noneMatch(session -> session.overlapsNightInterval(night)))
                .count();
        return result(sleeplessNights);
    }
}
