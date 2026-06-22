package ru.spbpu.oop.aggregator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.spbpu.oop.aggregator.api.ApiClient;
import ru.spbpu.oop.aggregator.api.ApiRegistry;
import ru.spbpu.oop.aggregator.model.AggregatedRecord;
import ru.spbpu.oop.aggregator.storage.DataStorage;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AggregatorServiceTest {

    //вместо настоящего клиента апи и настоящего хранилища создаём поддельные объекты
    @Mock private ApiClient client;
    @Mock private DataStorage storage;

    private ApiRegistry registry;
    private AggregatorService service;

    //этот метод выполняется перед каждым тестом
    @BeforeEach
    void setUp() throws Exception {
        when(storage.readAll()).thenReturn(new ArrayList<>());
        when(client.getName()).thenReturn("fake");
        registry = new ApiRegistry(); //создаем реестр апи
        registry.register(client); //и туда кладем наш мок-клиент
        service = new AggregatorService(registry, storage); //и создаем объект который будем тестировать
    }

    //CollectOnce сохраняет запись (данные из апи сохраняются)
    @Test //Junit распознает метод как тестовый
    void collectOnceSavesRecord() throws Exception {
        JsonNode data = new ObjectMapper().readTree("{\"x\":1}"); //создаем JSON

        //если сервис вызовет client.fetch() то получит {x:1}
        when(client.fetch()).thenReturn(data); //настройка мока
        service.collectOnce("fake"); //действие - запускаем тестируемый метод


        //проверка
        verify(client, times(1)).fetch(); //fetch вызвали ровно 1 раз
        verify(storage, times(1)).save(any(AggregatedRecord.class)); //save вызвали ровно 1 раз с любым объектом AggregatedRecord
    }


    //collectAll вызывает каждый апи (каждый апи вызывается)
    @Test
    void collectAllInvokesEachApi() throws Exception {
        when(client.fetch()).thenReturn(new ObjectMapper().readTree("{}")); //апи всегда возвращает пустой JSON
        service.collectAll(List.of("fake", "fake")); //передаем два имени апи
        verify(client, times(2)).fetch(); //ожидаем 2 вызова
        verify(storage, times(2)).save(any()); //соохраняем 2 записи
    }

    //collectAll проглатывает ошибку и продолжает работу (ошибки не ломают программу)
    @Test
    void collectAllSwallowsErrorAndContinues() throws Exception {
        when(client.fetch()).thenThrow(new RuntimeException("network")); //теперь вместо данных апи выбрасывает исключение
        assertDoesNotThrow(() ->
                service.collectAll(List.of("fake"))); //метод не должен выбросить исключение наружу
        verify(storage, never()).save(any()); //save не должен вызываться ни разу
    }


    //ID увеличивается (создаваемые записи имеют корректный id)
    @Test
    void idIncreases() throws Exception {
        when(client.fetch()).thenReturn(new ObjectMapper().readTree("{}")); //опять пустой JSON
        service.collectOnce("fake");
        service.collectOnce("fake"); //2 сохранения подряд
        verify(storage, times(2)).save(argThat(r -> r.getId() > 0)); //каждый сохраненный объект имеет id > 0
    }
}