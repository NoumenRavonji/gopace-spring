package dev.nomena.gopace.run;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RunResponse(
        Long id,
        Instant startedAt,
        BigDecimal distanceM,
        Integer durationS,
        Integer elevationGainM,
        Short avgHr,
        RunSource source,
        Instant createdAt,
        List<LapResponse> laps
        ) {

    public static RunResponse from(Run run){
        return new RunResponse(
                run.getId(),
                run.getStartedAt(),
                run.getDistanceM(),
                run.getDurationS(),
                run.getElevationGainM(),
                run.getAvgHr(),
                run.getSource(),
                run.getCreatedAt(),
                run.getLaps().stream().map(LapResponse::from).toList()
        );
    }
}
