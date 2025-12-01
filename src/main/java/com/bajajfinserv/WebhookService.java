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
        WebhookRequest request = new WebhookRequest("Student Name", "22bce9140", "student@example.com");
        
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
            // Question 2 (Even) - Calculate average age and employee list for high earners by department
            return "WITH HighEarners AS (SELECT e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB, e.DEPARTMENT, FLOOR(DATEDIFF(CURDATE(), e.DOB) / 365.25) AS AGE FROM EMPLOYEE e JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID WHERE p.AMOUNT > 70000), DeptStats AS (SELECT d.DEPARTMENT_ID, d.DEPARTMENT_NAME, AVG(h.AGE) AS AVERAGE_AGE FROM DEPARTMENT d JOIN HighEarners h ON d.DEPARTMENT_ID = h.DEPARTMENT GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME), EmployeeList AS (SELECT d.DEPARTMENT_ID, d.DEPARTMENT_NAME, ds.AVERAGE_AGE, GROUP_CONCAT(CONCAT(h.FIRST_NAME, ' ', h.LAST_NAME) ORDER BY h.EMP_ID LIMIT 10) AS EMPLOYEE_LIST FROM DEPARTMENT d JOIN DeptStats ds ON d.DEPARTMENT_ID = ds.DEPARTMENT_ID JOIN HighEarners h ON d.DEPARTMENT_ID = h.DEPARTMENT GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME, ds.AVERAGE_AGE) SELECT DEPARTMENT_NAME, AVERAGE_AGE, EMPLOYEE_LIST FROM EmployeeList ORDER BY DEPARTMENT_ID DESC";
        }
    }
    
    record WebhookRequest(String name, String regNo, String email) {}
    
    record WebhookResponse(String webhook, String accessToken) {}
    
    record SolutionRequest(@JsonProperty("finalQuery") String finalQuery) {}
}