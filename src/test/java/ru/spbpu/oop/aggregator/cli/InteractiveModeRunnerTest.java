package ru.spbpu.oop.aggregator.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.spbpu.oop.aggregator.api.ApiClient;
import ru.spbpu.oop.aggregator.api.ApiRegistry;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class InteractiveModeRunnerTest {

    static class FakeClient implements ApiClient {
        @Override public String getName() { return "fake"; }
        @Override public JsonNode fetch() throws Exception {
            return new ObjectMapper().readTree("{\"value\":1}");
        }
    }

    private InputStream originalIn;

    @BeforeEach
    void saveIn() { originalIn = System.in; }

    @AfterEach
    void restoreIn() { System.setIn(originalIn); }

    @Test
    void fullSessionWithStartStopShowExit() throws Exception {
        Path out = Files.createTempFile("interactive-", ".json");
        Files.deleteIfExists(out);

        ApiRegistry registry = new ApiRegistry();
        registry.register(new FakeClient());

        // эмулируем ввод пользователя построчно
        String input = String.join("\n",
                "fake",          // chooseApis
                "json",          // chooseFormat
                "n",             // chooseAppend
                out.toString(),  // chooseFile
                "1",             // threads
                "1",             // interval
                "start",         // запускаем опрос
                "stop",          // останавливаем
                "show all",      // показываем всё
                "show fake",     // показываем по источнику
                "exit"           // выход
        ) + "\n";

        System.setIn(new ByteArrayInputStream(input.getBytes()));

        InteractiveModeRunner runner = new InteractiveModeRunner(registry);
        assertDoesNotThrow(runner::run);

        Files.deleteIfExists(out);
    }

    @Test
    void invalidIntFallsBackToDefault() throws Exception {
        Path out = Files.createTempFile("interactive2-", ".csv");
        Files.deleteIfExists(out);

        ApiRegistry registry = new ApiRegistry();
        registry.register(new FakeClient());

        String input = String.join("\n",
                "fake",
                "csv",
                "y",             // append = true
                out.toString(),
                "notanumber",    // невалидный threads → дефолт
                "abc",           // невалидный interval → дефолт
                "exit"
        ) + "\n";

        System.setIn(new ByteArrayInputStream(input.getBytes()));

        assertDoesNotThrow(() -> new InteractiveModeRunner(registry).run());

        Files.deleteIfExists(out);
    }
}