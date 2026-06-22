package ru.spbpu.oop.aggregator.cli;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.spbpu.oop.aggregator.api.ApiRegistry;
import ru.spbpu.oop.aggregator.model.AggregatedRecord;
import ru.spbpu.oop.aggregator.service.AggregatorService;
import ru.spbpu.oop.aggregator.service.PollingService;
import ru.spbpu.oop.aggregator.storage.CsvStorage;
import ru.spbpu.oop.aggregator.storage.DataStorage;
import ru.spbpu.oop.aggregator.storage.JsonStorage;

import java.util.*;

public class InteractiveModeRunner implements CliRunner {

    private final ApiRegistry registry;
    private final Scanner scanner = new Scanner(System.in);
    private final ObjectMapper mapper =
            new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public InteractiveModeRunner(ApiRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void run() throws Exception {
        System.out.println("=== Интерактивный режим ===");
        List<String> apis = chooseApis();
        String format = chooseFormat();
        boolean append = chooseAppend();
        String file = chooseFile();
        int threads = readInt("Максимальное число потоков: ", 2);
        int interval = readInt("Интервал опроса (сек): ", 10);

        DataStorage storage = format.equals("json")
                ? new JsonStorage(file, append)
                : new CsvStorage(file, append);
        AggregatorService agg = new AggregatorService(registry, storage);
        PollingService poller = new PollingService(agg, threads, interval);

        while (true) {
            System.out.println("\nКоманды: start | stop | show all | show <api> | exit");
            System.out.print("> ");
            String cmd = scanner.nextLine().trim();
            if (cmd.equals("exit")) {
                poller.shutdownAll();
                System.out.println("Выход.");
                return;
            } else if (cmd.equals("start")) {
                poller.start(apis);
                System.out.println("Опрос запущен.");
            } else if (cmd.equals("stop")) {
                poller.stop();
                System.out.println("Опрос остановлен.");
            } else if (cmd.equals("show all")) {
                printRecords(storage.readAll());
            } else if (cmd.startsWith("show ")) {
                printRecords(storage.readBySource(cmd.substring(5).trim()));
            } else {
                System.out.println("Неизвестная команда.");
            }
        }
    }

    private List<String> chooseApis() {
        System.out.println("Доступные API: " + registry.names());
        System.out.print("Введите имена через запятую: ");
        return Arrays.asList(scanner.nextLine().trim().split("\\s*,\\s*"));
    }

    private String chooseFormat() {
        while (true) {
            System.out.print("Формат файла (json/csv): ");
            String f = scanner.nextLine().trim().toLowerCase();
            if (f.equals("json") || f.equals("csv")) return f;
        }
    }

    private boolean chooseAppend() {
        System.out.print("Дозаписывать в существующий файл? (y/n): ");
        return scanner.nextLine().trim().equalsIgnoreCase("y");
    }

    private String chooseFile() {
        System.out.print("Путь к файлу: ");
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt, int defaultValue) {
        System.out.print(prompt);
        String s = scanner.nextLine().trim();
        try { return Integer.parseInt(s); } catch (Exception e) { return defaultValue; }
    }

    private void printRecords(List<AggregatedRecord> records) throws Exception {
        if (records.isEmpty()) {
            System.out.println("(пусто)");
            return;
        }
        System.out.println(mapper.writeValueAsString(records));
    }
}