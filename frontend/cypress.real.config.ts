import { defineConfig } from 'cypress';

export default defineConfig({
  e2e: {
    baseUrl: process.env['E2E_BASE_URL'] || 'http://localhost:4200',
    specPattern: 'cypress/e2e-real/**/*.cy.ts',
    supportFile: 'cypress/support/e2e.ts',
    video: false,
    screenshotOnRunFailure: true,
    defaultCommandTimeout: 10000,
  },
});
