package ru.yandex.practicum.sleeptracker;

import java.util.Objects;

/**
 * Обёртка результата аналитической функции: текстовое описание того, что именно
 * посчитано, плюс само вычисленное значение.
 */
public class SleepAnalysisResult {

    private final String description;
    private final Object value;

    public SleepAnalysisResult(String description, Object value) {
        this.description = Objects.requireNonNull(description, "description");
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public Object getValue() {
        return value;
    }
}
