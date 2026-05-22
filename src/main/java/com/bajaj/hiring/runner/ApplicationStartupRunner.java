package com.bajaj.hiring.runner;

import com.bajaj.hiring.entity.SqlSubmission;
import com.bajaj.hiring.repository.SqlSubmissionRepository;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Component
public class ApplicationStartupRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ApplicationStartupRunner.class);

    private final JdbcTemplate jdbcTemplate;
    private final SqlSubmissionRepository repository;
    private final RestTemplate restTemplate;

    public ApplicationStartupRunner(JdbcTemplate jdbcTemplate, SqlSubmissionRepository repository) {
        this.jdbcTemplate = jdbcTemplate;
        this.repository = repository;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("=========================================");
        log.info("Starting hiring challenge automation flow");
        log.info("=========================================");

        try {
            // Step 1: Generate webhook and access token
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
            
            WebhookRequest requestPayload = new WebhookRequest();
            requestPayload.setName("Jain");
            requestPayload.setRegNo("0827IT1111");
            requestPayload.setEmail("example@gmail.com");

            log.info("Step 1: Sending POST to generate webhook: {}", generateUrl);
            ResponseEntity<WebhookResponse> generateResponse = restTemplate.postForEntity(
                    generateUrl,
                    requestPayload,
                    WebhookResponse.class
            );

            WebhookResponse responseBody = generateResponse.getBody();
            if (responseBody == null || responseBody.getWebhook() == null || responseBody.getAccessToken() == null) {
                throw new RuntimeException("Invalid response from generateWebhook endpoint: " + generateResponse);
            }

            String webhookUrl = responseBody.getWebhook();
            String accessToken = responseBody.getAccessToken();
            log.info("Step 1 Success. Webhook URL: {}", webhookUrl);
            log.info("Step 1 Success. Access Token: {}", accessToken);

            // Step 2: Solve SQL problem locally
            log.info("Step 2: Solving SQL problem locally against H2 database...");
            
            String sqlQuery = "SELECT " +
                    "p.AMOUNT AS SALARY, " +
                    "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                    "TIMESTAMPDIFF(YEAR, e.DOB, CURRENT_DATE()) AS AGE, " +
                    "d.DEPARTMENT_NAME " +
                    "FROM PAYMENTS p " +
                    "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                    "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                    "WHERE EXTRACT(DAY FROM p.PAYMENT_TIME) <> 1 " +
                    "ORDER BY p.AMOUNT DESC " +
                    "LIMIT 1;";

            log.info("Executing local SQL query:\n{}", sqlQuery);

            Map<String, Object> result = jdbcTemplate.queryForMap(sqlQuery);
            BigDecimal salary = (BigDecimal) result.get("SALARY");
            String employeeName = (String) result.get("NAME");
            Integer age = ((Number) result.get("AGE")).intValue();
            String departmentName = (String) result.get("DEPARTMENT_NAME");

            log.info("Local Query Solution Details:");
            log.info("  - SALARY: {}", salary);
            log.info("  - NAME: {}", employeeName);
            log.info("  - AGE: {}", age);
            log.info("  - DEPARTMENT_NAME: {}", departmentName);

            // Step 3: Store results locally in the database
            log.info("Step 3: Storing SQL result locally in H2 database SUBMISSION_RESULTS table...");
            SqlSubmission submission = SqlSubmission.builder()
                    .salary(salary)
                    .name(employeeName)
                    .age(age)
                    .departmentName(departmentName)
                    .submittedAt(LocalDateTime.now())
                    .build();
            repository.save(submission);
            log.info("Step 3 Success. Local submission ID: {}", submission.getId());

            // Step 4: Submit final SQL query to returned webhook URL using JWT token
            log.info("Step 4: Submitting final SQL query to webhook URL...");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);

            SubmitRequest submitPayload = new SubmitRequest();
            submitPayload.setFinalQuery(sqlQuery);

            HttpEntity<SubmitRequest> entity = new HttpEntity<>(submitPayload, headers);
            
            log.info("Sending POST to webhook: {}", webhookUrl);
            ResponseEntity<String> submitResponse = restTemplate.postForEntity(
                    webhookUrl,
                    entity,
                    String.class
            );

            log.info("Step 4 Success. Webhook Response: {}", submitResponse.getBody());
            log.info("=========================================");
            log.info("Hiring challenge automation flow completed successfully!");
            log.info("=========================================");

        } catch (Exception e) {
            log.error("An error occurred during execution of the hiring automation flow", e);
            log.info("=========================================");
            log.info("Hiring challenge automation flow FAILED!");
            log.info("=========================================");
        }
    }

    // JSON DTO Classes
    @Data
    public static class WebhookRequest {
        private String name;
        private String regNo;
        private String email;
    }

    @Data
    public static class WebhookResponse {
        private String webhook;
        private String accessToken;
    }

    @Data
    public static class SubmitRequest {
        private String finalQuery;
    }
}
