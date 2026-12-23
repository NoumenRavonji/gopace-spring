package dev.nomena.gopace.importer;

import org.junit.jupiter.api.Test;

import javax.xml.stream.XMLStreamException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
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

    @Test
    void equateurPoints() throws XMLStreamException {
        // 2 coordinates near Gabon where the Equateur passes
        String gpx = """
        <?xml version="1.0" encoding="UTF-8"?>
        <gpx version="1.1" creator="test"
             xmlns="http://www.topografix.com/GPX/1/1"
             xmlns:gpxtpx="http://www.garmin.com/xmlschemas/TrackPointExtension/v1">
          <trk><trkseg>
            <trkpt lat="0.0" lon="9.45">
              <ele>10.0</ele>
              <time>2026-12-21T06:00:00Z</time>
              <extensions><gpxtpx:TrackPointExtension><gpxtpx:hr>140</gpxtpx:hr></gpxtpx:TrackPointExtension></extensions>
            </trkpt>
            <trkpt lat="0.005" lon="9.45">
              <ele>12.0</ele>
              <time>2026-12-21T06:03:00Z</time>
              <extensions><gpxtpx:TrackPointExtension><gpxtpx:hr>150</gpxtpx:hr></gpxtpx:TrackPointExtension></extensions>
            </trkpt>
          </trkseg></trk>
        </gpx>
        """;
        InputStream in = new ByteArrayInputStream(gpx.getBytes(StandardCharsets.UTF_8));
        List<TrackPoint> points = new GpxParser().readPoints(in);

        assertEquals(2, points.size());
        assertEquals(0.0, points.getFirst().lat());

    }

    @Test
    void noTimeInGpx() throws XMLStreamException {
        // 2 coordinates without time
        String gpx = """
        <?xml version="1.0" encoding="UTF-8"?>
        <gpx version="1.1" creator="test"
             xmlns="http://www.topografix.com/GPX/1/1"
             xmlns:gpxtpx="http://www.garmin.com/xmlschemas/TrackPointExtension/v1">
          <trk><trkseg>
            <trkpt lat="0.0" lon="9.45">
              <ele>10.0</ele>
              <extensions><gpxtpx:TrackPointExtension><gpxtpx:hr>140</gpxtpx:hr></gpxtpx:TrackPointExtension></extensions>
            </trkpt>
            <trkpt lat="0.005" lon="9.45">
              <ele>12.0</ele>
              <extensions><gpxtpx:TrackPointExtension><gpxtpx:hr>150</gpxtpx:hr></gpxtpx:TrackPointExtension></extensions>
            </trkpt>
          </trkseg></trk>
        </gpx>
        """;
        InputStream in = new ByteArrayInputStream(gpx.getBytes(StandardCharsets.UTF_8));
        List<TrackPoint> points = new GpxParser().readPoints(in);

        assertThrows(InvalidActivityFileException.class, () -> new TrackAnalyzer().analyze(points));

    }

    @Test
    void invalidTime() throws XMLStreamException {
        String gpx = """
        <?xml version="1.0" encoding="UTF-8"?>
        <gpx version="1.1" creator="test"
             xmlns="http://www.topografix.com/GPX/1/1"
             xmlns:gpxtpx="http://www.garmin.com/xmlschemas/TrackPointExtension/v1">
          <trk><trkseg>
            <trkpt lat="0.0" lon="9.45">
              <ele>10.0</ele>
              <time>not-a-date</time>
              <extensions><gpxtpx:TrackPointExtension><gpxtpx:hr>140</gpxtpx:hr></gpxtpx:TrackPointExtension></extensions>
            </trkpt>
            <trkpt lat="0.005" lon="9.45">
              <ele>12.0</ele>
              <time>not-a-date</time>
              <extensions><gpxtpx:TrackPointExtension><gpxtpx:hr>150</gpxtpx:hr></gpxtpx:TrackPointExtension></extensions>
            </trkpt>
          </trkseg></trk>
        </gpx>
        """;
        InputStream in = new ByteArrayInputStream(gpx.getBytes(StandardCharsets.UTF_8));

        assertThrows(InvalidActivityFileException.class, () -> new GpxParser().parse(in));
    }


}