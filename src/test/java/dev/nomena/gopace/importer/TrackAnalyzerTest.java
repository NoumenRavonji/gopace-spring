package dev.nomena.gopace.importer;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrackAnalyzerTest {

    @Test
    void distance_twoPoints(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, 0.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(-18.91, 47.50, 0.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        double result = TrackAnalyzer.distanceMeters(pt1, pt2);

        assertEquals(1112.0, result, 5.0);
    }

    @Test
    void duration_tenMinutes(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, 0.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(-18.91, 47.50, 0.0, Instant.parse("2026-12-14T06:10:00Z"), (short) 140);
        TrackAnalyzer trackAnalyzer = new TrackAnalyzer();
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        ParsedActivity result = trackAnalyzer.analyze(points);

        assertEquals(600, result.durationS(), 5.0);
    }

    @Test
    void lessThanTwoPoints_throws(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, 0.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackAnalyzer trackAnalyzer = new TrackAnalyzer();
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);

        assertThrows(IllegalArgumentException.class, () -> trackAnalyzer.analyze(points));
    }
}