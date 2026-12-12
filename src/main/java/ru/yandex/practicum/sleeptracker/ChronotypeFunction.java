package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Определяет хронотип пользователя: сова, жаворонок или голубь.
 * <p>
 * Каждая ночь со сном классифицируется по времени засыпания и пробуждения:
 * «сова» — засыпание после 23:00 и пробуждение после 9:00, «жаворонок» — засыпание
 * до 22:00 и пробуждение до 7:00, иначе «голубь». Бессонные ночи и дневные сессии
 * не учитываются. Пользователю присваивается самый частый тип, а при равенстве
 * голосов — «голубь».
 */
public class ChronotypeFunction extends SleepAnalysisFunction {

    private static final LocalTime OWL_BEDTIME = LocalTime.of(23, 0);
    private static final LocalTime LARK_BEDTIME = LocalTime.of(22, 0);
    private static final LocalTime OWL_WAKE_TIME = LocalTime.of(9, 0);
    private static final LocalTime LARK_WAKE_TIME = LocalTime.of(7, 0);

    public ChronotypeFunction() {
        super("Ваш хронотип");
    }

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        Map<Chronotype, Long> nightsByType = NightUtils.nightsInRange(sessions).stream()
                .map(night -> classifyNight(sessions, night))
                .flatMap(Optional::stream)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return result(mostFrequent(nightsByType));
    }

    /**
     * Классифицирует одну ночь. Пустой Optional возвращается для бессонной ночи —
     * такие ночи в подсчёте не участвуют. Дневные сессии не пересекаются с ночным
     * интервалом, поэтому не учитываются автоматически.
     */
    private Optional<Chronotype> classifyNight(List<SleepingSession> sessions, LocalDate nightDate) {
        List<SleepingSession> nightSessions = sessions.stream()
                .filter(session -> session.overlapsNightInterval(nightDate))
                .toList();
        if (nightSessions.isEmpty()) {
            return Optional.empty();
        }
        // Если за ночь было несколько сессий, засыпанием считаем самое раннее,
        // а пробуждением — самое позднее из них.
        LocalDateTime sleepAt = nightSessions.stream()
                .map(SleepingSession::getStart)
                .min(LocalDateTime::compareTo)
                .orElseThrow();
        LocalDateTime wakeAt = nightSessions.stream()
                .map(SleepingSession::getEnd)
                .max(LocalDateTime::compareTo)
                .orElseThrow();
        return Optional.of(classify(sleepAt, wakeAt, nightDate));
    }

    /**
     * Пороги засыпания сравниваются с вечером предыдущего дня, поэтому засыпание
     * после полуночи (например, в 00:10) считается поздним, а не ранним.
     */
    static Chronotype classify(LocalDateTime sleepAt, LocalDateTime wakeAt, LocalDate nightDate) {
        LocalDateTime owlBedtime = nightDate.minusDays(1).atTime(OWL_BEDTIME);
        LocalDateTime larkBedtime = nightDate.minusDays(1).atTime(LARK_BEDTIME);
        if (sleepAt.isAfter(owlBedtime) && wakeAt.isAfter(nightDate.atTime(OWL_WAKE_TIME))) {
            return Chronotype.OWL;
        }
        if (sleepAt.isBefore(larkBedtime) && wakeAt.isBefore(nightDate.atTime(LARK_WAKE_TIME))) {
            return Chronotype.LARK;
        }
        return Chronotype.DOVE;
    }

    /** Самый частый тип ночи; при равенстве количества, как и при отсутствии данных, — голубь. */
    private static Chronotype mostFrequent(Map<Chronotype, Long> nightsByType) {
        long maxCount = nightsByType.values().stream()
                .max(Long::compareTo)
                .orElse(0L);
        List<Chronotype> leaders = nightsByType.entrySet().stream()
                .filter(entry -> entry.getValue() == maxCount)
                .map(Map.Entry::getKey)
                .toList();
        return leaders.size() == 1 ? leaders.get(0) : Chronotype.DOVE;
    }
}
