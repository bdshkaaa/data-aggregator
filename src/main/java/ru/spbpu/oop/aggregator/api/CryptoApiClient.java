package ru.spbpu.oop.aggregator.api;

import java.util.LinkedHashMap;
import java.util.Map;

public class CryptoApiClient extends HttpApiClient {
    @Override public String getName() { return "coingecko"; }

    @Override protected String baseUrl() {
        return "https://api.coingecko.com/api/v3/simple/price";
    }

    @Override protected Map<String, String> queryParams() {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("ids", "bitcoin,ethereum");
        p.put("vs_currencies", "usd,eur");
        p.put("include_market_cap", "true");
        p.put("include_24hr_change", "true");
        return p;
    }
}