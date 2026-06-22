package ru.spbpu.oop.aggregator.api;

import java.util.LinkedHashMap;
import java.util.Map;

public class ExchangeRateApiClient extends HttpApiClient {
    @Override public String getName() { return "exchangerate"; }

    @Override protected String baseUrl() {
        return "https://api.frankfurter.app/latest";
    }

    @Override protected Map<String, String> queryParams() {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("base", "USD");
        p.put("symbols", "RUB,EUR,CNY");
        return p;
    }
}