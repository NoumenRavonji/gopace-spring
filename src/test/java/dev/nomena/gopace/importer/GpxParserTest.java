package dev.nomena.gopace.importer;

import org.junit.jupiter.api.Test;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GpxParserTest {

    @Test
    void readGpxFromFile() throws IOException {
        try(InputStream in = getClass().getResourceAsStream("/gpx/real/my-run.gpx")){
            assertNotNull(in, "test file is not found");

            List<TrackPoint> points = new GpxParser().readPoints(in);
            ParsedActivity activity = new TrackAnalyzer().analyze(points);

            assertEquals(4560, points.size());
            assertEquals(7400, activity.distanceM().doubleValue(), 150);
            assertNotNull(activity.avgHr());
            assertEquals(4200, activity.durationS(), 60); // ˜1h10 moving time +- 1min
            assertEquals(8, activity.laps().size());
            assertEquals(Instant.parse("2026-12-16T02:32:57Z"), activity.startedAt());
        } catch (XMLStreamException e) {
            throw new RuntimeException(e);
        }
    }


}