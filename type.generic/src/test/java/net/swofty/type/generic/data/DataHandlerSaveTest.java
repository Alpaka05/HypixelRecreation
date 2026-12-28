package net.swofty.type.generic.data;

import net.swofty.type.generic.data.datapoints.DatapointString;
import net.swofty.type.generic.user.HypixelPlayer;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataHandlerSaveTest {
    private static final Map<String, String> STORED = new HashMap<>();
    private static final List<String> WRITES = new ArrayList<>();

    private final StubHandler handler = new StubHandler();

    @BeforeEach
    void loadStoredValues() {
        STORED.clear();
        WRITES.clear();
        STORED.put("FIRST", "\"a\"");
        STORED.put("SECOND", "\"b\"");
        handler.loadBackedData();
    }

    @Test
    void unchangedValuesAreNotWrittenAgain() {
        handler.saveBackedData();

        assertEquals(List.of(), WRITES);
    }

    @Test
    void onlyTheChangedValueIsWritten() {
        ((DatapointString) handler.getDatapoint("SECOND")).value = "changed";

        handler.saveBackedData();
        handler.saveBackedData();

        assertEquals(List.of("SECOND"), WRITES);
        assertEquals("\"changed\"", STORED.get("SECOND"));
    }

    @Test
    void valuesMissingInTheStorageAreWritten() {
        STORED.remove("FIRST");

        handler.saveBackedData();

        assertEquals(List.of("FIRST"), WRITES);
    }

    @Test
    void valuesReplacedInTheStorageAreWritten() {
        STORED.put("FIRST", "\"from another server\"");

        handler.saveBackedData();

        assertEquals("\"a\"", STORED.get("FIRST"));
    }

    private enum Field implements BackedField {
        FIRST, SECOND;

        @Override
        public String readData(DataHandler handler) {
            return STORED.get(name());
        }

        @Override
        public void writeData(DataHandler handler, String serialized) {
            WRITES.add(name());
            STORED.put(name(), serialized);
        }
    }

    private static final class StubHandler extends DataHandler {
        private StubHandler() {
            super(UUID.randomUUID());
            for (Field field : Field.values()) {
                datapoints.put(field.name(), new DatapointString(field.name(), "").setUser(this).setData(field));
            }
        }

        @Override
        public DataHandler fromDocument(Document document) {
            return this;
        }

        @Override
        public Document toDocument() {
            return new Document();
        }

        @Override
        public void runOnLoad(HypixelPlayer player) {
        }

        @Override
        public void runOnSave(HypixelPlayer player) {
        }
    }
}
