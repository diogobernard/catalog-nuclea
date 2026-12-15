import 'dotenv/config';

const DEFAULT_BACKEND_PORT = '18080';
const DEFAULT_FRONTEND_PORT = '15173';
const DEFAULT_MONGO_URI = 'mongodb://localhost:27017/catalog-e2e';

export const backendPort = process.env.E2E_BACKEND_PORT ?? DEFAULT_BACKEND_PORT;
export const frontendPort = process.env.E2E_FRONTEND_PORT ?? DEFAULT_FRONTEND_PORT;
export const mongoUri = process.env.E2E_MONGO_URI ?? DEFAULT_MONGO_URI;
export const backendUrl = `http://localhost:${backendPort}`;
export const frontendUrl = `http://localhost:${frontendPort}`;
