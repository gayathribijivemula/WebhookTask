package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {

        System.out.println("Step 1: Generating Webhook...");

        String url =
                "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        RestTemplate restTemplate = new RestTemplate();

        WebhookRequest request = new WebhookRequest(
                "Gayathri",
                "1012102012",
                "gayathribijivemula70@gmail.com"
        );

        WebhookResponse response =
                restTemplate.postForObject(url, request, WebhookResponse.class);

        System.out.println("Webhook URL: " + response.getWebhook());
        System.out.println("Access Token: " + response.getAccessToken());

        // ✅ Step 2: Final SQL Query
        String finalSQL =
                "SELECT d.DEPARTMENT_NAME AS DEPARTMENT_NAME, " +
                "ROUND(AVG(EXTRACT(YEAR FROM AGE(CURRENT_DATE, e.DOB))), 2) AS AVERAGE_AGE, " +
                "STRING_AGG(e.FIRST_NAME || ' ' || e.LAST_NAME, ', ' ORDER BY e.EMP_ID) AS EMPLOYEE_LIST " +
                "FROM DEPARTMENT d " +
                "JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT " +
                "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                "WHERE p.AMOUNT > 70000 " +
                "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME " +
                "ORDER BY d.DEPARTMENT_ID DESC;";

        // ✅ Step 3: Submit Final Query
        System.out.println("Step 3: Submitting SQL Query...");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", response.getAccessToken());

        FinalQueryRequest finalRequest = new FinalQueryRequest(finalSQL);

        HttpEntity<FinalQueryRequest> entity =
                new HttpEntity<>(finalRequest, headers);

        String result =
                restTemplate.postForObject(response.getWebhook(), entity, String.class);

        System.out.println("Final Submission Response: " + result);
    }
}
