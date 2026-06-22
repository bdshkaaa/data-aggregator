package ru.spbpu.oop.aggregator.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.spbpu.oop.aggregator.model.AggregatedRecord;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class JsonStorage implements DataStorage {

    private final File file;
    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
    private final Lock lock = new ReentrantLock();

    public JsonStorage(String filePath, boolean append) {
        this.file = new File(filePath);
        if (!append && file.exists() && !file.delete()) {
            throw new RuntimeException("Не удалось очистить файл: " + filePath);
        }
    }

    @Override
    public void save(AggregatedRecord record) {
        lock.lock();
        try {
            List<AggregatedRecord> all = readAll();
            all.add(record);
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, all);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи JSON: " + e.getMessage(), e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<AggregatedRecord> readAll() {
        lock.lock();
        try {
            if (!file.exists() || file.length() == 0) return new ArrayList<>();
            AggregatedRecord[] arr = mapper.readValue(file, AggregatedRecord[].class);
            return new ArrayList<>(List.of(arr));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения JSON: " + e.getMessage(), e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<AggregatedRecord> readBySource(String source) {
        return readAll().stream()
                .filter(r -> r.getSource().equals(source))
                .collect(Collectors.toList());
    }
}