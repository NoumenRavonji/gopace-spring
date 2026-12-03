package dev.nomena.gopace.run;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CreateRunRequest(
        @NotNull
        @PastOrPresent
        Instant startedAt,

        @NotNull
        @Positive
        BigDecimal distanceM,

        @NotNull
        @Positive
        Integer durationS,

        @PositiveOrZero
        Integer elevationGainM,

        @Positive
        Short avgHr,

        @NotNull
        RunSource source,

        @Valid
        List<CreateLapRequest> laps
) {
}
