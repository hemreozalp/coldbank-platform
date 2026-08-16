import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    ingestion: {
      executor: 'constant-arrival-rate',
      rate: 100,
      timeUnit: '1s',
      duration: '5m',
      preAllocatedVUs: 50,
      maxVUs: 200,
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<500'],
  },
};

const baseUrl = __ENV.INGESTION_URL || 'http://localhost:8082';
const shipmentId = __ENV.SHIPMENT_ID || '00000000-0000-0000-0000-000000000001';
const deviceId = __ENV.DEVICE_ID || 'k6-sensor-001';

function uuid() {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (character) => {
    const random = Math.floor(Math.random() * 16);
    const value = character === 'x' ? random : (random & 0x3) | 0x8;
    return value.toString(16);
  });
}

export default function () {
  const payload = JSON.stringify({
    readingId: uuid(), shipmentId, deviceId,
    temperature: 5 + (Math.random() - 0.5),
    humidity: 50 + (Math.random() - 0.5) * 4,
    latitude: 41.0082, longitude: 28.9784,
    batteryLevel: 85, doorOpen: false,
    recordedAt: new Date().toISOString(),
  });
  const response = http.post(`${baseUrl}/api/v1/telemetry/readings`, payload, {
    headers: { 'Content-Type': 'application/json', 'X-Correlation-Id': uuid() },
  });
  check(response, { 'telemetry accepted': (result) => result.status === 202 });
}
