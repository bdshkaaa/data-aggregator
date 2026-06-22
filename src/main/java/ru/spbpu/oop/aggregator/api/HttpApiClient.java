package ru.spbpu.oop.aggregator.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.stream.Collectors;


 // Конкретные клиенты задают URL и query-параметры.

public abstract class HttpApiClient implements ApiClient {

    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper(); //сериализация/десериализация

    //конструктор создает httpClient с таймаутом на подключение 10 сек
    protected HttpApiClient() {
        this(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build());
    }

    // Конструктор для тестов (передать мок-объект вместо реального клиента, чтобы не делать сетевые вызовы в тестах)
    protected HttpApiClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    protected abstract String baseUrl();
    protected abstract Map<String, String> queryParams(); //параметры после знака вопроса в url (сервер читает эти параметры и меняет ответ в зависимости от них. без них сервер не знает что мы хотим)

    @Override
    public JsonNode fetch() throws Exception {
        String url = buildUrl(baseUrl(), queryParams()); //buildUrl() собирает итоговый URL из base + параметры через &
        HttpRequest request = HttpRequest.newBuilder() //создаем сстроитель
                .uri(URI.create(url)) //куда идем
                .timeout(Duration.ofSeconds(15)) //ждем ответа 15 сек
                .GET() //получаем (GET POST PUT)
                .build(); //финализируем — создаём объект HttpRequest

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString()); //блокирующий вызов. поток ждет ответа до 15 секунд

        if (response.statusCode() != 200) { //200 - стандарт в http значит все хорошо
            throw new RuntimeException(
                    "HTTP " + response.statusCode() + " от " + getName());
        }
        return mapper.readTree(response.body()); //парсим JSON-строку в дерево JsonNode. Не привязываемся к конкретной структуре — разные API возвращают разный JSON
    }


//Здесь из Map собирается строка query-параметров через Stream API.
    private static String buildUrl(String base, Map<String, String> params) {
        if (params == null || params.isEmpty()) return base; //если параметров нет, возвращаем url без них
        String query = params.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining("&"));
        return base + "?" + query;
    }
}




/*
создать URL

отправить запрос

получить ответ

распарсить JSON
*/