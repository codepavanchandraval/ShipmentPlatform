
import http from 'k6/http';
import { check } from 'k6';
import crypto from 'k6/crypto';

export const options = {
  scenarios: {
    shipment_creation_flow: {
      executor: 'shared-iterations',
      vus: 300,
      iterations: 10000,
      maxDuration: '30s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<1000'],
  },
};

const AUTH_URL = 'http://localhost:9000/oauth2/token';
const SHIPMENT_URL = 'http://localhost:8081/shipment';

const CITIES = [
  'JAIPUR',
  'HYDERABAD',
  'UJJAIN',
  'GURGAON',
  'DELHI',
];

function uuidv4() {
  const bytes = new Uint8Array(crypto.randomBytes(16));

  bytes[6] = (bytes[6] & 0x0f) | 0x40;
  bytes[8] = (bytes[8] & 0x3f) | 0x80;

  const hex = Array.from(
    bytes,
    b => b.toString(16).padStart(2, '0')
  ).join('');

  return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`;
}

function getDistinctCities() {
  const originIdx = Math.floor(Math.random() * CITIES.length);

  let destIdx = Math.floor(Math.random() * (CITIES.length - 1));

  if (destIdx >= originIdx) {
    destIdx++;
  }

  return [CITIES[originIdx], CITIES[destIdx]];
}

// ONE AUTHENTICATION CALL
export function setup() {

  const authRes = http.post(
    AUTH_URL,
    'grant_type=client_credentials&scope=shipment.read%20shipment.write',
    {
      headers: {
        'Authorization': 'Basic c2hpcG1lbnQtY2xpOmRldi1zZWNyZXQ=',
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      timeout: '15s',
    }
  );

  check(authRes, {
    'Authentication successful': r => r.status === 200,
  });

  if (authRes.status !== 200 || !authRes.body) {
    throw new Error(
      `Authentication failed: ${authRes.status} ${authRes.body || ''}`
    );
  }

  const authData = authRes.json();

  if (!authData.access_token) {
    throw new Error('Access token missing');
  }

  console.log('Authentication successful. Starting shipment load test.');

  return {
    accessToken: authData.access_token,
  };
}

// 1000 SHIPMENT CREATION CALLS
export default function (data) {

  const [origin, destination] = getDistinctCities();

  const payload = JSON.stringify({
    reference: `SHP-${uuidv4()}`,
    origin: origin,
    destination: destination,
    weight: Number((Math.random() * 500 + 1).toFixed(2)),
  });

  const shipmentRes = http.post(
    SHIPMENT_URL,
    payload,
    {
      headers: {
        'Authorization': `Bearer ${data.accessToken}`,
        'Content-Type': 'application/json',
      },
      timeout: '15s',
    }
  );

  const success = check(shipmentRes, {
    'Shipment created - 202': r => r.status === 202,
  });

  if (!success) {
    console.error(
      `Shipment failed | Status: ${shipmentRes.status} | Body: ${String(shipmentRes.body || '').substring(0, 300)}`
    );
  }
}
