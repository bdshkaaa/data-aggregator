package ru.spbpu.oop.aggregator.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import ru.spbpu.oop.aggregator.model.AggregatedRecord;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonStorageTest {

    private Path tempFile;

    @BeforeEach
    void setUp() throws Exception {
        tempFile = Files.createTempFile("test-json-", ".json");
        Files.deleteIfExists(tempFile);
    }

    @AfterEach
    void tearDown() throws Exception {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void saveAndReadOneRecord() throws Exception {
        JsonStorage storage = new JsonStorage(tempFile.toString(), false);
        AggregatedRecord r = new AggregatedRecord(1, "test",
                "2026-01-01T00:00:00+00:00",
                new ObjectMapper().readTree("{\"value\": 42}"));
        storage.save(r);

        List<AggregatedRecord> all = storage.readAll();
        assertEquals(1, all.size());
        assertEquals("test", all.get(0).getSource());
        assertEquals(42, all.get(0).getData().get("value").asInt());
    }

    @Test
    void appendAddsRecords() throws Exception {
        JsonStorage s1 = new JsonStorage(tempFile.toString(), false);
        s1.save(new AggregatedRecord(1, "a", "t1",
                new ObjectMapper().readTree("{\"x\":1}")));
        JsonStorage s2 = new JsonStorage(tempFile.toString(), true);
        s2.save(new AggregatedRecord(2, "b", "t2",
                new ObjectMapper().readTree("{\"x\":2}")));
        assertEquals(2, s2.readAll().size());
    }

    @Test
    void readBySourceFiltersCorrectly() throws Exception {
        JsonStorage s = new JsonStorage(tempFile.toString(), false);
        ObjectMapper m = new ObjectMapper();
        s.save(new AggregatedRecord(1, "a", "t", m.readTree("{}")));
        s.save(new AggregatedRecord(2, "b", "t", m.readTree("{}")));
        s.save(new AggregatedRecord(3, "a", "t", m.readTree("{}")));
        assertEquals(2, s.readBySource("a").size());
    }
}