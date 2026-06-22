package ru.spbpu.oop.aggregator.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import ru.spbpu.oop.aggregator.model.AggregatedRecord;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvStorageTest {

    private Path tempFile;

    @BeforeEach
    void setUp() throws Exception {
        tempFile = Files.createTempFile("test-csv-", ".csv");
        Files.deleteIfExists(tempFile);
    }

    @AfterEach
    void tearDown() throws Exception {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void saveAndReadCsv() throws Exception {
        CsvStorage s = new CsvStorage(tempFile.toString(), false);
        s.save(new AggregatedRecord(1, "src1", "ts",
                new ObjectMapper().readTree("{\"a\":1}")));
        List<AggregatedRecord> all = s.readAll();
        assertEquals(1, all.size());
        assertEquals("src1", all.get(0).getSource());
    }

    @Test
    void csvHeaderIsWritten() throws Exception {
        new CsvStorage(tempFile.toString(), false);
        String content = Files.readString(tempFile);
        assertTrue(content.startsWith("id,source,timestamp,data"));
    }
}