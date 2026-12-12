package ru.yandex.practicum.sleeptracker;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Базовый класс аналитической функции трекера сна. Функция принимает список сессий
 * сна и возвращает {@link SleepAnalysisResult} — описание плюс вычисленное значение.
 * <p>
 * Чтобы добавить новую функцию, достаточно унаследоваться от этого класса,
 * реализовать {@link #apply(List)} и добавить экземпляр в список функций
 * {@link SleepTrackerApp#ANALYSIS_FUNCTIONS}.
 */
public abstract class SleepAnalysisFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private final String description;

    protected SleepAnalysisFunction(String description) {
        this.description = Objects.requireNonNull(description, "description");
    }

    /** Человекочитаемое описание того, что именно считает функция. */
    public String getDescription() {
        return description;
    }

    /** Создаёт результат функции, подставляя её описание. */
    protected SleepAnalysisResult result(Object value) {
        return new SleepAnalysisResult(description, value);
    }
}
