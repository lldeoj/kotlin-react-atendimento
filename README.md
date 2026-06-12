# FlowPay Distribution Service (Kotlin)

Quick start (Docker)

1. Build and start all services (backend, MongoDB, RabbitMQ, frontend):

```powershell
docker-compose up --build -d
```

2. Check running containers and logs:

```powershell
docker-compose ps
docker-compose logs -f app
docker-compose logs -f frontend
docker-compose logs -f rabbitmq
```

Stop and remove:

```powershell
docker-compose down
```

Useful URLs

- Frontend Dashboard: http://localhost:5173
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- API base: http://localhost:8080
- RabbitMQ Management: http://localhost:15672  (user: `guest` / pass: `guest`)
- MongoDB (connection string): `mongodb://localhost:27017/flowpay`
- RabbitMQ AMQP URI: `amqp://guest:guest@localhost:5672`

Developer: frontend (dev server)

```powershell
cd frontend
npm install
npm run dev
```

API highlights

- `POST /requests` -> create request, returns JSON `{ "id": "..." }`
- `GET /requests/{id}` -> get request
- `POST /attendants` -> register attendant
- `POST /attendants/{id}/claim` -> attendant claims next available request

Testing

Run unit and integration tests inside the backend container:

```powershell
docker-compose exec app gradle test
```

Run tests locally (requires Gradle and Java 17+):

```powershell
gradle test
```

Generate test coverage report:

```powershell
gradle test jacocoTestReport
```

The integration tests use Testcontainers for MongoDB and RabbitMQ; ensure Docker is running.

Test files:
- `src/test/kotlin/com/flowpay/service/DispatchServiceTest.kt` — unit tests for dispatch logic
- `src/test/kotlin/com/flowpay/controller/RequestControllerIntegrationTest.kt` — integration tests for requests
- `src/test/kotlin/com/flowpay/controller/AttendantControllerIntegrationTest.kt` — integration tests for attendants
- `src/test/kotlin/com/flowpay/controller/MonitoringControllerIntegrationTest.kt` — integration tests for monitoring

Notes

- The frontend proxies `/api` to the backend at `http://localhost:8080` during development.
- If Docker build fails on the frontend due to npm dependency issues, run `npm install` locally in `frontend/` to generate `package-lock.json`, then rebuild.

