package ru.spbpu.oop.aggregator.storage;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.spbpu.oop.aggregator.model.AggregatedRecord;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class CsvStorage implements DataStorage {

    private static final String[] BASE_HEADERS =
            {"id", "source", "timestamp", "data"};
    private final ObjectMapper mapper = new ObjectMapper();
    private final File file;
    private final Lock lock = new ReentrantLock();

    public CsvStorage(String filePath, boolean append) {
        this.file = new File(filePath);
        try {
            if (!append || !file.exists()) {
                try (BufferedWriter bw = Files.newBufferedWriter(
                        file.toPath(), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING)) {
                    bw.write(String.join(",", BASE_HEADERS));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Не удалось инициализировать CSV: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void save(AggregatedRecord record) {
        lock.lock();
        try (BufferedWriter bw = Files.newBufferedWriter(
                file.toPath(), StandardCharsets.UTF_8,
                StandardOpenOption.APPEND)) {
            String json = mapper.writeValueAsString(record.getData());
            bw.write(record.getId() + "," + record.getSource() + ","
                    + record.getTimestamp() + ","
                    + escape(json));
            bw.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи CSV: " + e.getMessage(), e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<AggregatedRecord> readAll() {
        lock.lock();
        try {
            if (!file.exists()) return new ArrayList<>();
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            List<AggregatedRecord> result = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) continue;
                AggregatedRecord r = parseLine(line);
                if (r != null) result.add(r);
            }
            return result;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения CSV: " + e.getMessage(), e);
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

    private AggregatedRecord parseLine(String line) {
        // формат: id,source,timestamp,"json"
        int p1 = line.indexOf(',');
        int p2 = line.indexOf(',', p1 + 1);
        int p3 = line.indexOf(',', p2 + 1);
        if (p1 < 0 || p2 < 0 || p3 < 0) return null;

        int id = Integer.parseInt(line.substring(0, p1));
        String source = line.substring(p1 + 1, p2);
        String ts = line.substring(p2 + 1, p3);
        String json = unescape(line.substring(p3 + 1));
        try {
            JsonNode data = mapper.readTree(json);
            return new AggregatedRecord(id, source, ts, data);
        } catch (IOException e) {
            return null;
        }
    }

    private String escape(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private String unescape(String s) {
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1);
        }
        return s.replace("\"\"", "\"");
    }
}