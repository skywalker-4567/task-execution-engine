package com.taskengine;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Random;

public class LoadSimulator {

    private static final String URL = "http://localhost:8080/tasks";
    private static final String BODY = """
            {"payload":{"type":"REPORT_GENERATION","data":{"userId":"test-user"}}}
            """;
    private static final int TASK_COUNT = 100;
    private static final Random RANDOM = new Random();

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        for (int i = 1; i <= TASK_COUNT; i++) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(BODY))
                    .build();
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200 || response.statusCode() == 201) {
                    System.out.println("[" + i + "] SUCCESS — " + response.body());
                } else {
                    System.out.println("[" + i + "] FAILED — HTTP " + response.statusCode());
                }
            } catch (Exception e) {
                System.out.println("[" + i + "] ERROR — " + e.getMessage());
            }

            Thread.sleep(50 + RANDOM.nextInt(51));
        }
    }
}