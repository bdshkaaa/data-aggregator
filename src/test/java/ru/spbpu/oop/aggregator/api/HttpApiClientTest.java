package ru.spbpu.oop.aggregator.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // httpClient = Mockito.mock(HttpClient.class);
class HttpApiClientTest {

    @Mock HttpClient httpClient; //мокается сам httpClient
    @Mock HttpResponse<String> response; //и ответ сервера


    //создаем маленький тестовый класс который реализует недостающие методы
    static class TestClient extends HttpApiClient { //так как HttpApiClient это абстрактный класс (new HttpApiClient() не получится)
        TestClient(HttpClient hc) { //конструктор маленького тестового класса передает этот аргумент дальше родительскому классу
            super(hc);
        }
        @Override public String getName() { return "test"; } //имя клиента
        @Override protected String baseUrl() { return "https://example.com/api"; } //базовый адрес
        @Override protected Map<String, String> queryParams() { //мэп с квери параметрами
            Map<String, String> p = new LinkedHashMap<>(); //создаем мэп
            p.put("a", "1");
            p.put("b", "2"); //задаем параметры
            return p;
        }
    }

    //fetch возвращает корректно распарсенный JSON
    @Test
    void fetchReturnsParsedJson() throws Exception {
        when(response.statusCode()).thenReturn(200); //если вызовут statusCode() получат 200
        when(response.body()).thenReturn("{\"ok\":true}"); //если вызовут body() получат {"ok":true}


        //если кто то вызовет httpClient.send() верни response (вместо реального интернета возвращается мок-ответ)
        doReturn(response)
                .when(httpClient)
                .send(any(HttpRequest.class), any());

        var client = new TestClient(httpClient);
        var result = client.fetch(); //выполняется настоящий код fetch (но вернет мок)

        assertTrue(result.get("ok").asBoolean()); //поле ok действительно равно true
        verify(httpClient).send(argThat(req ->
                req.uri().toString().equals("https://example.com/api?a=1&b=2")), any()); //проверяет правильно ли собран url
    }

    //выбрасывает ли исключения если код ответа не 200?
    @Test
    void fetchThrowsOnNon200() throws Exception {
        when(response.statusCode()).thenReturn(500);

        doReturn(response).when(httpClient).send(any(HttpRequest.class), any());

        var client = new TestClient(httpClient);
        assertThrows(RuntimeException.class, client::fetch);
    }
}