# Resume Analyzer Setup Guide

This guide covers setting up and running the Resume Analyzer application on a
local computer. The project has a Spring Boot backend and a React/Vite frontend.

## What you'll need

Install these tools before continuing:

- **Git**, to clone the repository.
- **Java Development Kit (JDK) 21**. Confirm that `java -version` reports
  version 21.
- **Apache Maven 3.9 or later**. Confirm that `mvn -version` works and uses
  JDK 21. The project does not include a Maven wrapper.
- **Node.js 20 LTS or later** (Node.js 18 or later is required by Vite 5) and
  npm. Confirm that `node --version` and `npm --version` work.

The backend downloads its Maven dependencies on the first build, so an internet
connection is needed during setup.

## 1. Get the source code

Clone the GitHub repository and enter its folder:

```shell
git clone https://github.com/shristy0413/Final-Year-Project-Resume-Analyzer.git
cd Final-Year-Project-Resume-Analyzer
```

If you already have a clone, update it first:

```shell
git pull
```

## 2. Start the backend

Open a terminal in the project folder, then run:

```shell
cd backend
mvn clean test
mvn spring-boot:run
```

The first Maven run can take a few minutes while dependencies are downloaded.
Once Spring Boot reports that it has started, the API is available at
`http://localhost:8080`.

Useful backend URLs:

- Health check: <http://localhost:8080/actuator/health>
- Swagger API documentation: <http://localhost:8080/swagger-ui.html>
- H2 database console: <http://localhost:8080/h2-console>

The default H2 console connection uses JDBC URL
`jdbc:h2:mem:resume_analyzer`, username `sa`, and a blank password.

## 3. Start the frontend

Keep the backend running. Open a **second terminal** in the project folder and
run:

```shell
cd frontend
npm ci
npm run dev
```

Open the Vite URL shown in the terminal, normally
<http://localhost:5173>. The frontend uses `http://localhost:8080` as its
default backend URL, so the standard local setup needs no extra configuration.

If the backend is running at another URL, set `VITE_API_BASE_URL` before
starting Vite. For example, in PowerShell:

```powershell
$env:VITE_API_BASE_URL = "http://localhost:8081"
npm run dev
```

In macOS or Linux:

```shell
export VITE_API_BASE_URL=http://localhost:8081
npm run dev
```

Restart Vite after changing this setting.

## 4. Create an account and use the app

1. In the browser, choose **Create account** and provide your name, email, and
   a password of at least eight characters.
2. Select the account type that matches how you will use the app:
   - **Candidate** accounts can upload and analyze resumes, browse open jobs,
     and apply for jobs.
   - **Recruiter** accounts can create jobs, search resumes by their extracted
     text, and request a candidate-to-job match.
3. Sign in. Accounts are created directly in the local application; no separate
   account activation step is required.
4. As a candidate, upload a PDF or DOCX resume (maximum 5 MB), then select
   **Analyze** to view the analysis. Browse an open opportunity and select
   **Apply** to submit an application.
5. As a recruiter, create an opportunity with its title, location, description,
   required skills, and experience requirement. Use resume search to find
   candidate resumes. To request a match, enter the candidate ID for the
   candidate you want to compare against the job.

The frontend stores the signed-in session tokens in the browser's local
storage. Use **Sign out** on a shared computer, and do not use real or sensitive
personal information in a local development environment.

## AI provider configuration (optional)

The application defaults to `RULE_BASED`, which does not require an API key.
To use Google's Gemini provider, obtain an API key from
<https://aistudio.google.com/apikey>, then set both environment variables in
the **backend terminal** before starting Spring Boot.

PowerShell:

```powershell
$env:AI_PROVIDER = "GEMINI"
$env:GEMINI_API_KEY = "your-gemini-api-key"
mvn spring-boot:run
```

macOS or Linux:

```shell
export AI_PROVIDER=GEMINI
export GEMINI_API_KEY=your-gemini-api-key
mvn spring-boot:run
```

Keep the key private: do not commit it, put it in frontend code, or share it.
If the provider is set to `GEMINI` without a valid key, AI analysis and matching
will fail. Leave `AI_PROVIDER` unset or set it to `RULE_BASED` to use the
default provider again.

## Configuration and development notes

- The backend listens on port `8080` by default. Override it with the `PORT`
  environment variable if that port is already in use.
- The database is an **in-memory H2 database**. User accounts, uploaded resume
  records, jobs, and applications are lost when the backend stops. It is
  suitable for trying out the app, not for production or persistent storage.
- The development configuration contains a fallback JWT signing secret. Before
  deploying or exposing the backend to other users, set a private,
  sufficiently long `JWT_SECRET` environment variable. Never publish production
  secrets.
- The H2 console is enabled in the development configuration; do not expose it
  to the public internet.
- The backend accepts resume uploads up to 5 MB and supports PDF and DOCX files.

## Run a production frontend build

From the `frontend` directory:

```shell
npm ci
npm run build
```

Vite writes the production assets to `frontend/dist/`. Configure
`VITE_API_BASE_URL` to the deployed backend URL when building for an environment
where the backend is not at `http://localhost:8080`.

## Troubleshooting

- **`mvn` or `java` is not recognized:** install Maven and JDK 21, add them to
  your system `PATH`, then open a new terminal.
- **The backend fails to start:** check that Java 21 is active and port 8080 is
  free. If you changed the port, make sure `VITE_API_BASE_URL` uses the same
  backend port.
- **The browser reports a network or fetch error:** make sure both servers are
  running, open the Vite URL on port 5173, and check that
  `VITE_API_BASE_URL` points to the backend. Restart Vite after changing it.
- **Login or API requests fail:** check the backend terminal for errors and
  verify the health check at <http://localhost:8080/actuator/health>.
- **Gemini analysis fails:** confirm that `AI_PROVIDER=GEMINI` and a valid
  `GEMINI_API_KEY` are set in the backend terminal, then restart the backend.
- **Resume upload is rejected:** use a PDF or DOCX file no larger than 5 MB.

For API-level details, open Swagger UI at
<http://localhost:8080/swagger-ui.html> while the backend is running.
