package ru.spbpu.oop.aggregator.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.spbpu.oop.aggregator.api.ApiClient;
import ru.spbpu.oop.aggregator.api.ApiRegistry;
import ru.spbpu.oop.aggregator.storage.DataStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PollingServiceTest {

    @Mock ApiClient client;
    @Mock DataStorage storage;


    //соблюдение интервалов между запросами
    @Test
    void respectsIntervalBetweenCalls() throws Exception {
        when(storage.readAll()).thenReturn(new ArrayList<>()); //хранилище отдает пустой список
        when(client.getName()).thenReturn("api"); //имя апи
        AtomicInteger calls = new AtomicInteger(); //создаем счетчик, изначально 0
        when(client.fetch()).thenAnswer(inv -> {
            calls.incrementAndGet(); //thenAnswer - выполни код когда метод вызовут (переменная calls хранит количество вызовов fetch)
            return new ObjectMapper().readTree("{}"); //возвращаем запрос в виде объекта
        });

        ApiRegistry registry = new ApiRegistry(); //создаем сервис
        registry.register(client); //регистрируем апи
        AggregatorService agg = new AggregatorService(registry, storage); //создаем агрегатор

        // интервал 5 сек, поэтому за 3 сек должен быть ровно 1 опрос
        PollingService poller = new PollingService(agg, 2, 5); //создаем планировщик (2 потока, интервал 5 сек)
        poller.start(List.of("api"));
        Thread.sleep(3000);
        poller.shutdownAll();

        assertEquals(1, calls.get());
    }

    //запуск и остановка не вызывают исключений
    @Test
    void startAndStopDoesNotThrow() {
        //подготовка (arrange)
        when(storage.readAll()).thenReturn(new ArrayList<>());
        //действие (act)
        ApiRegistry registry = new ApiRegistry();
        AggregatorService agg = new AggregatorService(registry, storage);
        PollingService poller = new PollingService(agg, 1, 1);
        //проверка (assert)
        assertDoesNotThrow(() -> { poller.start(List.of()); poller.shutdownAll(); });
    }
}