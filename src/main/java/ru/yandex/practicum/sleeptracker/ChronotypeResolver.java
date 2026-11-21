package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ChronotypeResolver implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final String DESCRIPTION = "Хронотип пользователя";

    private static final LocalTime LATE_TIME_TO_SLEEP = LocalTime.of(23, 0);
    private static final LocalTime LATE_TIME_TO_WAKEUP = LocalTime.of(9, 0);
    private static final LocalTime EARLY_TIME_TO_SLEEP = LocalTime.of(22, 0);
    private static final LocalTime EARLY_TIME_TO_WAKEUP = LocalTime.of(7, 0);

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return new SleepAnalysisResult(DESCRIPTION, Chronotype.PIGEON);
        }

        Map<LocalDate, List<SleepingSession>> nightsMap = sessions.stream()
                .filter(Objects::nonNull)
                .filter(new NightSleepFilter())
                .collect(Collectors.groupingBy(this::resolveNightDate));

        if (nightsMap.isEmpty()) {
            return new SleepAnalysisResult(DESCRIPTION, Chronotype.PIGEON);
        }

        Map<Chronotype, Long> chronotypeCounts = nightsMap.entrySet().stream()
                .map(entry -> resolveNightChronotype(entry.getKey(), entry.getValue()))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        if (chronotypeCounts.isEmpty()) {
            return new SleepAnalysisResult(DESCRIPTION, Chronotype.PIGEON);
        }

        long maxCount = Collections.max(chronotypeCounts.values());

        List<Chronotype> topChronotypes = chronotypeCounts.entrySet().stream()
                .filter(entry -> entry.getValue() == maxCount)
                .map(Map.Entry::getKey)
                .toList();

        Chronotype result = Chronotype.PIGEON;
        if (topChronotypes.size() == 1) {
            result = topChronotypes.getFirst();
        }

        return new SleepAnalysisResult(DESCRIPTION, result);
    }

    private LocalDate resolveNightDate(SleepingSession session) {
        LocalDate startDate = session.getDateTimeStart().toLocalDate();
        LocalDate endDate = session.getDateTimeEnd().toLocalDate();

        return startDate.datesUntil(endDate.plusDays(1))
                .filter(date -> NightSleepFilter.overlapsNight(session, date))
                .findFirst()
                .orElse(endDate);
    }

    private Chronotype resolveNightChronotype(LocalDate nightDate, List<SleepingSession> nightSessions) {
        LocalDateTime earliestSleep = nightSessions.stream()
                .map(SleepingSession::getDateTimeStart)
                .min(LocalDateTime::compareTo)
                .orElseThrow();

        LocalDateTime latestWakeup = nightSessions.stream()
                .map(SleepingSession::getDateTimeEnd)
                .max(LocalDateTime::compareTo)
                .orElseThrow();

        LocalDate previousDay = nightDate.minusDays(1);

        LocalDateTime owlSleepThreshold = previousDay.atTime(LATE_TIME_TO_SLEEP);
        LocalDateTime owlWakeupThreshold = nightDate.atTime(LATE_TIME_TO_WAKEUP);

        if (earliestSleep.isAfter(owlSleepThreshold) && latestWakeup.isAfter(owlWakeupThreshold)) {
            return Chronotype.OWL;
        }

        LocalDateTime skylarkSleepThreshold = previousDay.atTime(EARLY_TIME_TO_SLEEP);
        LocalDateTime skylarkWakeupThreshold = nightDate.atTime(EARLY_TIME_TO_WAKEUP);

        if (earliestSleep.isBefore(skylarkSleepThreshold) && latestWakeup.isBefore(skylarkWakeupThreshold)) {
            return Chronotype.SKYLARK;
        }

        return Chronotype.PIGEON;
    }
}