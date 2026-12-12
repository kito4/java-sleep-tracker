package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/** Одна сессия сна из лога умных часов: засыпание, пробуждение и качество сна. */
public class SleepingSession {

    /** Ночной интервал, по которому определяются бессонные ночи: с 00:00 до 06:00. */
    public static final LocalTime NIGHT_INTERVAL_START = LocalTime.MIN;
    public static final LocalTime NIGHT_INTERVAL_END = LocalTime.of(6, 0);

    private final LocalDateTime start;
    private final LocalDateTime end;
    private final SleepQuality quality;

    public SleepingSession(LocalDateTime start, LocalDateTime end, SleepQuality quality) {
        this.start = Objects.requireNonNull(start, "start");
        this.end = Objects.requireNonNull(end, "end");
        this.quality = Objects.requireNonNull(quality, "quality");
        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "Сессия сна не может заканчиваться раньше, чем началась: " + start + " -> " + end);
        }
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public SleepQuality getQuality() {
        return quality;
    }

    /** Продолжительность сессии в минутах. */
    public long getDurationMinutes() {
        return Duration.between(start, end).toMinutes();
    }

    /** Пересекается ли сессия с ночным интервалом [00:00; 06:00) указанной даты. */
    public boolean overlapsNightInterval(LocalDate nightDate) {
        LocalDateTime nightStart = nightDate.atTime(NIGHT_INTERVAL_START);
        LocalDateTime nightEnd = nightDate.atTime(NIGHT_INTERVAL_END);
        return start.isBefore(nightEnd) && end.isAfter(nightStart);
    }

    @Override
    public String toString() {
        return "SleepingSession{start=" + start + ", end=" + end + ", quality=" + quality + '}';
    }
}
