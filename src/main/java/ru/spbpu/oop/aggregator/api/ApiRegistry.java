package ru.spbpu.oop.aggregator.api;

import java.util.*;

public class ApiRegistry {
    //LinkedHashMap сохраняет порядок регистрации
    private final Map<String, ApiClient> clients = new LinkedHashMap<>(); //ключ - getName значение - сам клиент

    //добавляем клиент в реестр
    public void register(ApiClient client) {
        clients.put(client.getName(), client);
    }

    //ищем клиента по имени
    public ApiClient get(String name) {
        ApiClient c = clients.get(name);
        if (c == null) throw new NoSuchElementException("Нет такого API: " + name);
        return c;
    }

    //Возвращаем набор имён всех зарегистрированных API
    public Set<String> names() {
        return Collections.unmodifiableSet(clients.keySet()); //unmodifiableSet - Читать можно, менять нельзя
    }


    // Единственное место где перечислены все доступные API.
    // Main вызывает именно этот метод.
    public static ApiRegistry createDefault() {
        ApiRegistry r = new ApiRegistry();
        r.register(new WeatherApiClient());
        r.register(new CryptoApiClient());
        r.register(new ExchangeRateApiClient());
        return r;
    }
}