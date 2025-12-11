# Load Testing with k6

## Prerequisites

Install k6:
- macOS: `brew install k6`
- Linux: See [k6 installation guide](https://k6.io/docs/getting-started/installation/)
- Windows: Download from [k6 releases](https://github.com/grafana/k6/releases)

## Running Load Tests

### 1. Start the application

Make sure the Java application is running and accessible:
```bash
# From java-app directory
./mvnw spring-boot:run
# Or via docker-compose (see main README)
```

### 2. Run load tests

```bash
# Basic run
k6 run load/k6.js

# With custom base URL
BASE_URL=http://localhost:8080 k6 run load/k6.js

# With more verbose output
k6 run --out json=load-test-results.json load/k6.js
```

## Test Scenarios

The load test script (`k6.js`) includes:

1. **Smoke Test** (30s): 2 VU to verify basic functionality
2. **Load Test** (5 minutes): Gradual ramp-up to 10 VU, sustained load
3. **Spike Test** (3 minutes): Spike to 20 VU to test system under stress

## Metrics Collected

- **RPS** (Requests Per Second): Throughput
- **Latency**: p50, p95, p99 percentiles
- **Error Rate**: Percentage of failed requests
- **Response Time**: Average, min, max

## Thresholds

The test fails if:
- 95% of requests take longer than 500ms
- 99% of requests take longer than 1000ms
- Error rate exceeds 1%

## Results

Results are printed to stdout and saved to `load-test-results.json` (if using `--out json`).

Example output:
```
✓ GET /api/laptops status is 200
✓ GET /api/laptops response time < 500ms
✓ POST /api/laptops/add status is 200
...
```

