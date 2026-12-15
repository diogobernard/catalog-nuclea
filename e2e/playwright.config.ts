import { defineConfig, devices } from '@playwright/test';
import { backendPort, backendUrl, frontendPort, frontendUrl, mongoUri } from './env';

const SERVER_START_TIMEOUT_MS = 240_000;
const GRACEFUL_SHUTDOWN = { signal: 'SIGTERM', timeout: 15_000 } as const;

export default defineConfig({
  testDir: '.',
  testMatch: '*.spec.ts',
  globalSetup: './global-setup.ts',
  fullyParallel: true,
  forbidOnly: Boolean(process.env.CI),
  retries: process.env.CI ? 1 : 0,
  reporter: [['list'], ['html', { open: 'never' }]],
  use: {
    baseURL: frontendUrl,
    trace: 'on-first-retry',
    screenshot: 'only-on-failure',
    acceptDownloads: true,
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: [
    {
      command: './mvnw -pl app -am spring-boot:run',
      cwd: '../backend',
      url: `${backendUrl}/actuator/health`,
      reuseExistingServer: false,
      timeout: SERVER_START_TIMEOUT_MS,
      gracefulShutdown: GRACEFUL_SHUTDOWN,
      env: {
        SERVER_PORT: backendPort,
        SPRING_DATA_MONGODB_URI: mongoUri,
        CATALOG_CORS_ALLOWED_ORIGINS: frontendUrl,
      },
    },
    {
      command: `npm run dev -- --port ${frontendPort} --strictPort`,
      cwd: '../frontend',
      url: frontendUrl,
      reuseExistingServer: false,
      gracefulShutdown: GRACEFUL_SHUTDOWN,
      env: { VITE_API_URL: backendUrl },
    },
  ],
});
