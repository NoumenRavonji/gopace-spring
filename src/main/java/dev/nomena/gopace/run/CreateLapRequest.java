package dev.nomena.gopace.run;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateLapRequest(
        @NotNull
        @Positive
        Integer lapIndex,

        @NotNull
        @Positive
        BigDecimal distanceM,

        @NotNull
        @Positive
        Integer durationS,

        @Positive
        Short avgHr
) { }
