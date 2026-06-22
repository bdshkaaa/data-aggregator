package ru.spbpu.oop.aggregator.service;

import java.util.List;
import java.util.concurrent.*;
public class PollingService {

    private final AggregatorService aggregator;
    private final int maxThreads;
    private final int intervalSeconds;

    private final ScheduledExecutorService scheduler =
            // планировщик с одним потоком
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "polling-scheduler");
                t.setDaemon(true); //jvm не будет ждать этот поток для завершения программы
                return t;
            });

    private ExecutorService workerPool; // создается в start

    private final ConcurrentHashMap<String, Long> lastRunTimes = new ConcurrentHashMap<>(); // ключ - имя API, значение - время последнего запроса к этому API

    private volatile boolean running = false; // меняется в start и stop


    public PollingService(AggregatorService aggregator, int maxThreads, int intervalSeconds) {
        this.aggregator = aggregator;
        this.maxThreads = maxThreads;
        this.intervalSeconds = intervalSeconds;
    }

    //запускаем
    public synchronized void start(List<String> apis) {
        if (running) return; //если опрос уже идет - выход
        running = true;
        workerPool = Executors.newFixedThreadPool(maxThreads); //создается новый пул с фикссированным числом потоков при каждом вызове start (после stop старый пул был остановлен и больше не пригоден)

        scheduler.scheduleWithFixedDelay(() -> {
            if (!running) return; //если кто то вызвал stop во время тика - выходим
            for (String api : apis) { //каждый тик проходит по всем трем апи и решает пора ли каждый опрашивать
                long now = System.currentTimeMillis();
                long last = lastRunTimes.getOrDefault(api, 0L);
                if (now - last < intervalSeconds * 1000L) continue;

                lastRunTimes.put(api, now); // сразу фикссируем момент решения опросить до отправки задачи
                workerPool.submit(() -> {
                    try {
                        aggregator.collectOnce(api); //одна ошибка не остановит весь polling и не уронит worker-поток
                    } catch (Exception e) {
                        System.err.println("Ошибка " + api + ": " + e.getMessage());
                    }
                });
            }
        }, 0, 1, TimeUnit.SECONDS); //это есть "тик"
    }

    public synchronized void stop() {
        if (!running) return; //если опроос итак не запущен - выходим
        running = false;
        try {
            workerPool.shutdown(); //доделывает всю очередь но не принимает новые задачи
            if (!workerPool.awaitTermination(5, TimeUnit.SECONDS)) { //блокирует текущий поток (тот что вызвал stop и ждет 5 секунд пока все задачи завершатся)
                workerPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            workerPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public void shutdownAll() {
        stop(); //останавливает workerPool
        scheduler.shutdownNow(); //остаанавливает планировщик
    }

    public boolean isRunning() { return running; }
}