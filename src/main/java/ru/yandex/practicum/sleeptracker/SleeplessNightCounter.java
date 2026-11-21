package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class SleeplessNightCounter implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final String DESCRIPTION = "Количество бессонных ночей";
    private static final LocalTime MIDDLE_OF_DAY = LocalTime.of(12, 0);

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return new SleepAnalysisResult(DESCRIPTION, 0L);
        }

        List<SleepingSession> validSessions = sessions.stream()
                .filter(Objects::nonNull)
                .toList();

        if (validSessions.isEmpty()) {
            return new SleepAnalysisResult(DESCRIPTION, 0L);
        }

        LocalDateTime earliestStart = validSessions.stream()
                .map(SleepingSession::getDateTimeStart)
                .min(LocalDateTime::compareTo)
                .orElseThrow();

        LocalDateTime latestEnd = validSessions.stream()
                .map(SleepingSession::getDateTimeEnd)
                .max(LocalDateTime::compareTo)
                .orElseThrow();

        LocalDate firstNight = resolveFirstNight(earliestStart);
        LocalDate lastNight = resolveLastNight(latestEnd);

        if (firstNight.isAfter(lastNight)) {
            return new SleepAnalysisResult(DESCRIPTION, 0L);
        }

        long sleeplessNights = firstNight.datesUntil(lastNight.plusDays(1))
                .filter(nightDate -> validSessions.stream()
                        .noneMatch(session -> NightSleepFilter.overlapsNight(session, nightDate)))
                .count();

        return new SleepAnalysisResult(DESCRIPTION, sleeplessNights);
    }

    private LocalDate resolveFirstNight(LocalDateTime firstSessionStart) {
        if (firstSessionStart.toLocalTime().isBefore(MIDDLE_OF_DAY)) {
            return firstSessionStart.toLocalDate();
        }
        return firstSessionStart.toLocalDate().plusDays(1);
    }

    private LocalDate resolveLastNight(LocalDateTime lastSessionEnd) {
        if (lastSessionEnd.toLocalTime().equals(LocalTime.MIDNIGHT)) {
            return lastSessionEnd.toLocalDate().minusDays(1);
        }
        return lastSessionEnd.toLocalDate();
    }
}