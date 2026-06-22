package ru.spbpu.oop.aggregator.api;

import java.util.LinkedHashMap;
import java.util.Map;

public class WeatherApiClient extends HttpApiClient {
    @Override public String getName() { return "open_meteo"; }

    @Override protected String baseUrl() {
        return "https://api.open-meteo.com/v1/forecast";
    }

    @Override protected Map<String, String> queryParams() {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("latitude", "59.93");
        p.put("longitude", "30.31");
        p.put("current", "temperature_2m,wind_speed_10m");
        return p;
    }
}