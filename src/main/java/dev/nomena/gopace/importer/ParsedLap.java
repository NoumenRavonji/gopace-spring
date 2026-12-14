package dev.nomena.gopace.importer;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ParsedLap(
        @NotNull Integer lapIndex,
        @NotNull @Positive BigDecimal distanceM,
        @NotNull @Positive Integer durationS,
        @Positive Short avgHr
        ) {
}
