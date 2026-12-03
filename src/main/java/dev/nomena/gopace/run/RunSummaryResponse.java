package dev.nomena.gopace.run;

import java.math.BigDecimal;
import java.time.Instant;

public record RunSummaryResponse(
        Long id,
        Instant startedAt,
        BigDecimal distanceM,
        Integer durationS,
        Short avgHr,
        RunSource source
        ) {

    public static RunSummaryResponse from(Run run){
        return new RunSummaryResponse(
                run.getId(),
                run.getStartedAt(),
                run.getDistanceM(),
                run.getDurationS(),
                run.getAvgHr(),
                run.getSource()
        );
    }
}
