package ru.netology;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    private static final String URL = "https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats";

    public static void main(String[] args) {
        try (CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(false)
                        .build())
                .build()) {

            HttpGet request = new HttpGet(URL);
            CloseableHttpResponse response = httpClient.execute(request);

            if (response.getStatusLine().getStatusCode() != 200) {
                System.err.println("Ошибка при выполнении запроса: " + response.getStatusLine());
                return;
            }

            String responseBody = EntityUtils.toString(response.getEntity(), "UTF-8");

            ObjectMapper mapper = new ObjectMapper();
            List<CatFact> facts = mapper.readValue(responseBody, new TypeReference<List<CatFact>>() {
            });

            List<CatFact> filteredFacts = facts.stream()
                    .filter(fact -> fact.getUpvotes() != null)
                    .collect(Collectors.toList());
            
            System.out.println("Факты, за которые проголосовали:");
            filteredFacts.forEach(System.out::println);

        } catch (IOException e) {
            System.err.println("Ошибка при выполнении HTTP-запроса или обработке JSON:");
            e.printStackTrace();
        }
    }
}