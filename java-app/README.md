# ShopAPI - Java Application

Backend API for an electronics store management system. Built with Spring Boot 2.6.4 and PostgreSQL.

## Architecture

### Components

- **Spring Boot Application**: RESTful API server running on port 8080
- **PostgreSQL Database**: Data persistence layer (port 5432)
- **Spring Data JPA**: ORM layer for database operations
- **SpringDoc OpenAPI**: API documentation (Swagger UI)

### Technology Stack

- **Java 17**
- **Spring Boot 2.6.4**
- **Spring Data JPA**
- **PostgreSQL**
- **Maven** (build tool)
- **JUnit 5** (testing)

### Project Structure

```
java-app/
├── src/
│   ├── main/
│   │   ├── java/testtask/shift/shopapi/
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── service/         # Business logic layer
│   │   │   ├── repository/     # Data access layer
│   │   │   └── model/           # Domain models
│   │   └── resources/
│   │       └── application.properties
│   └── test/                    # Unit tests
├── load/                        # Load testing scripts (k6)
├── pom.xml                      # Maven configuration
└── README.md                    # This file
```

## Prerequisites

- **Java 17+** (JDK)
- **Maven 3.6+** (or use included Maven wrapper `./mvnw`)
- **PostgreSQL 12+** (for local development)
- **Docker & Docker Compose** (for containerized deployment)

## Local Development Setup

### 1. Database Setup

Start PostgreSQL using Docker:

```bash
docker run -d \
  --name shop-postgres \
  -e POSTGRES_DB=shop \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=shopAPI \
  -p 5432:5432 \
  postgres:13
```

Or use the provided `docker-compose.yml` (see Docker section below).

### 2. Application Configuration

Edit `src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/shop
spring.datasource.username=postgres
spring.datasource.password=shopAPI
spring.jpa.hibernate.ddl-auto=update
```

### 3. Build and Run

```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## Docker Deployment

### Using Docker Compose

```bash
# Build and start all services
docker-compose up -d --build

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### Manual Docker Build

```bash
# Build Docker image
docker build -t shopapi:latest .

# Run container (requires external PostgreSQL)
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/shop \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=shopAPI \
  shopapi:latest
```

## API Documentation

### Swagger UI

Once the application is running, access the interactive API documentation:

```
http://localhost:8080/swagger-ui/index.html
```

### API Endpoints

#### Laptops

- `GET /api/laptops` - Get all laptops
- `GET /api/laptops/{id}` - Get laptop by ID
- `POST /api/laptops/add` - Create new laptop
- `PUT /api/laptops/{id}` - Update laptop

#### Monitors

- `GET /api/monitors` - Get all monitors
- `GET /api/monitors/{id}` - Get monitor by ID
- `POST /api/monitors/add` - Create new monitor
- `PUT /api/monitors/{id}` - Update monitor

#### Hard Drives

- `GET /api/hdds` - Get all hard drives
- `GET /api/hdds/{id}` - Get hard drive by ID
- `POST /api/hdds/add` - Create new hard drive
- `PUT /api/hdds/{id}` - Update hard drive

#### Personal Computers

- `GET /api/pcs` - Get all PCs
- `GET /api/pcs/{id}` - Get PC by ID
- `POST /api/pcs/add` - Create new PC
- `PUT /api/pcs/{id}` - Update PC

### Example Requests

#### Create a Laptop

```bash
curl -X POST http://localhost:8080/api/laptops/add \
  -H "Content-Type: application/json" \
  -d '{
    "seriesNumber": "SN-001",
    "producer": "Dell",
    "price": 999.99,
    "numberOfProductsInStock": 10,
    "size": "Inch13"
  }'
```

#### Get All Laptops

```bash
curl http://localhost:8080/api/laptops
```

#### Get Laptop by ID

```bash
curl http://localhost:8080/api/laptops/1
```

## Testing

### Unit Tests

Run all unit tests:

```bash
./mvnw test
```

Test coverage includes:
- Controller layer tests (REST endpoints)
- Service layer tests (business logic)
- Model validation tests

### Load Testing

See `load/README.md` for detailed instructions on running k6 load tests.

Quick start:

```bash
# Install k6 (if not already installed)
brew install k6  # macOS

# Run load tests
BASE_URL=http://localhost:8080 k6 run load/k6.js
```

The load test script includes:
- Smoke test (2 VU, 30s)
- Load test (10 VU, 5 minutes)
- Spike test (20 VU, 3 minutes)

Metrics collected:
- RPS (Requests Per Second)
- Latency (p50, p95, p99)
- Error rate

## Configuration

### Environment Variables

- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `SERVER_PORT` - Application port (default: 8080)

### Application Properties

Key properties in `application.properties`:

- `spring.jpa.hibernate.ddl-auto=update` - Auto-create/update database schema
- `server.error.include-stacktrace=never` - Hide stack traces in error responses

## Troubleshooting

### Database Connection Issues

- Verify PostgreSQL is running: `docker ps`
- Check connection string in `application.properties`
- Ensure database `shop` exists and credentials are correct

### Port Already in Use

Change the port in `application.properties`:
```properties
server.port=8081
```

### Build Failures

- Ensure Java 17+ is installed: `java -version`
- Clean Maven cache: `./mvnw clean`
- Check network connectivity for Maven dependencies

### Test Failures

- Ensure database is accessible for integration tests
- Check that all required environment variables are set
- Review test logs in `target/surefire-reports/`

## CI/CD

This project includes GitHub Actions workflow for:
- Automated builds
- Unit test execution
- Docker image building
- (Optional) Deployment to container registry

See `.github/workflows/ci.yml` for details.

## License

MIT License - see LICENSE file in repository root.

## Credits

Original codebase provided by НОЦ "Высшая IT-школа" ТГУ (SHIFT Lab 2022).
