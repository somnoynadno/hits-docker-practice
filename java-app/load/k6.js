import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

// Custom metrics
const errorRate = new Rate('errors');
const responseTime = new Trend('response_time');

// Configuration
export const options = {
    stages: [
        { duration: '30s', target: 2 },   // Smoke test: ramp-up to 2 VU
        { duration: '1m', target: 0 },     // Ramp-down
        { duration: '1m', target: 10 },   // Load test: ramp-up to 10 VU
        { duration: '3m', target: 10 },    // Sustained load
        { duration: '1m', target: 20 },     // Spike: ramp-up to 20 VU
        { duration: '2m', target: 20 },    // Sustained spike
        { duration: '1m', target: 0 },     // Ramp-down
    ],
    thresholds: {
        'http_req_duration': ['p(95)<500', 'p(99)<1000'], // 95% of requests < 500ms, 99% < 1s
        'errors': ['rate<0.01'],                          // Error rate < 1%
        'http_req_failed': ['rate<0.01'],                // Failed requests < 1%
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export default function () {
    // Test GET /api/laptops (list all)
    let res = http.get(`${BASE_URL}/api/laptops`);
    let success = check(res, {
        'GET /api/laptops status is 200': (r) => r.status === 200,
        'GET /api/laptops response time < 500ms': (r) => r.timings.duration < 500,
    });
    errorRate.add(!success);
    responseTime.add(res.timings.duration);
    sleep(1);

    // Test GET /api/laptops/{id} (get by ID - assuming ID 1 exists or will return 404)
    res = http.get(`${BASE_URL}/api/laptops/1`);
    success = check(res, {
        'GET /api/laptops/{id} status is 200 or 404': (r) => r.status === 200 || r.status === 404,
        'GET /api/laptops/{id} response time < 500ms': (r) => r.timings.duration < 500,
    });
    errorRate.add(!success);
    responseTime.add(res.timings.duration);
    sleep(1);

    // Test POST /api/laptops/add (create new)
    const payload = JSON.stringify({
        seriesNumber: `SN-${__VU}-${__ITER}`,
        producer: 'Test Producer',
        price: 999.99,
        numberOfProductsInStock: 10,
        size: 'Inch13'
    });
    const params = {
        headers: { 'Content-Type': 'application/json' },
    };
    res = http.post(`${BASE_URL}/api/laptops/add`, payload, params);
    success = check(res, {
        'POST /api/laptops/add status is 200': (r) => r.status === 200,
        'POST /api/laptops/add response time < 1000ms': (r) => r.timings.duration < 1000,
        'POST /api/laptops/add has response body': (r) => r.body.length > 0,
    });
    errorRate.add(!success);
    responseTime.add(res.timings.duration);
    sleep(1);

    // Test GET /api/monitors (another endpoint)
    res = http.get(`${BASE_URL}/api/monitors`);
    success = check(res, {
        'GET /api/monitors status is 200': (r) => r.status === 200,
        'GET /api/monitors response time < 500ms': (r) => r.timings.duration < 500,
    });
    errorRate.add(!success);
    responseTime.add(res.timings.duration);
    sleep(1);

    // Test GET /api/hdds
    res = http.get(`${BASE_URL}/api/hdds`);
    success = check(res, {
        'GET /api/hdds status is 200': (r) => r.status === 200,
        'GET /api/hdds response time < 500ms': (r) => r.timings.duration < 500,
    });
    errorRate.add(!success);
    responseTime.add(res.timings.duration);
    sleep(1);
}

export function handleSummary(data) {
    return {
        'stdout': textSummary(data, { indent: ' ', enableColors: true }),
        'load-test-results.json': JSON.stringify(data),
    };
}

function textSummary(data, options) {
    const indent = options.indent || '';
    const enableColors = options.enableColors || false;
    
    let summary = '\n';
    summary += `${indent}Load Test Summary\n`;
    summary += `${indent}==================\n\n`;
    
    // Metrics
    if (data.metrics) {
        summary += `${indent}Metrics:\n`;
        for (const [name, metric] of Object.entries(data.metrics)) {
            if (metric.values) {
                summary += `${indent}  ${name}:\n`;
                summary += `${indent}    avg: ${metric.values.avg.toFixed(2)}\n`;
                summary += `${indent}    min: ${metric.values.min.toFixed(2)}\n`;
                summary += `${indent}    max: ${metric.values.max.toFixed(2)}\n`;
                if (metric.values.p95) summary += `${indent}    p95: ${metric.values.p95.toFixed(2)}\n`;
                if (metric.values.p99) summary += `${indent}    p99: ${metric.values.p99.toFixed(2)}\n`;
            }
        }
    }
    
    return summary;
}

