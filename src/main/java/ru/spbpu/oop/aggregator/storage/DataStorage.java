package ru.spbpu.oop.aggregator.storage;

import ru.spbpu.oop.aggregator.model.AggregatedRecord;

import java.util.List;

// хранилище агрегированных записей

public interface DataStorage {
    void save(AggregatedRecord record);
    List<AggregatedRecord> readAll();
    List<AggregatedRecord> readBySource(String source);
}