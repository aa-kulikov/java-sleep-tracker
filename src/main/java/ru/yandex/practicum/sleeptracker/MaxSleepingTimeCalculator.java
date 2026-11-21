package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class MaxSleepingTimeCalculator implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final String DESCRIPTION = "Максимальная продолжительность сна";

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return new SleepAnalysisResult(DESCRIPTION, 0L);
        }

        long maxDuration = sessions.stream()
                .filter(Objects::nonNull)
                .map(SleepingSession::getDuration)
                .map(Duration::toMinutes)
                .max(Long::compareTo)
                .orElse(0L);

        return new SleepAnalysisResult(DESCRIPTION, maxDuration);
    }
}