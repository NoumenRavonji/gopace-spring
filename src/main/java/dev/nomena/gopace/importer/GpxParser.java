package dev.nomena.gopace.importer;

import org.springframework.stereotype.Component;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class GpxParser implements ActivityParser{
    @Override
    public boolean supports(String filename) {
        return filename.toLowerCase().endsWith(".gpx");
    }

    @Override
    public ParsedActivity parse(InputStream in) {
        List<TrackPoint> points;
        try {
            points = this.readPoints(in);
        } catch (XMLStreamException | NumberFormatException | DateTimeParseException e) {
            throw new InvalidActivityFileException("Invalid GPX file", e);
        }
        return new TrackAnalyzer().analyze(points);
    }

    public List<TrackPoint> readPoints(InputStream in) throws XMLStreamException {
        List<TrackPoint> points = new ArrayList<>();
        XMLInputFactory factory = XMLInputFactory.newInstance();

        // Security best practices: prevent XXE attacks,
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);

        XMLStreamReader reader = factory.createXMLStreamReader(in);

        double lat = 0;
        double lon = 0;
        Double ele = null;
        Instant time = null;
        Short hr = null;
        String currentElement = "";
        boolean inTrkpt = false;
        while(reader.hasNext()){
            int event = reader.next();
            switch (event){
                case XMLStreamConstants.START_ELEMENT -> {
                    currentElement = reader.getLocalName();
                    if("trkpt".equals(currentElement)){
                        inTrkpt = true;
                        lat = Double.parseDouble(reader.getAttributeValue(null, "lat"));
                        lon = Double.parseDouble(reader.getAttributeValue(null, "lon"));
                        ele = null;
                        time = null;
                        hr = null;
                    }
                }
                case XMLStreamConstants.CHARACTERS ->  {
                    String text = reader.getText().trim();
                    if(!text.isEmpty() && inTrkpt){
                        switch (currentElement){
                            case "ele" -> ele = Double.parseDouble(text);
                            case "time" -> time = Instant.parse(text);
                            case "hr" -> hr = Short.parseShort(text);
                        }
                    }
                }
                case XMLStreamConstants.END_ELEMENT -> {
                    if("trkpt".equals(reader.getLocalName())){
                        points.add(new TrackPoint(lat, lon, ele, time, hr));
                        inTrkpt = false;
                    }
                    currentElement = "";
                }
            }
        }

        reader.close();
        return points;

    }
}
