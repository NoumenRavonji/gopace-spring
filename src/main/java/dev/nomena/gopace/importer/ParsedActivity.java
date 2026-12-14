package dev.nomena.gopace.importer;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ParsedActivity(
        @NotNull Instant startedAt,
        @NotNull @Positive BigDecimal distanceM,
        @NotNull @Positive Integer durationS,
        @Positive Integer elevationGainM,
        @Positive Short avgHr,
        List<ParsedLap> laps
        ) {
}
