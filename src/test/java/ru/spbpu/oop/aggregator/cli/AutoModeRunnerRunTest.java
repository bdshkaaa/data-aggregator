package ru.spbpu.oop.aggregator.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.spbpu.oop.aggregator.api.ApiClient;
import ru.spbpu.oop.aggregator.api.ApiRegistry;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AutoModeRunnerRunTest {

    static class FakeClient implements ApiClient {
        @Override public String getName() { return "fake"; }
        @Override public JsonNode fetch() throws Exception {
            return new ObjectMapper().readTree("{\"value\":1}");
        }
    }

    @Test
    void runCreatesJsonFile() throws Exception {
        Path out = Files.createTempFile("auto-run-", ".json");
        Files.deleteIfExists(out);

        ApiRegistry registry = new ApiRegistry();
        registry.register(new FakeClient());

        String[] args = {
                "--apis", "fake",
                "--format", "json",
                "--output", out.toString(),
                "--threads", "1",
                "--interval", "1",
                "--duration", "1"
        };

        new AutoModeRunner(registry, args).run();

        assertTrue(Files.exists(out));
        Files.deleteIfExists(out);
    }

    @Test
    void runCreatesCsvFile() throws Exception {
        Path out = Files.createTempFile("auto-run-", ".csv");
        Files.deleteIfExists(out);

        ApiRegistry registry = new ApiRegistry();
        registry.register(new FakeClient());

        String[] args = {
                "--apis", "fake",
                "--format", "csv",
                "--output", out.toString(),
                "--duration", "1"
        };

        new AutoModeRunner(registry, args).run();

        assertTrue(Files.exists(out));
        Files.deleteIfExists(out);
    }
}