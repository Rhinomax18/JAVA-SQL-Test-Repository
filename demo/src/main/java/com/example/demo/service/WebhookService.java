package com.example.demo.service;

import com.example.webhookapp.model.WebhookRequest;
import com.example.webhookapp.model.WebhookResponse;
import com.example.webhookapp.model.SqlSolution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);
    private final RestTemplate restTemplate;
    
    public WebhookService() {
        this.restTemplate = new RestTemplate();
    }
    
    public void processWebhookFlow() {
        try {
            // Step 1: Generate webhook
            logger.info("Starting webhook generation...");
            WebhookResponse webhookResponse = generateWebhook();
            
            if (webhookResponse == null || webhookResponse.getWebhook() == null) {
                logger.error("Failed to generate webhook - received null response");
                return;
            }
            
            logger.info("Webhook generated successfully. URL: {}", webhookResponse.getWebhook());
            
            // Step 2: Solve SQL problem (placeholder)
            String sqlQuery = solveSqlProblem();
            logger.info("SQL solution generated: {}", sqlQuery);
            
            // Step 3: Submit solution
            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken(), sqlQuery);
            
        } catch (Exception e) {
            logger.error("Error in webhook flow: ", e);
        }
    }
    
    private WebhookResponse generateWebhook() {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        
        // Create request payload
        WebhookRequest request = new WebhookRequest("John Doe", "REG12347", "john@example.com");
        
        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
        
        try {
            ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, WebhookResponse.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Successfully generated webhook");
                return response.getBody();
            } else {
                logger.error("Failed to generate webhook. Status: {}", response.getStatusCode());
                return null;
            }
            
        } catch (Exception e) {
            logger.error("Exception while generating webhook: ", e);
            return null;
        }
    }
    
    private String solveSqlProblem() {
        // Placeholder for SQL problem solving logic
        // In a real scenario, you would receive the problem from the webhook response
        // and solve it accordingly. For now, returning a sample query.
        
        String sqlQuery = """
            SELECT
                e1.EMPID,
                e1.FIRSTNAME,
                e1.LASTNAME,
                d.DEPARTMENTNAME,
                COUNT(e2.EMPID) AS YOUNGEREMPLOYEESCOUNT
            FROM EMPLOYEE e1
            JOIN DEPARTMENT d
                ON e1.DEPARTMENT = d.DEPARTMENTID
            LEFT JOIN EMPLOYEE e2
                ON e1.DEPARTMENT = e2.DEPARTMENT
                AND e2.DOB > e1.DOB
            GROUP BY
                e1.EMPID, e1.FIRSTNAME, e1.LASTNAME, d.DEPARTMENTNAME
            ORDER BY
                e1.EMPID DESC;
            """;
        
        logger.info("SQL problem solved (placeholder logic used)");
        return sqlQuery;
    }
    
    private void submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        try {
            // Create solution payload
            SqlSolution solution = new SqlSolution(sqlQuery);
            
            // Set headers with JWT token
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);
            
            HttpEntity<SqlSolution> entity = new HttpEntity<>(solution, headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                webhookUrl, HttpMethod.POST, entity, String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Solution submitted successfully to webhook URL");
                logger.info("Response: {}", response.getBody());
            } else {
                logger.error("Failed to submit solution. Status: {}", response.getStatusCode());
            }
            
        } catch (Exception e) {
            logger.error("Exception while submitting solution: ", e);
        }
    }
}