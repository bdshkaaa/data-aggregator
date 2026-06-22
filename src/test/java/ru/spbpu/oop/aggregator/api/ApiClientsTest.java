package ru.spbpu.oop.aggregator.api;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ApiClientsTest {

    @Test
    void weatherClient() {
        WeatherApiClient c = new WeatherApiClient();
        assertEquals("open_meteo", c.getName());
        Map<String, String> p = c.queryParams();
        assertEquals("59.93", p.get("latitude"));
        assertEquals("30.31", p.get("longitude"));
        assertTrue(p.containsKey("current"));
    }

    @Test
    void cryptoClient() {
        CryptoApiClient c = new CryptoApiClient();
        assertEquals("coingecko", c.getName());
        Map<String, String> p = c.queryParams();
        assertEquals("bitcoin,ethereum", p.get("ids"));
        assertEquals("usd,eur", p.get("vs_currencies"));
    }

    @Test
    void exchangeRateClient() {
        ExchangeRateApiClient c = new ExchangeRateApiClient();
        assertEquals("exchangerate", c.getName());
        Map<String, String> p = c.queryParams();
        assertEquals("USD", p.get("base"));
        assertEquals("RUB,EUR,CNY", p.get("symbols"));
    }
}