/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/customer-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /customer/customer-maintenance-screen-add-change-delete-display/:customerCode/:mode
  verified in App.tsx line 59 (routeConfigs array, id: 'WWCUSTS_MAINTENANCE',
  component: CustomerMaintenanceScreenAddChangeDeleteDisplayPage)

API Endpoints Validated:
- GET  /api/v1/customer/customers/{customerCode} verified in customer-api.ts line 56 (getCustomer)
- POST /api/v1/customer/customers verified in customer-api.ts line 31 (createCustomer)
- PUT  /api/v1/customer/customers/{customerCode} verified in customer-api.ts line 86 (updateCustomer)
- DELETE /api/v1/customer/customers/{customerCode} verified in customer-api.ts line 43 (deleteCustomer)
- POST /api/v1/customer/customers/actions/validate-create verified in customer-api.ts line 112
- POST /api/v1/customer/customers/{customerCode}/actions/validate-change verified in customer-api.ts line 99

Selectors Validated:
- [data-testid="page-layout"] via PageLayout (PageLayout.tsx:73)
- [data-testid="page-header"] via PageLayout (PageLayout.tsx:75)
- [data-testid="page-title"] via PageLayout (PageLayout.tsx:78)
- [data-testid="page-content"] via PageLayout (PageLayout.tsx:106) — sibling, NOT nested in page-layout
- [data-testid="action-btn-cancel"] via GlobalActionsToolbar key 'cancel' (CustomerMaintenanceScreen.tsx:540)
- [data-testid="action-btn-save"] via GlobalActionsToolbar key 'save' (CustomerMaintenanceScreen.tsx:545)
- [data-testid="action-btn-delete"] via GlobalActionsToolbar key 'delete' (CustomerMaintenanceScreen.tsx:562)
- [data-testid="action-btn-orders"] via GlobalActionsToolbar key 'orders' (CustomerMaintenanceScreen.tsx:573)
- [data-testid="action-btn-back"] via GlobalActionsToolbar (PageLayout provides back automatically)
- [data-testid="field-customerCode"] TextInput (CustomerMaintenanceScreen.tsx:611) — div wrapper, use .find('input')
- #name Form field key 'name' (CustomerMaintenanceScreen.tsx:628)
- [data-testid="field-customerGroupCode"] TextInput (CustomerMaintenanceScreen.tsx:751) — div wrapper
- [data-testid="field-customerGroupDescription"] TextInput readOnly=true (CustomerMaintenanceScreen.tsx:778) — span wrapper
- [data-testid="field-repCode"] TextInput (CustomerMaintenanceScreen.tsx:806) — div wrapper
- [data-testid="field-salespersonName"] TextInput readOnly=true (CustomerMaintenanceScreen.tsx:813) — span wrapper
- [data-testid="field-distributorCode"] TextInput (CustomerMaintenanceScreen.tsx:843) — div wrapper
- [data-testid="field-distributorName"] TextInput readOnly=true (CustomerMaintenanceScreen.tsx:850) — span wrapper
- [data-testid="field-dateLoaded"] DateInput (CustomerMaintenanceScreen.tsx:876)
- [data-testid="field-modifiedDate"] DateInput (CustomerMaintenanceScreen.tsx:907)
- [data-testid="field-lastSaleDate"] DateInput (CustomerMaintenanceScreen.tsx:933)
- [data-testid="lookup-dateLoaded"] button (CustomerMaintenanceScreen.tsx:885)
- [data-testid="lookup-modifiedDate"] button (CustomerMaintenanceScreen.tsx:918)
- [data-testid="lookup-lastSaleDate"] button (CustomerMaintenanceScreen.tsx:942)
- [data-testid="conf-customerCode"] span (ConfirmationDialog.tsx:90)
- [data-testid="conf-name"] span (ConfirmationDialog.tsx:96)
- [data-testid="action-btn-confirm"] GlobalActionsToolbar key 'confirm' (ConfirmationDialog.tsx:66)

Validation Date: 2026-10-30
All data verified through static code analysis
*/

describe('Customer Maintenance Screen — Add/Change/Delete/Display (WWCUSTS)', () => {

  // ---------------------------------------------------------------------------
  // VIEW (Display) Mode
  // ---------------------------------------------------------------------------

  describe('View (Display) Mode', () => {
    beforeEach(() => {
      cy.login();

      // Intercept GET customer — GET /api/v1/customer/customers/{customerCode}
      cy.intercept(
        'GET',
        '**/api/v1/customer/customers/CUST001',
        { fixture: 'customer/customer-detail.json' }
      ).as('getCustomer');
    });

    it('should display the page title containing "DISPLAY" for view mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Customer Maintenance')
        .and('contain.text', 'DISPLAY');
    });

    it('should show the DISPLAY mode caption badge', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      // Mode caption badge rendered as <span> with bg-gray-800 class (CustomerMaintenanceScreen.tsx:592)
      cy.get(SELECTORS.customerMaintenance.pageContent)
        .should('contain.text', 'DISPLAY');
    });

    it('should display the customer code as read-only (disabled input) in view mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      // readOnly=false but disabled=true in non-add mode → wrapper is <div>, input is disabled
      cy.get(SELECTORS.customerMaintenance.fieldCustomerCode)
        .find('input')
        .should('have.value', 'CUST001')
        .and('be.disabled');
    });

    it('should display the customer name field loaded from API in view mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.fieldName)
        .should('have.value', 'Acme Corporation')
        .and('be.disabled');
    });

    it('should display read-only description fields in view mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      // readOnly=true → wrapper is <span> → use contain.text
      cy.get(SELECTORS.customerMaintenance.fieldCustomerGroupDescription)
        .should('contain.text', 'Premium Accounts');

      cy.get(SELECTORS.customerMaintenance.fieldSalespersonName)
        .should('contain.text', 'Alice Anderson');

      cy.get(SELECTORS.customerMaintenance.fieldDistributorName)
        .should('contain.text', 'Main Distributor Corp');
    });

    it('should NOT display Save or Delete buttons in view mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.saveButton).should('not.exist');
      cy.get(SELECTORS.customerMaintenance.deleteButton).should('not.exist');
    });

    it('should display the Orders button in view mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageHeader).within(() => {
        cy.get(SELECTORS.customerMaintenance.ordersButton).should('be.visible');
      });
    });

    it('should NOT display date lookup buttons in view mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.lookupDateLoaded).should('not.exist');
      cy.get(SELECTORS.customerMaintenance.lookupModifiedDate).should('not.exist');
      cy.get(SELECTORS.customerMaintenance.lookupLastSaleDate).should('not.exist');
    });

    it('should navigate back to customer list when Cancel button is clicked', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'view'));
      cy.wait('@getCustomer');

      // view mode has no cancel button — back button navigates back
      cy.get(SELECTORS.customerMaintenance.pageHeader).within(() => {
        cy.get(SELECTORS.customerMaintenance.backButton).click();
      });

      cy.url().should('include', '/customer/customer-list-screen-work-with-customers');
    });
  });

  // ---------------------------------------------------------------------------
  // EDIT (Change) Mode
  // ---------------------------------------------------------------------------

  describe('Edit (Change) Mode', () => {
    beforeEach(() => {
      cy.login();

      cy.intercept(
        'GET',
        '**/api/v1/customer/customers/CUST001',
        { fixture: 'customer/customer-detail.json' }
      ).as('getCustomer');
    });

    it('should display the page title containing "UPDATE" for edit mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageTitle)
        .should('contain.text', 'UPDATE');
    });

    it('should display the UPDATE mode caption badge', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageContent)
        .should('contain.text', 'UPDATE');
    });

    it('should render customer code as disabled (protected) in edit mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      // isCodeProtected = mode !== 'add' → always disabled in edit
      cy.get(SELECTORS.customerMaintenance.fieldCustomerCode)
        .find('input')
        .should('have.value', 'CUST001')
        .and('be.disabled');
    });

    it('should render customer name as editable in edit mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.fieldName)
        .should('have.value', 'Acme Corporation')
        .and('not.be.disabled');
    });

    it('should display Cancel and Save buttons in edit mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageHeader).within(() => {
        cy.get(SELECTORS.customerMaintenance.cancelButton).should('be.visible');
        cy.get(SELECTORS.customerMaintenance.saveButton).should('be.visible');
      });
    });

    it('should display date lookup buttons in edit mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.lookupDateLoaded).should('be.visible');
      cy.get(SELECTORS.customerMaintenance.lookupModifiedDate).should('be.visible');
      cy.get(SELECTORS.customerMaintenance.lookupLastSaleDate).should('be.visible');
    });

    it('should enable Save button only after a field is changed (isDirty)', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      // Save is disabled when !isDirty
      cy.get(SELECTORS.customerMaintenance.saveButton).should('be.disabled');

      // Edit the name field to make the form dirty
      cy.get(SELECTORS.customerMaintenance.fieldName).clear().type('Acme Corp Updated');

      cy.get(SELECTORS.customerMaintenance.saveButton).should('not.be.disabled');
    });

    it('should show confirmation dialog after successful validation on save', () => {
      // Intercept validate-change — POST /api/v1/customer/customers/{code}/actions/validate-change
      cy.intercept(
        'POST',
        '**/api/v1/customer/customers/CUST001/actions/validate-change',
        { fixture: 'customer/customer-validation-success.json' }
      ).as('validateChange');

      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.fieldName).clear().type('Acme Corp Updated');
      cy.get(SELECTORS.customerMaintenance.saveButton).click();
      cy.wait('@validateChange');

      // Confirmation dialog should appear with conf-customerCode and conf-name fields
      cy.get(SELECTORS.confirmationDialog.confCustomerCode)
        .should('be.visible')
        .and('contain.text', 'CUST001');
      cy.get(SELECTORS.confirmationDialog.confName)
        .should('be.visible')
        .and('contain.text', 'Acme Corp Updated');
    });

    it('should show field-level error for name when validate-change returns error on name', () => {
      cy.intercept(
        'POST',
        '**/api/v1/customer/customers/CUST001/actions/validate-change',
        { fixture: 'customer/customer-validation-error.json' }
      ).as('validateChangeError');

      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      // Clear the name to trigger OEM0012 validation error
      cy.get(SELECTORS.customerMaintenance.fieldName).clear().type(' ');
      cy.get(SELECTORS.customerMaintenance.saveButton).click();
      cy.wait('@validateChangeError');

      // Confirmation dialog should NOT appear; field-level error should show
      cy.get(SELECTORS.confirmationDialog.confCustomerCode).should('not.exist');
      cy.get(SELECTORS.customerMaintenance.errorName)
        .should('be.visible')
        .and('contain.text', 'Customer name must not be blank.');
    });

    it('should call PUT /api/v1/customer/customers/{code} when confirmation is confirmed', () => {
      cy.intercept(
        'POST',
        '**/api/v1/customer/customers/CUST001/actions/validate-change',
        { fixture: 'customer/customer-validation-success.json' }
      ).as('validateChange');

      cy.intercept(
        'PUT',
        '**/api/v1/customer/customers/CUST001',
        { fixture: 'customer/customer-detail.json' }
      ).as('updateCustomer');

      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.fieldName).clear().type('Acme Corp Updated');
      cy.get(SELECTORS.customerMaintenance.saveButton).click();
      cy.wait('@validateChange');

      // Click Confirm in the dialog
      cy.get(SELECTORS.confirmationDialog.confirmButton).click();
      cy.wait('@updateCustomer');

      // After save, mode switches to view (page stays on same URL, title changes to DISPLAY)
      cy.get(SELECTORS.customerMaintenance.pageTitle).should('contain.text', 'DISPLAY');
    });

    it('should navigate back to customer list when Cancel is clicked from the edit page', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageHeader).within(() => {
        cy.get(SELECTORS.customerMaintenance.cancelButton).click();
      });

      cy.url().should('include', '/customer/customer-list-screen-work-with-customers');
    });
  });

  // ---------------------------------------------------------------------------
  // ADD Mode
  // ---------------------------------------------------------------------------

  describe('Add Mode', () => {
    beforeEach(() => {
      cy.login();
    });

    it('should display the page title containing "ADDITION" for add mode', () => {
      cy.visit(URLS.customerMaintenance('new', 'add'));

      cy.get(SELECTORS.customerMaintenance.pageTitle)
        .should('be.visible')
        .and('contain.text', 'ADDITION');
    });

    it('should render the ADDITION mode caption badge', () => {
      cy.visit(URLS.customerMaintenance('new', 'add'));

      cy.get(SELECTORS.customerMaintenance.pageContent)
        .should('contain.text', 'ADDITION');
    });

    it('should render customer code field as editable in add mode', () => {
      cy.visit(URLS.customerMaintenance('new', 'add'));

      // isCodeProtected = mode !== 'add' → NOT protected in add mode
      cy.get(SELECTORS.customerMaintenance.fieldCustomerCode)
        .find('input')
        .should('not.be.disabled')
        .and('have.value', '');
    });

    it('should display Cancel and Save buttons in add mode', () => {
      cy.visit(URLS.customerMaintenance('new', 'add'));

      cy.get(SELECTORS.customerMaintenance.pageHeader).within(() => {
        cy.get(SELECTORS.customerMaintenance.cancelButton).should('be.visible');
        cy.get(SELECTORS.customerMaintenance.saveButton).should('be.visible');
      });
    });

    it('should display date lookup buttons in add mode', () => {
      cy.visit(URLS.customerMaintenance('new', 'add'));

      cy.get(SELECTORS.customerMaintenance.lookupDateLoaded).should('be.visible');
      cy.get(SELECTORS.customerMaintenance.lookupModifiedDate).should('be.visible');
      cy.get(SELECTORS.customerMaintenance.lookupLastSaleDate).should('be.visible');
    });

    it('should default dateLoaded to today in add mode', () => {
      cy.visit(URLS.customerMaintenance('new', 'add'));

      // DateInput renders an inner input with today's date (format yyyy-MM-dd)
      const today = new Date().toISOString().split('T')[0];
      cy.get(SELECTORS.customerMaintenance.fieldDateLoaded)
        .find('input')
        .should('have.value', today);
    });

    it('should show confirmation dialog after successful validate-create on save', () => {
      // Intercept validate-create — POST /api/v1/customer/customers/actions/validate-create
      cy.intercept(
        'POST',
        '**/api/v1/customer/customers/actions/validate-create',
        { fixture: 'customer/customer-validation-success.json' }
      ).as('validateCreate');

      cy.visit(URLS.customerMaintenance('new', 'add'));

      // Fill required fields: customerCode and name
      cy.get(SELECTORS.customerMaintenance.fieldCustomerCode)
        .find('input')
        .type('NEWCUST01');
      cy.get(SELECTORS.customerMaintenance.fieldName).type('New Customer Corp');

      cy.get(SELECTORS.customerMaintenance.saveButton).click();
      cy.wait('@validateCreate');

      // Confirmation dialog must appear
      cy.get(SELECTORS.confirmationDialog.confCustomerCode)
        .should('be.visible')
        .and('contain.text', 'NEWCUST01');
      cy.get(SELECTORS.confirmationDialog.confName)
        .should('be.visible')
        .and('contain.text', 'New Customer Corp');
    });

    it('should call POST /api/v1/customer/customers when confirmation is confirmed', () => {
      cy.intercept(
        'POST',
        '**/api/v1/customer/customers/actions/validate-create',
        { fixture: 'customer/customer-validation-success.json' }
      ).as('validateCreate');

      cy.intercept(
        'POST',
        '**/api/v1/customer/customers',
        { fixture: 'customer/customer-detail.json' }
      ).as('createCustomer');

      cy.visit(URLS.customerMaintenance('new', 'add'));

      cy.get(SELECTORS.customerMaintenance.fieldCustomerCode)
        .find('input')
        .type('NEWCUST01');
      cy.get(SELECTORS.customerMaintenance.fieldName).type('New Customer Corp');

      cy.get(SELECTORS.customerMaintenance.saveButton).click();
      cy.wait('@validateCreate');

      cy.get(SELECTORS.confirmationDialog.confirmButton).click();
      cy.wait('@createCustomer');

      // After save, mode switches to view
      cy.get(SELECTORS.customerMaintenance.pageTitle).should('contain.text', 'DISPLAY');
    });

    it('should navigate to customer list when Cancel is clicked from add mode', () => {
      cy.visit(URLS.customerMaintenance('new', 'add'));

      cy.get(SELECTORS.customerMaintenance.pageHeader).within(() => {
        cy.get(SELECTORS.customerMaintenance.cancelButton).click();
      });

      cy.url().should('include', '/customer/customer-list-screen-work-with-customers');
    });
  });

  // ---------------------------------------------------------------------------
  // DELETE Mode
  // ---------------------------------------------------------------------------

  describe('Delete Mode', () => {
    beforeEach(() => {
      cy.login();

      cy.intercept(
        'GET',
        '**/api/v1/customer/customers/CUST001',
        { fixture: 'customer/customer-detail.json' }
      ).as('getCustomer');
    });

    it('should display the page title containing "DELETE" for delete mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'delete'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageTitle)
        .should('contain.text', 'DELETE');
    });

    it('should display Cancel and Delete buttons in delete mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'delete'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageHeader).within(() => {
        cy.get(SELECTORS.customerMaintenance.cancelButton).should('be.visible');
        cy.get(SELECTORS.customerMaintenance.deleteButton).should('be.visible');
      });
    });

    it('should NOT display Save button in delete mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'delete'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.saveButton).should('not.exist');
    });

    it('should render all fields as read-only (disabled) in delete mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'delete'));
      cy.wait('@getCustomer');

      // areFieldsProtected = true in delete mode → all form inputs disabled
      cy.get(SELECTORS.customerMaintenance.fieldCustomerCode)
        .find('input')
        .should('be.disabled');
      cy.get(SELECTORS.customerMaintenance.fieldName)
        .should('be.disabled');
    });

    it('should show confirmation dialog when Delete button is clicked', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'delete'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.deleteButton).click();

      // Confirmation dialog should appear immediately (no validation step for delete)
      cy.get(SELECTORS.confirmationDialog.confCustomerCode)
        .should('be.visible')
        .and('contain.text', 'CUST001');
    });

    it('should call DELETE /api/v1/customer/customers/{code} when confirmation is confirmed', () => {
      cy.intercept(
        'DELETE',
        '**/api/v1/customer/customers/CUST001',
        { statusCode: 204, body: null }
      ).as('deleteCustomer');

      cy.visit(URLS.customerMaintenance('CUST001', 'delete'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.deleteButton).click();
      cy.get(SELECTORS.confirmationDialog.confirmButton).click();
      cy.wait('@deleteCustomer');

      // After delete, navigates to customer list
      cy.url().should('include', '/customer/customer-list-screen-work-with-customers');
    });

    it('should navigate to customer list when Cancel is clicked from delete mode', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'delete'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.pageHeader).within(() => {
        cy.get(SELECTORS.customerMaintenance.cancelButton).click();
      });

      cy.url().should('include', '/customer/customer-list-screen-work-with-customers');
    });
  });

  // ---------------------------------------------------------------------------
  // Confirmation Dialog
  // ---------------------------------------------------------------------------

  describe('Confirmation Dialog', () => {
    beforeEach(() => {
      cy.login();

      cy.intercept(
        'GET',
        '**/api/v1/customer/customers/CUST001',
        { fixture: 'customer/customer-detail.json' }
      ).as('getCustomer');

      cy.intercept(
        'POST',
        '**/api/v1/customer/customers/CUST001/actions/validate-change',
        { fixture: 'customer/customer-validation-success.json' }
      ).as('validateChange');
    });

    it('should display all confirmation fields from the fixture data', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.fieldName).clear().type('Updated Name');
      cy.get(SELECTORS.customerMaintenance.saveButton).click();
      cy.wait('@validateChange');

      // Verify key confirmation fields are populated from the form values
      cy.get(SELECTORS.confirmationDialog.confCustomerCode).should('contain.text', 'CUST001');
      cy.get(SELECTORS.confirmationDialog.confName).should('contain.text', 'Updated Name');
    });

    it('should navigate back to customer list when Cancel is clicked on the confirmation dialog', () => {
      cy.visit(URLS.customerMaintenance('CUST001', 'edit'));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.customerMaintenance.fieldName).clear().type('Test Name');
      cy.get(SELECTORS.customerMaintenance.saveButton).click();
      cy.wait('@validateChange');

      // Cancel on confirmation dialog navigates to customer list (CustomerMaintenanceScreen.tsx:512-516)
      cy.get(SELECTORS.confirmationDialog.cancelButton).click();

      cy.url().should('include', '/customer/customer-list-screen-work-with-customers');
    });
  });

  // ---------------------------------------------------------------------------
  // Loading state
  // ---------------------------------------------------------------------------

  describe('Loading state', () => {
    it('should show loading indicator while fetching customer data in view mode', () => {
      cy.login();

      cy.intercept('GET', '**/api/v1/customer/customers/CUST001', (req) => {
        req.reply((res) => {
          res.setDelay(500);
          res.send({ fixture: 'customer/customer-detail.json' });
        });
      }).as('getCustomerDelayed');

      cy.visit(URLS.customerMaintenance('CUST001', 'view'));

      // PageLayout shows loading-spinner while isLoading is true
      cy.get('[data-testid="loading-spinner"]').should('be.visible');

      cy.wait('@getCustomerDelayed');

      cy.get('[data-testid="loading-spinner"]').should('not.exist');
    });
  });
});
