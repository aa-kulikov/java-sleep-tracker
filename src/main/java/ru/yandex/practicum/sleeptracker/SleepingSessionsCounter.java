package ru.yandex.practicum.sleeptracker;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class SleepingSessionsCounter implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final String DESCRIPTION = "Общее количество сессий сна";

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null) {
            return new SleepAnalysisResult(DESCRIPTION, 0L);
        }

        long numberOfSleepingSessions = sessions.stream()
                .filter(Objects::nonNull)
                .count();

        return new SleepAnalysisResult(DESCRIPTION, numberOfSleepingSessions);
    }
}