package dev.nomena.gopace.importer;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

public class TrackAnalyzer {
    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    public ParsedActivity analyze(List<TrackPoint> points){
        if(points == null || points.size() < 2){
            throw new InvalidActivityFileException("Run File should have at least 2 points");
        }
        if(points.stream().anyMatch(p -> p.time() == null)){
            throw  new InvalidActivityFileException("GPX points must have timestamps");
        }
        Instant startedAt = points.getFirst().time();
        double distanceM = 0;
        int durationS = 0;
        Integer elevationGainM = TrackAnalyzer.elevationGainM(points);
        Short avgHr = TrackAnalyzer.avgHr(points);
        List<ParsedLap> laps = TrackAnalyzer.splitLaps(points);
        for (int i = 1; i < points.size(); i++) {
            TrackPoint point1 = points.get(i - 1);
            TrackPoint point2 = points.get(i);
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
                BigDecimal.valueOf(distanceM).setScale(2, RoundingMode.HALF_UP),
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

    static Integer elevationGainM(List<TrackPoint> points){
        double gainM = 0;
        if(points == null || points.size() <= 1){
            return null;
        }
        //no elevation data
        if(points.stream().map(TrackPoint::ele).allMatch(Objects::isNull)){
            return null;
        }
        for (int i = 1; i < points.size(); i++) {
            TrackPoint point1 = points.get(i - 1);
            TrackPoint point2 = points.get(i);
            if(point1.ele() != null && point2.ele() != null  &&  point2.ele() > point1.ele()){
                gainM += point2.ele() - point1.ele();
            }
        }
        return (int) Math.round(gainM);
    }

    static Short avgHr(List<TrackPoint> points){
        OptionalDouble avgHr = points.stream()
                .map(TrackPoint::hr)
                .filter(Objects::nonNull)
                .mapToInt(Short::intValue)
                .average();
        if(avgHr.isEmpty()){
            return null;
        }
        return (short) Math.round(avgHr.getAsDouble());
    }

    static List<ParsedLap> splitLaps(List<TrackPoint> points){
        List<ParsedLap> laps = new ArrayList<>();
        if(points == null || points.size() <= 1){
            return List.of();
        }
        int lapIndex = 1;
        BigDecimal distanceM = BigDecimal.valueOf(0);
        int durationS = 0;
        Short avgHr = null;
        int startIndex = 0;
        for (int i = 1; i < points.size(); i++) {
            TrackPoint point1 = points.get(i - 1);
            TrackPoint point2 = points.get(i);
            distanceM = distanceM.add(BigDecimal.valueOf(distanceMeters(point1, point2)));
            if(distanceM.compareTo(BigDecimal.valueOf(1000)) >= 0){
                avgHr = avgHr(points.subList(startIndex, i));
                durationS = (int) Duration.between( points.get(startIndex).time(), point2.time()).toSeconds();
                startIndex = i;
                laps.add(new ParsedLap(lapIndex, distanceM.setScale(2, RoundingMode.HALF_UP), durationS, avgHr));
                lapIndex++;
                distanceM = BigDecimal.valueOf(0);
            }
        }
        if(distanceM.doubleValue() > 0){
            int lastIndex = points.size() - 1;
            TrackPoint point2 = points.getLast();
            durationS = (int) Duration.between( points.get(startIndex).time(), point2.time()).toSeconds();
            avgHr = avgHr(points.subList(startIndex, lastIndex));
            laps.add(new ParsedLap(lapIndex, distanceM.setScale(2, RoundingMode.HALF_UP), durationS, avgHr));

        }

        return laps;
    }
}
