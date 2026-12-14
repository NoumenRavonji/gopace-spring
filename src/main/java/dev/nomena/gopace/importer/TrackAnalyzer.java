package dev.nomena.gopace.importer;


import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class TrackAnalyzer {
    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    public ParsedActivity analyze(List<TrackPoint> points){
        if(points == null || points.size() < 2){
            throw new IllegalArgumentException();
        }
        Instant startedAt = points.getFirst().time();
        double distanceM = 0;
        int durationS = 0;
        Integer elevationGainM = null;
        Short avgHr = null;
        List<ParsedLap> laps = new ArrayList<>();
        for (int i = 1; i < points.size(); i++) {
            TrackPoint point1 = points.get(i - 1);
            TrackPoint point2 = points.get(i);
            if(startedAt == null){
                startedAt = point1.time();
            }
            double segmentMeters = distanceMeters(point1, point2);
            distanceM += segmentMeters;

            if (point1.time() != null && point2.time() != null) {
                int segmentSec = Math.toIntExact(Duration.between(point1.time(), point2.time()).getSeconds());
                // Count as moving if speed > 0.3 m/s (~1 km/h) to filter GPS drift while stopped
                if (segmentSec > 0 && (segmentMeters / segmentSec) > 0.3) {
                    durationS += segmentSec;
                }
            }
        }

        return new ParsedActivity(
                startedAt,
                BigDecimal.valueOf(distanceM),
                durationS,
                elevationGainM,
                avgHr,
                laps
        );
    }

    static double distanceMeters(TrackPoint pt1, TrackPoint pt2){
        double lat1 = pt1.lat();
        double lat2 = pt2.lat();
        double lon1 = pt1.lon();
        double lon2 = pt2.lon();
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double rLat1 = Math.toRadians(lat1);
        double rLat2 = Math.toRadians(lat2);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(rLat1) * Math.cos(rLat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c;
    }
}
