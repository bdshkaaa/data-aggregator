package ru.spbpu.oop.aggregator.api;

import com.fasterxml.jackson.databind.JsonNode;

public interface ApiClient {

    String getName(); //уникальный идентификатор API

    JsonNode fetch() throws Exception; //метод делает HTTP-запрос и возвращает json как JsonNode

    // исключения для ошибок на сервере
}
