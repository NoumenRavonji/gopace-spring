package dev.nomena.gopace.importer;

import java.io.InputStream;

public interface ActivityParser {
    boolean supports(String filename);
    ParsedActivity parse(InputStream in);
}
