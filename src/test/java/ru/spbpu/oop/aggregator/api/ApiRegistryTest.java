package ru.spbpu.oop.aggregator.api;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class ApiRegistryTest {

    static class FakeClient implements ApiClient {
        @Override public String getName() { return "fake"; }
        @Override public JsonNode fetch() { return null; }
    }

    @Test
    void registerAndGet() {
        ApiRegistry r = new ApiRegistry();
        FakeClient c = new FakeClient();
        r.register(c);
        assertSame(c, r.get("fake"));
        assertTrue(r.names().contains("fake"));
    }

    @Test
    void missingThrows() {
        ApiRegistry r = new ApiRegistry();
        assertThrows(NoSuchElementException.class, () -> r.get("nope"));
    }

    @Test
    void defaultRegistryHasThreeApis() {
        ApiRegistry r = ApiRegistry.createDefault();
        assertEquals(3, r.names().size());
        assertTrue(r.names().contains("open_meteo"));
        assertTrue(r.names().contains("coingecko"));
        assertTrue(r.names().contains("exchangerate"));
    }
}