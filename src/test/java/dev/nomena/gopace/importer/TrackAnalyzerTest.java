package dev.nomena.gopace.importer;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

        assertThrows(InvalidActivityFileException.class, () -> trackAnalyzer.analyze(points));
    }

    @Test
    void elevationGain_onlyCountsClimbs(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, 100.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(-18.91, 47.50, 120.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt3 = new TrackPoint(-18.92, 47.50, 110.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt4 = new TrackPoint(-18.93, 47.50, 130.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        points.add(pt3);
        points.add(pt4);
        assertEquals(40, TrackAnalyzer.elevationGainM(points));
    }

    @Test
    void elevationGain_noElevation_isNull(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, null, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(-18.91, 47.50, null, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        assertNull(TrackAnalyzer.elevationGainM(points));
    }

    @Test
    void elevationGain_flatRun_isZero(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, 100.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(-18.91, 47.50, 100.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        assertEquals(0, TrackAnalyzer.elevationGainM(points));
    }

    @Test
    void avgHr_fromActivity(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, 100.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(-18.91, 47.50, 120.0, Instant.parse("2026-12-14T06:00:00Z"), null);
        TrackPoint pt3 = new TrackPoint(-18.92, 47.50, 110.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 160);
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        points.add(pt3);
        ParsedActivity activity = new TrackAnalyzer().analyze(points);
        assertEquals((short)150, activity.avgHr());
    }

    @Test
    void avgHr_IgnoreMissingValues(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, 100.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(-18.91, 47.50, 120.0, Instant.parse("2026-12-14T06:00:00Z"), null);
        TrackPoint pt3 = new TrackPoint(-18.92, 47.50, 110.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 160);
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        points.add(pt3);
        assertEquals((short)150, TrackAnalyzer.avgHr(points));
    }

    @Test
    void avgHr_noHr_isNull(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, null, Instant.parse("2026-12-14T06:00:00Z"), null);
        TrackPoint pt2 = new TrackPoint(-18.91, 47.50, null, Instant.parse("2026-12-14T06:00:00Z"), null);
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        assertNull(TrackAnalyzer.avgHr(points));
    }

    @Test
    void laps_splitEveryKilometer(){
        TrackPoint pt1 = new TrackPoint(-18.90, 47.50, 100.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(-18.905, 47.50, 120.0, Instant.parse("2026-12-14T06:03:00Z"), (short) 140);
        TrackPoint pt3 = new TrackPoint(-18.910, 47.50, 110.0, Instant.parse("2026-12-14T06:06:00Z"), (short) 140);
        TrackPoint pt4 = new TrackPoint(-18.915, 47.50, 130.0, Instant.parse("2026-12-14T06:09:00Z"), (short) 140);
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        points.add(pt3);
        points.add(pt4);
        List<ParsedLap> laps = TrackAnalyzer.splitLaps(points);
        assertEquals(1,laps.getFirst().lapIndex());
        assertEquals(2,laps.get(1).lapIndex());

        assertEquals(1112.0, laps.getFirst().distanceM().doubleValue(), 5.0);
        assertEquals(556.0, laps.get(1).distanceM().doubleValue(), 5.0);

        assertEquals(360, laps.get(0).durationS());
        assertEquals(180, laps.get(1).durationS());

    }

    @Test
    void laps_1000boundary(){
        TrackPoint pt1 = new TrackPoint(0.0, 9.45, 100.0, Instant.parse("2026-12-14T06:00:00Z"), (short) 140);
        TrackPoint pt2 = new TrackPoint(0.00899322, 9.45, 120.0, Instant.parse("2026-12-14T06:03:00Z"), (short) 140);
        TrackPoint pt3 = new TrackPoint(0.01798644, 9.45, 110.0, Instant.parse("2026-12-14T06:06:00Z"), (short) 140);
        List<TrackPoint> points = new ArrayList<>();
        points.add(pt1);
        points.add(pt2);
        points.add(pt3);
        List<ParsedLap> laps = TrackAnalyzer.splitLaps(points);
        assertEquals(new BigDecimal("1000.00"), laps.get(0).distanceM());
        assertEquals(new BigDecimal("1000.00"), laps.get(1).distanceM());
        assertEquals(2, laps.size());
    }
}