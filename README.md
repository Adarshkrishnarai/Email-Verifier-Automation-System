# Email Verification & Risk Detection System

This is a full-stack Spring Boot application that verifies email addresses, extracts domains, identifies risks (like disposable or role-based emails), and integrates with the Claude API for deep AI-based analysis.

## Tech Stack
*   **Backend:** Java 17+, Spring Boot, Hibernate / Spring Data JPA
*   **Frontend:** HTML, CSS, JavaScript (Premium UI with Glassmorphism)
*   **Database:** MySQL
*   **APIs:** REST, Anthropic Claude API

## Features
*   **Email Validation:** Validates format using Regex & checks domain structure.
*   **Risk Detection:** Automatically flags `tempmail.com` and other disposable emails as "High Risk". Flags `admin@...` and other role-based emails as "Medium Risk".
*   **AI Insights (Claude):** Provides up to 3 sentences explaining the assigned risk.
*   **Database Logging:** Every search result is saved to MySQL.

---

## Step-by-Step Setup Instructions for Eclipse

### 1. Database Setup (MySQL)
You must have MySQL running on your machine.
1. Open your MySQL client (like MySQL Workbench, command line, or phpMyAdmin).
2. Run the following command to create your database:
   ```sql
   CREATE DATABASE email_verifier;
   ```
*(Note: You do not need to create tables manually. Spring Boot will automatically generate the `email_verification_log` table when the application starts because `spring.jpa.hibernate.ddl-auto=update` is configured.)*

### 2. Configure Credentials
1. Open the file located at: `src/main/resources/application.properties`
2. Update the database credentials if yours are different from the defaults:
   *   `spring.datasource.username=root`
   *   `spring.datasource.password=password` (Enter your actual MySQL password)
3. If you want to test the AI feature, insert your Claude API key:
   *   `claude.api.key=YOUR_CLAUDE_API_KEY`

### 3. Importing into Eclipse IDE
1. Open **Eclipse**.
2. Go to **File** -> **Import...**
3. Select **Maven** -> **Existing Maven Projects**, and click **Next**.
4. Click **Browse...** and select the folder you created the project in (`Email verifier`).
5. Ensure the `pom.xml` checkbox is ticked, and click **Finish**.
6. Wait for Eclipse to download all the Maven dependencies (you can see the progress in the bottom right corner).

### 4. Running the Application
1. In Eclipse's **Package Explorer**, navigate to:
   `src/main/java` -> `com.emailverifier` -> `EmailVerifierApplication.java`
2. Right-click on `EmailVerifierApplication.java`.
3. Select **Run As** -> **Java Application** (or Spring Boot App if you have the Spring Tools suite installed).
4. Check the Console window. You should see the Spring logo and eventually a log stating: `Tomcat started on port 8080`.

### 5. Using the Application
1. Open your web browser (Chrome/Edge/Firefox).
2. Go to: **[http://localhost:8080/](http://localhost:8080/)**
3. Enter an email like `test@tempmail.com`.
4. Turn on "Enable AI deep analysis (Claude)" if you added your API key.
5. Click **Analyze Email**.

## Test Cases Included
We have included sample JUnit tests. You can run them in Eclipse by Right-clicking `src/test/java/com/emailverifier/EmailValidationServiceTest.java` and selecting **Run As** -> **JUnit Test**.

---

## Deploying to Render
Your code is fully prepared for an automated build on **Render**. A `Dockerfile` and a `render.yaml` configuration file have been automatically generated for you.

### Deployment Steps:
1. Go to your GitHub account and create a new empty repository (e.g., `email-verifier-pro`).
2. Push your localized code to GitHub:
   ```bash
   git remote add origin https://github.com/YOUR_USERNAME/email-verifier-pro.git
   git branch -M main
   git push -u origin main
   ```
3. Create an account on **[Render.com](https://render.com/)**.
4. Inside the Render Dashboard, click **New +** and select **Blueprint**.
5. Connect your GitHub account and select your `email-verifier-pro` repository.
6. Render will automatically read the `render.yaml` and `Dockerfile`, then build and deploy the web service immediately on the cloud as a free hosted app!

