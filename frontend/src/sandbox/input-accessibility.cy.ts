/// <reference types="cypress" />

/**
 * Accessibility tests for BaseInput label-input association.
 *
 * These tests run against the component sandbox on port 5175.
 * They are part of the sandbox infrastructure and are NOT included in generated applications.
 *
 * Start the sandbox before running:
 *   cd src/main/resources/codegen/skeleton/frontend
 *   npx vite --config vite.config.dev.ts --mode development
 *
 * Run these tests:
 *   npx cypress open --config-file cypress.config.dev.ts
 *   npx cypress run --config-file cypress.config.dev.ts
 */
describe('Input Accessibility - Label/Input Association', () => {
  beforeEach(() => {
    cy.visit('/');
  });

  describe('TextInput - explicit id prop', () => {
    beforeEach(() => {
      cy.contains('h2', 'TextInput Component').parent().click();
    });

    it('label[for] attribute matches the input id', () => {
      cy.get('label[for="sandbox-full-name"]').should('exist');
    });

    it('clicking the label focuses the associated input', () => {
      cy.get('label[for="sandbox-full-name"]').click();
      cy.focused().should('have.attr', 'id', 'sandbox-full-name');
    });

    it('email label[for] attribute matches the email input id', () => {
      cy.get('label[for="sandbox-email"]').should('exist');
    });

    it('clicking the email label focuses the email input', () => {
      cy.get('label[for="sandbox-email"]').click();
      cy.focused().should('have.attr', 'id', 'sandbox-email');
    });
  });

  describe('TextInput - useId fallback (no explicit id prop)', () => {
    beforeEach(() => {
      cy.contains('h2', 'TextInput Component').parent().click();
    });

    it('a labeled input without explicit id has a working label-input association', () => {
      // The "Username" TextInput has a label but no explicit id prop in the sandbox.
      // useId() generates the id; this test verifies the label[for] points to a real input
      // and that clicking the label focuses it.
      cy.contains('label', 'Username').then(($label) => {
        const forValue = $label.attr('for');
        expect(forValue).to.exist;
        cy.get(`input[id="${forValue}"]`).should('exist');
        cy.wrap($label).click();
        cy.focused().should('have.attr', 'id', forValue);
      });
    });
  });

  describe('SelectInput - explicit id prop', () => {
    beforeEach(() => {
      cy.contains('h2', 'SelectInput Component').parent().click();
    });

    it('select label[for] attribute matches the select id', () => {
      cy.get('label[for="sandbox-role-select"]').should('exist');
    });

    it('clicking the select label focuses the associated select', () => {
      cy.get('label[for="sandbox-role-select"]').click();
      cy.focused().should('have.attr', 'id', 'sandbox-role-select');
    });
  });

  describe('SelectInput - useId fallback (no explicit id prop)', () => {
    beforeEach(() => {
      cy.contains('h2', 'SelectInput Component').parent().click();
    });

    it('a labeled select without explicit id has a working label-select association', () => {
      // The "Department" SelectInput has a label but no explicit id prop.
      // useId() generates the id; verify the label[for] points to a real select.
      cy.contains('label', 'Department').then(($label) => {
        const forValue = $label.attr('for');
        expect(forValue).to.exist;
        cy.get(`select[id="${forValue}"]`).should('exist');
        cy.wrap($label).click();
        cy.focused().should('have.attr', 'id', forValue);
      });
    });
  });

  describe('DateInput - explicit id prop', () => {
    beforeEach(() => {
      cy.contains('h2', 'DateInput Component').parent().click();
    });

    it('date label[for] attribute matches the date input id', () => {
      cy.get('label[for="sandbox-birth-date"]').should('exist');
    });

    it('clicking the date label focuses the associated date input', () => {
      cy.get('label[for="sandbox-birth-date"]').click();
      cy.focused().should('have.attr', 'id', 'sandbox-birth-date');
    });
  });

  describe('DateInput - useId fallback (no explicit id prop)', () => {
    beforeEach(() => {
      cy.contains('h2', 'DateInput Component').parent().click();
    });

    it('a labeled date input without explicit id has a working label-input association', () => {
      // The "With Description" DateInput has a label but no explicit id prop.
      // useId() generates the id; verify the label[for] points to a real input.
      cy.contains('label', 'With Description').then(($label) => {
        const forValue = $label.attr('for');
        expect(forValue).to.exist;
        cy.get(`input[id="${forValue}"]`).should('exist');
        cy.wrap($label).click();
        cy.focused().should('have.attr', 'id', forValue);
      });
    });
  });

  describe('Form fields - id from config.key', () => {
    beforeEach(() => {
      cy.contains('h2', 'Form Component').parent().click();
    });

    it('Form-rendered TextInput has id matching the field key', () => {
      // The sandbox has multiple Form demos with the same field keys, producing
      // duplicate ids in the DOM. We use .first() to target the first instance
      // and verify that fields.tsx passes id={config.key} correctly.
      cy.get('label[for="firstName"]').first().should('exist');
      cy.get('input[id="firstName"]').first().should('exist');
    });

    it('clicking a Form field label focuses the associated input', () => {
      cy.get('label[for="firstName"]').first().click();
      cy.focused().should('have.attr', 'id', 'firstName');
    });

    it('Form-rendered SelectInput has id matching the field key', () => {
      cy.get('label[for="role"]').first().should('exist');
      cy.get('select[id="role"]').first().should('exist');
    });

    it('Form-rendered DateInput has id matching the field key', () => {
      cy.get('label[for="birthDate"]').first().should('exist');
      cy.get('input[id="birthDate"]').first().should('exist');
    });
  });

  describe('readOnly mode - htmlFor suppressed', () => {
    beforeEach(() => {
      cy.contains('h2', 'TextInput Component').parent().click();
    });

    it('readOnly inputs do not have htmlFor on their label', () => {
      // In readOnly mode, BaseInput suppresses htmlFor because the interactive
      // input is replaced by a <span> with no id.
      cy.contains('label', 'Customer Name').should('not.have.attr', 'for');
    });
  });
});
