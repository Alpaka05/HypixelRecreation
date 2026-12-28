package net.swofty.commons.data;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class SharedReaderJsonFormatTest {

    @Test
    void oneDocumentIsParsedOnceAndItsFieldsStayReadable() {
        SharedReaderJsonFormat format = new SharedReaderJsonFormat();
        byte[] document = "{\"a\":\"1\",\"b\":\"2\"}".getBytes(StandardCharsets.UTF_8);

        assertSame(format.createReader(document), format.createReader(document));
        for (int read = 0; read < 2; read++) {
            assertEquals("1", format.createReader(document).readSection("a").readString());
            assertEquals("2", format.createReader(document).readSection("b").readString());
        }
    }

    @Test
    void aNewVersionOfTheDocumentIsParsedAgain() {
        SharedReaderJsonFormat format = new SharedReaderJsonFormat();
        format.createReader("{\"a\":\"1\"}".getBytes(StandardCharsets.UTF_8));

        assertEquals("2", format.createReader("{\"a\":\"2\"}".getBytes(StandardCharsets.UTF_8)).readSection("a").readString());
    }
}
