package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.LongStream;

/**
 * Помощник для работы с «ночами» лога сна. Ночь обозначается датой её утреннего
 * интервала [00:00; 06:00]. Все методы ожидают сессии, упорядоченные по времени
 * начала (как в файле лога).
 */
public final class NightUtils {

    /**
     * Порог полудня: если первая сессия лога началась после 12:00, первой потенциальной
     * ночью для сна считается следующая ночь, иначе — предыдущая (того же дня).
     */
    private static final LocalTime NOON = LocalTime.of(12, 0);

    private NightUtils() {
    }

    /** Дата первой потенциальной ночи для сна, вычисленная по первой сессии лога. */
    public static LocalDate firstNightDate(List<SleepingSession> sessions) {
        LocalDateTime firstStart = sessions.get(0).getStart();
        LocalDate startDate = firstStart.toLocalDate();
        return firstStart.toLocalTime().isAfter(NOON) ? startDate.plusDays(1) : startDate;
    }

    /** Дата последней потенциальной ночи — день, в котором заканчивается последняя сессия лога. */
    public static LocalDate lastNightDate(List<SleepingSession> sessions) {
        return sessions.get(sessions.size() - 1).getEnd().toLocalDate();
    }

    /**
     * Все потенциальные ночи для сна за период логирования: от первой потенциальной
     * ночи до даты окончания последней сессии включительно.
     */
    public static List<LocalDate> nightsInRange(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return List.of();
        }
        LocalDate firstNight = firstNightDate(sessions);
        LocalDate lastNight = lastNightDate(sessions);
        long nightCount = ChronoUnit.DAYS.between(firstNight, lastNight);
        return LongStream.rangeClosed(0, nightCount)
                .mapToObj(firstNight::plusDays)
                .toList();
    }
}
