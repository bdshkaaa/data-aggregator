package ru.spbpu.oop.aggregator.cli;

import ru.spbpu.oop.aggregator.api.ApiRegistry;
import ru.spbpu.oop.aggregator.config.AppConfig;
import ru.spbpu.oop.aggregator.service.AggregatorService;
import ru.spbpu.oop.aggregator.service.PollingService;
import ru.spbpu.oop.aggregator.storage.CsvStorage;
import ru.spbpu.oop.aggregator.storage.DataStorage;
import ru.spbpu.oop.aggregator.storage.JsonStorage;

import java.util.*;


public class AutoModeRunner implements CliRunner {

    private final ApiRegistry registry;
    private final String[] args;

    public AutoModeRunner(ApiRegistry registry, String[] args) {
        this.registry = registry;
        this.args = args;
    }

    public AppConfig parseArgs() {
        Map<String, String> m = new HashMap<>();
        //Парсинг аргументов i+=2 — читаем пары: args[0]='--apis', args[1]='open_meteo,coingecko'.
        // Пропускаем аргументы без '--' в начале.
        for (int i = 0; i + 1 < args.length; i += 2) {
            if (args[i].startsWith("--")) m.put(args[i].substring(2), args[i + 1]);
        }
        if (!m.containsKey("apis")) throw new IllegalArgumentException("--apis обязателен");
        if (!m.containsKey("format")) throw new IllegalArgumentException("--format обязателен");
        if (!m.containsKey("output")) throw new IllegalArgumentException("--output обязателен");

        //split(',') — разбиваем 'open_meteo,coingecko' на список ['open_meteo', 'coingecko'].
        List<String> apis = Arrays.asList(m.get("apis").split(","));
        String format = m.get("format").toLowerCase();
        if (!format.equals("json") && !format.equals("csv"))
            throw new IllegalArgumentException("format должен быть json или csv");

        //дефолты для необязательных параметров
        boolean append = Boolean.parseBoolean(m.getOrDefault("append", "false"));
        int threads = Integer.parseInt(m.getOrDefault("threads", "2"));
        int interval = Integer.parseInt(m.getOrDefault("interval", "10"));

        return new AppConfig(apis, format, m.get("output"), append, threads, interval);
    }

    @Override
    //AutoModeRunner создаёт всю цепочку: storage - AggregatorService - PollingService.
    // Этот класс — единственное место где они соединяются для авто-режима.
    public void run() throws Exception {
        AppConfig cfg = parseArgs();
        DataStorage storage = createStorage(cfg);
        AggregatorService agg = new AggregatorService(registry, storage);
        PollingService poller = new PollingService(agg, cfg.getMaxThreads(),
                cfg.getIntervalSeconds());

        //ищем параметр duration в командной строке. если его нет то дефолт 30
        int duration = 30;
        for (int i = 0; i + 1 < args.length; i += 2) {
            if ("--duration".equals(args[i])) duration = Integer.parseInt(args[i + 1]);
        }

        System.out.println("Запуск автоматического режима, длительность "
                + duration + " сек.");
        poller.start(cfg.getApis());
        Thread.sleep(duration * 1000L); //главный поток спит пока PollingService работает в фоне.
        // После сна — shutdownAll() останавливает всё.
        poller.shutdownAll();
        System.out.println("Опрос завершён. Записей в файле: "
                + storage.readAll().size());
    }

    private DataStorage createStorage(AppConfig cfg) {
        return cfg.getFormat().equals("json")
                ? new JsonStorage(cfg.getOutputFile(), cfg.isAppend())
                : new CsvStorage(cfg.getOutputFile(), cfg.isAppend());
    }
}