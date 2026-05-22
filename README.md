# Bajaj Finserv Health Hiring Challenge | Qualifier 1 | JAVA

This repository contains the complete Spring Boot solution for Qualifier 1 of the Bajaj Finserv Health Java Hiring Challenge.

## Project Overview

The application automates the entire process on startup:
1.  **Generate Webhook:** Sends a `POST` request to `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA` using candidate details (Name: **Jain**, Reg No: **0827IT1111**, Email: **example@gmail.com**).
2.  **Retrieve Tokens:** Receives the dynamic webhook URL and a JWT `accessToken` in the response.
3.  **Local Database Processing (H2):**
    *   Initializes an in-memory H2 database.
    *   Runs DDL (`schema.sql`) and DML (`data.sql`) to recreate the tables and insert the exact test dataset specified in the challenge PDF.
    *   Executes the SQL query to solve **Question 1** (assigned since the last two digits of the registration number `11` are odd).
    *   Saves the query results (Salary, Name, Age, Department) locally in the `SUBMISSION_RESULTS` table.
4.  **Submit Solution:** Sends the final SQL query to the returned webhook URL with the `accessToken` attached in the `Authorization` header.

---

## SQL Solution (Question 1)

The SQL query to extract the highest salary credited to an employee excluding transactions made on the 1st of any month:

```sql
SELECT 
    p.AMOUNT AS SALARY,
    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
    TIMESTAMPDIFF(YEAR, e.DOB, CURRENT_DATE()) AS AGE,
    d.DEPARTMENT_NAME
FROM 
    PAYMENTS p
JOIN 
    EMPLOYEE e ON p.EMP_ID = e.EMP_ID
JOIN 
    DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
WHERE 
    EXTRACT(DAY FROM p.PAYMENT_TIME) <> 1
ORDER BY 
    p.AMOUNT DESC
LIMIT 1;
```

### Result from Local H2 Run
*   **SALARY:** `74998.00`
*   **NAME:** `Emily Brown`
*   **AGE:** `34` (based on current date 2026-05-22 and DOB 1992-11-30)
*   **DEPARTMENT_NAME:** `Sales`

---

## Submission Checklist Links

*   **GitHub Repository:** `https://github.com/paridhig891/BHFL_test.git`
*   **Public JAR File Link:** [Download JAR](https://github.com/paridhig891/BHFL_test/raw/main/hiring-webhook-1.0.0.jar)
*   **RAW Downloadable GitHub Link to JAR:** [RAW Download Link](https://raw.githubusercontent.com/paridhig891/BHFL_test/main/hiring-webhook-1.0.0.jar)

---

## How to Build and Run Locally

### Prerequisites
*   Java 17 or higher
*   Maven 3.x

### Build the Project
To compile the code and package the executable JAR, run:
```bash
mvn clean package
```

### Run the JAR
Execute the packaged application with:
```bash
java -jar target/hiring-webhook-1.0.0.jar
```
The application will run the startup pipeline, query H2, write the result, submit the webhook, print the success log, and shutdown automatically.
