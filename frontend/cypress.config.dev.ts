import { defineConfig } from "cypress";

/**
 * Cypress configuration for the component sandbox.
 *
 * This config is for sandbox-only accessibility and component tests.
 * It is excluded from code generation (matches **\/*.dev.* exclusion pattern).
 *
 * Usage:
 *   1. Start the sandbox:
 *      npx vite --config vite.config.dev.ts --mode development
 *
 *   2. Run tests:
 *      npx cypress open --config-file cypress.config.dev.ts
 *      npx cypress run --config-file cypress.config.dev.ts
 */
export default defineConfig({
  // Sandbox tests don't use Cypress.env() — disable to suppress deprecation warning
  allowCypressEnv: false,

  e2e: {
    baseUrl: 'http://localhost:5175',

    // Spec files live in src/sandbox/ — excluded from code generation
    specPattern: 'src/sandbox/**/*.cy.ts',

    // No support file needed for sandbox tests (no auth, no custom commands)
    supportFile: false,

    viewportWidth: 1280,
    viewportHeight: 720,

    defaultCommandTimeout: 5000,
  },
});
