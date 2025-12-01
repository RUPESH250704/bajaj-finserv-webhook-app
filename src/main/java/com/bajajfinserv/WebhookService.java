package com.bajajfinserv;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService implements CommandLineRunner {
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Override
    public void run(String... args) throws Exception {
        // Step 1: Generate webhook
        WebhookRequest request = new WebhookRequest("John Doe", "REG12347", "john@example.com");
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
        
        WebhookResponse response = restTemplate.postForObject(
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA", 
            entity, 
            WebhookResponse.class
        );
        
        // Step 2: Determine question based on regNo last two digits
        String regNo = request.regNo();
        int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));
        String sqlQuery = getSqlQuery(lastTwoDigits % 2 == 1); // odd = true, even = false
        
        // Step 3: Submit solution
        SolutionRequest solution = new SolutionRequest(sqlQuery);
        
        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setContentType(MediaType.APPLICATION_JSON);
        authHeaders.set("Authorization", response.accessToken());
        HttpEntity<SolutionRequest> solutionEntity = new HttpEntity<>(solution, authHeaders);
        
        String result = restTemplate.postForObject(
            "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA",
            solutionEntity,
            String.class
        );
        
        System.out.println("Solution submitted: " + result);
    }
    
    private String getSqlQuery(boolean isOdd) {
        if (isOdd) {
            // Question 1 (Odd) - Sample SQL query
            return "SELECT customer_id, SUM(order_amount) as total_amount FROM orders WHERE order_date >= '2023-01-01' GROUP BY customer_id HAVING SUM(order_amount) > 1000 ORDER BY total_amount DESC";
        } else {
            // Question 2 (Even) - Sample SQL query  
            return "SELECT p.product_name, COUNT(o.order_id) as order_count FROM products p JOIN orders o ON p.product_id = o.product_id WHERE o.order_date BETWEEN '2023-01-01' AND '2023-12-31' GROUP BY p.product_id, p.product_name ORDER BY order_count DESC LIMIT 10";
        }
    }
    
    record WebhookRequest(String name, String regNo, String email) {}
    
    record WebhookResponse(String webhook, String accessToken) {}
    
    record SolutionRequest(@JsonProperty("finalQuery") String finalQuery) {}
}