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
        String requestBody = "{\"name\":\"Student Name\",\"regNo\":\"22bce9140\",\"email\":\"student@example.com\"}";
        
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
        
        // Step 2: Determine SQL query (22bce9140 ends in 40 = even)
        String sqlQuery = "WITH HighEarners AS (SELECT e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB, e.DEPARTMENT, FLOOR(DATEDIFF(CURDATE(), e.DOB) / 365.25) AS AGE FROM EMPLOYEE e JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID WHERE p.AMOUNT > 70000), DeptStats AS (SELECT d.DEPARTMENT_ID, d.DEPARTMENT_NAME, AVG(h.AGE) AS AVERAGE_AGE FROM DEPARTMENT d JOIN HighEarners h ON d.DEPARTMENT_ID = h.DEPARTMENT GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME), EmployeeList AS (SELECT d.DEPARTMENT_ID, d.DEPARTMENT_NAME, ds.AVERAGE_AGE, GROUP_CONCAT(CONCAT(h.FIRST_NAME, ' ', h.LAST_NAME) ORDER BY h.EMP_ID LIMIT 10) AS EMPLOYEE_LIST FROM DEPARTMENT d JOIN DeptStats ds ON d.DEPARTMENT_ID = ds.DEPARTMENT_ID JOIN HighEarners h ON d.DEPARTMENT_ID = h.DEPARTMENT GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME, ds.AVERAGE_AGE) SELECT DEPARTMENT_NAME, AVERAGE_AGE, EMPLOYEE_LIST FROM EmployeeList ORDER BY DEPARTMENT_ID DESC";
        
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