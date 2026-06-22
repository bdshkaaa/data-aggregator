package ru.spbpu.oop.aggregator.service;

import ru.spbpu.oop.aggregator.api.ApiClient;
import ru.spbpu.oop.aggregator.api.ApiRegistry;
import ru.spbpu.oop.aggregator.model.AggregatedRecord;
import ru.spbpu.oop.aggregator.storage.DataStorage;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

//AggregatorService — сердце бизнес-логики.
// Знает про ApiRegistry и DataStorage, но НЕ знает про потоки, CLI и расписание.

public class AggregatorService {

    private final ApiRegistry registry;
    private final DataStorage storage;
    private final AtomicInteger idCounter;

    public AggregatorService(ApiRegistry registry, DataStorage storage) {
        this.registry = registry;
        this.storage = storage;
        // Стартовый id = максимум из уже сохранённых + 1
        int start = storage.readAll().stream().mapToInt(AggregatedRecord::getId).max().orElse(0);
        this.idCounter = new AtomicInteger(start);
    }

    public void collectOnce(String apiName) throws Exception {
        ApiClient client = registry.get(apiName);
        var data = client.fetch();
        AggregatedRecord record = new AggregatedRecord(
                idCounter.incrementAndGet(),
                client.getName(),
                OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                data
        );
        storage.save(record);
    }


    //оправшивает все апи из списка а если одно из них падает с ошибкой, то логирует ошибку и продолжает работу с другими апи
    public void collectAll(List<String> apis) {
        for (String api : apis) {
            try {
                collectOnce(api);
            } catch (Exception e) {
                System.err.println("Ошибка опроса " + api + ": " + e.getMessage());
            }
        }
    }
}