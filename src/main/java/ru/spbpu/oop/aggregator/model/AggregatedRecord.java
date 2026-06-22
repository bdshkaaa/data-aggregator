package ru.spbpu.oop.aggregator.model;

import com.fasterxml.jackson.databind.JsonNode;

public class AggregatedRecord {
    private int id;
    private String source;
    private String timestamp;
    private JsonNode data;

    //ОБЯЗАТЕЛЕН для Jackson.
    // Когда Jackson десериализует JSON из файла обратно в объект,
    // он создаёт объект через пустой конструктор, затем вызывает сеттеры.
    public AggregatedRecord() {}

    public AggregatedRecord(int id, String source, String timestamp, JsonNode data) {
        this.id = id;
        this.source = source;
        this.timestamp = timestamp;
        this.data = data;
    }

    public int getId()             { return id; }
    public String getSource()      { return source; }
    public String getTimestamp()   { return timestamp; }
    public JsonNode getData()      { return data; }

    public void setId(int id)                  { this.id = id; }
    public void setSource(String source)       { this.source = source; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public void setData(JsonNode data)         { this.data = data; }
}