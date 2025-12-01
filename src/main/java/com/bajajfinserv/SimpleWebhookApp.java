package com.bajajfinserv;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class SimpleWebhookApp {
    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        
        // Step 1: Generate webhook
        String requestBody = "{\"name\":\"John Doe\",\"regNo\":\"REG12347\",\"email\":\"john@example.com\"}";
        
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Webhook response: " + response.body());
        
        // Extract webhook and accessToken from response (simplified)
        String responseBody = response.body();
        String accessToken = extractValue(responseBody, "accessToken");
        
        // Step 2: Determine SQL query (REG12347 ends in 47 = odd)
        // TODO: Replace with actual SQL query from Google Drive Question 1
        String sqlQuery = "REPLACE_WITH_ACTUAL_SQL_FROM_GOOGLE_DRIVE_QUESTION_1";
        
        // Step 3: Submit solution
        String solutionBody = "{\"finalQuery\":\"" + sqlQuery + "\"}";
        
        HttpRequest solutionRequest = HttpRequest.newBuilder()
            .uri(URI.create("https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA"))
            .header("Content-Type", "application/json")
            .header("Authorization", accessToken)
            .POST(HttpRequest.BodyPublishers.ofString(solutionBody))
            .build();
        
        HttpResponse<String> solutionResponse = client.send(solutionRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Solution submitted: " + solutionResponse.body());
    }
    
    private static String extractValue(String json, String key) {
        int start = json.indexOf("\"" + key + "\":\"") + key.length() + 4;
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }
}