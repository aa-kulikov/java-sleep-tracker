package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class AverageSleepingTimeCalculator implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final String DESCRIPTION = "Средняя продолжительность сна";

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return new SleepAnalysisResult(DESCRIPTION, 0.0);
        }

        double averageDuration = sessions.stream()
                .filter(Objects::nonNull)
                .map(SleepingSession::getDuration)
                .mapToLong(Duration::toMinutes)
                .average()
                .orElse(0L);

        return new SleepAnalysisResult(DESCRIPTION, averageDuration);
    }
}