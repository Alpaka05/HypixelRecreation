package net.swofty.commons.data;

import net.swofty.data.DataReader;
import net.swofty.data.format.JsonFormat;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Parses a document once for all of its fields. The data library asks for a new reader per field. */
final class SharedReaderJsonFormat extends JsonFormat {
    private final Map<byte[], DataReader> readers = Collections.synchronizedMap(new WeakHashMap<>());

    @Override
    public DataReader createReader(byte[] data) {
        DataReader reader = readers.get(data);
        if (reader == null) {
            reader = super.createReader(data);
            readers.put(data, reader);
        }
        return reader;
    }
}
