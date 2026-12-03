package dev.nomena.gopace.run;


import java.math.BigDecimal;

public record LapResponse(
        Integer lapIndex,
        BigDecimal distanceM,
        Integer durationS,
        Short avgHr
        ) {
    public static LapResponse from(Lap lap){
        return new LapResponse(
                lap.getLapIndex(),
                lap.getDistanceM(),
                lap.getDurationS(),
                lap.getAvgHr()
        );
    }
}
