# Final-Year-Project-Resume-Analyzer

Full-stack resume analysis and job matching application.

## Requirements

- Java 21
- Maven
- Node.js and npm

## Run the backend

```powershell
cd backend
mvn clean package
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. Swagger UI is available at
`http://localhost:8080/swagger-ui.html`; H2 Console is at
`http://localhost:8080/h2-console`.
The configured H2 database is in-memory, so application records reset when the
backend process restarts.

The default AI provider is `RULE_BASED`. To use Gemini, set `AI_PROVIDER=GEMINI`
and `GEMINI_API_KEY` before starting the backend.

## Run the frontend

```powershell
cd frontend
npm install
npm run dev
```

Vite listens on `http://localhost:5173`. Set `VITE_API_BASE_URL` to override the
backend URL (defaults to `http://localhost:8080`).
