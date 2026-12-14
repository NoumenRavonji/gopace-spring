package dev.nomena.gopace.importer;

import java.time.Instant;

public record TrackPoint(
        double lat,
        double lon,
        Double ele,
        Instant time,
        Short hr
) {

}
