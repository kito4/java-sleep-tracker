package ru.yandex.practicum.sleeptracker;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;

/**
 * Основной класс приложения анализа сна. Принимает в аргументе командной строки
 * путь к файлу с логом сна, загружает сессии и последовательно запускает все
 * доступные аналитические функции.
 * <p>
 * Чтобы добавить новую аналитику, создайте наследника {@link SleepAnalysisFunction}
 * и добавьте его экземпляр в {@link #ANALYSIS_FUNCTIONS}.
 */
public class SleepTrackerApp {

    /** Список всех доступных аналитических функций. */
    static final List<Function<List<SleepingSession>, SleepAnalysisResult>> ANALYSIS_FUNCTIONS = List.of(
            new TotalSessionsFunction(),
            new MinSessionDurationFunction(),
            new MaxSessionDurationFunction(),
            new AverageSessionDurationFunction(),
            new BadQualitySessionsFunction(),
            new SleeplessNightsFunction(),
            new ChronotypeFunction()
    );

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Укажите путь к файлу с логом сна: java SleepTrackerApp <путь_к_файлу>");
            return;
        }
        List<SleepingSession> sessions;
        try {
            sessions = SleepLogReader.read(Path.of(args[0]));
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл с логом сна: " + e.getMessage());
            return;
        } catch (RuntimeException e) {
            System.out.println("Не удалось разобрать лог сна: " + e.getMessage());
            return;
        }
        ANALYSIS_FUNCTIONS.stream()
                .map(function -> function.apply(sessions))
                .forEach(result -> System.out.println(result.getDescription() + ": " + result.getValue()));
    }
}
