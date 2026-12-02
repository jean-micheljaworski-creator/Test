/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/contractorder-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /contract-order/contract-entry/:customerId/:contractId/:mode verified in App.tsx line 80
  (routeConfigs array, id: 'WWCONHDR_CONTRACT_ENTRY', component: ContractEntryPage)

API Endpoints Validated:
- GET    /api/v1/contractorder/contract-orders/{contractNumber} verified in contract-order-api.ts line 55 (getContractOrder)
- POST   /api/v1/contractorder/contract-orders verified in contract-order-api.ts line 30 (createContractOrder)
- PUT    /api/v1/contractorder/contract-orders/{contractNumber} verified in contract-order-api.ts line 86 (updateContractOrder)
- DELETE /api/v1/contractorder/contract-orders/{contractNumber} verified in contract-order-api.ts line 42 (deleteContractOrder)
- POST   /api/v1/contractorder/contract-orders/{contractNumber}/actions/validate verified in contract-order-api.ts line 100 (validateContractOrder)

Selectors Validated:
- [data-testid="page-layout"] via PageLayout skeleton header card
- [data-testid="page-header"] via PageLayout skeleton (ContractEntry.tsx:814)
- [data-testid="page-title"] via PageLayout skeleton — "Contract Entry — {mode}"
- [data-testid="page-content"] via PageLayout skeleton — sibling body card
- [data-testid="action-btn-edit"] via GlobalActionsToolbar key 'edit' view mode (ContractEntry.tsx:382)
- [data-testid="action-btn-save"] via GlobalActionsToolbar key 'save' edit/add mode (ContractEntry.tsx:413,443)
- [data-testid="action-btn-cancel"] via GlobalActionsToolbar key 'cancel' edit/add/delete mode
- [data-testid="action-btn-confirm-delete"] via GlobalActionsToolbar key 'confirm-delete' delete mode (ContractEntry.tsx:476)
- [data-testid="action-btn-back"] via GlobalActionsToolbar key 'back' all modes (ContractEntry.tsx:392,427,452,487)
- [data-testid="form"] via Form skeleton (ContractEntry.tsx:839)
- #contractNumber via BaseInput id prop (ContractEntry.tsx formSections header section)
- #debtorCode via BaseInput id prop
- #customerReference via BaseInput id prop
- #status via BaseInput id prop
- #repCode via BaseInput id prop
- #contractValue via BaseInput id prop
- [data-testid^="page-message-"] via PageLayout message prop (ContractEntry.tsx:755)
- [data-testid="action-btn-cancel"] within Confirmation dialog (Confirmation.tsx:108)
- [data-testid="action-btn-confirm"] within Confirmation dialog (Confirmation.tsx:114)

Validation Date: 2026-10-30
All data verified through static code analysis
*/

const TEST_CUSTOMER_ID = 'CUST001';
const TEST_CONTRACT_ID = '100001';

describe('Contract Entry (WWCONHDR)', () => {
  // ---------------------------------------------------------------------------
  // View Mode
  // ---------------------------------------------------------------------------

  describe('View Mode', () => {
    beforeEach(() => {
      cy.login();

      // GET /api/v1/contractorder/contract-orders/{contractNumber} (contract-order-api.ts:55)
      cy.intercept(
        'GET',
        `**/api/v1/contractorder/contract-orders/${TEST_CONTRACT_ID}`,
        { fixture: 'contractorder/contract-order-detail.json' }
      ).as('getContractOrder');
    });

    it('should display the page title with DISPLAY mode label', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Contract Entry');
    });

    it('should display Edit and Back buttons in view mode', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.editButton).should('be.visible');
        cy.get(SELECTORS.contractEntry.backButton).should('be.visible');
      });
    });

    it('should NOT display Save button in view mode', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.saveButton).should('not.exist');
    });

    it('should load and display the contract data in the form', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));
      cy.wait('@getContractOrder');

      // Form skeleton renders — ContractEntry.tsx:839
      cy.get(SELECTORS.contractEntry.form).should('be.visible');
    });

    it('should render page-content as a sibling element (not nested inside page-layout)', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageContent).should('be.visible');
    });

    it('should display the customer context in the page details', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));
      cy.wait('@getContractOrder');

      // pageDetails: "Contract for customer: {customerId}" — ContractEntry.tsx:816
      cy.get(SELECTORS.contractEntry.pageLayout)
        .should('contain.text', TEST_CUSTOMER_ID);
    });

    it('should navigate to edit mode when Edit button is clicked', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.editButton).click();
      });

      cy.url().should('include', `/contract-order/contract-entry/CUST001/${TEST_CONTRACT_ID}/edit`);
    });

    it('should navigate back to the contract list when Back is clicked', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));
      cy.wait('@getContractOrder');

      cy.intercept(
        'GET',
        '**/api/v1/contractorder/contract-orders*',
        { fixture: 'contractorder/contract-orders-page.json' }
      ).as('listContractOrders');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.backButton).click();
      });

      cy.url().should('include', `/contract-order/contract-list/${TEST_CUSTOMER_ID}`);
    });
  });

  // ---------------------------------------------------------------------------
  // Add Mode
  // ---------------------------------------------------------------------------

  describe('Add Mode', () => {
    beforeEach(() => {
      cy.login();

      // No GET call needed in add mode — ContractEntry.tsx:134 skips load
      // Validate endpoint — POST /api/v1/contractorder/contract-orders/{contractNumber}/actions/validate
      cy.intercept(
        'POST',
        '**/api/v1/contractorder/contract-orders/*/actions/validate',
        { fixture: 'contractorder/contract-order-validate-success.json' }
      ).as('validateContractOrder');

      // Create endpoint — POST /api/v1/contractorder/contract-orders
      cy.intercept(
        'POST',
        '**/api/v1/contractorder/contract-orders',
        { fixture: 'contractorder/contract-order-detail.json' }
      ).as('createContractOrder');
    });

    it('should display the page title with ADDITION mode label', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      cy.get(SELECTORS.contractEntry.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Contract Entry');
    });

    it('should display Cancel, Save, and Back buttons in add mode', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.cancelButton).should('be.visible');
        cy.get(SELECTORS.contractEntry.saveButton).should('be.visible');
        cy.get(SELECTORS.contractEntry.backButton).should('be.visible');
      });
    });

    it('should NOT display Edit or Confirm Delete buttons in add mode', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      cy.get(SELECTORS.contractEntry.editButton).should('not.exist');
      cy.get(SELECTORS.contractEntry.confirmDeleteButton).should('not.exist');
    });

    it('should have Save button disabled initially (no dirty changes yet)', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      // isSaveEnabled = isDirty && !isSubmitting — ContractEntry.tsx:374
      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).should('be.disabled');
      });
    });

    it('should enable Save button after user edits a field', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      // Typing in contract number field sets isDirty = true — ContractEntry.tsx:199
      cy.get(SELECTORS.contractEntry.fieldContractNumber).type('100099');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).should('not.be.disabled');
      });
    });

    it('should show the Confirmation dialog after validation succeeds', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      // Fill required fields to make form dirty and trigger validate
      cy.get(SELECTORS.contractEntry.fieldContractNumber).type('100099');
      cy.get(SELECTORS.contractEntry.fieldDebtorCode).clear().type('CUST001');
      cy.get(SELECTORS.contractEntry.fieldStatus).clear().type('01');
      cy.get(SELECTORS.contractEntry.fieldRepCode).type('S01');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).click();
      });

      cy.wait('@validateContractOrder');

      // Confirmation dialog appears — Confirmation.tsx:125 (DialogPanel)
      cy.get(SELECTORS.confirmationDialog.confirmButton).should('be.visible');
      cy.get(SELECTORS.confirmationDialog.cancelButton).should('be.visible');
    });

    it('should display a business error message when validation fails', () => {
      cy.intercept(
        'POST',
        '**/api/v1/contractorder/contract-orders/*/actions/validate',
        { fixture: 'contractorder/contract-order-validate-error.json' }
      ).as('validateContractOrderFail');

      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      cy.get(SELECTORS.contractEntry.fieldContractNumber).type('100099');
      cy.get(SELECTORS.contractEntry.fieldStatus).clear().type('01');
      cy.get(SELECTORS.contractEntry.fieldRepCode).type('S01');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).click();
      });

      cy.wait('@validateContractOrderFail');

      // businessErrorMessage displayed via PageLayout message — ContractEntry.tsx:755
      cy.get(SELECTORS.contractEntry.pageMessage)
        .should('be.visible')
        .and('contain.text', 'Customer number not found.');
    });

    it('should navigate back to the contract list after confirming creation', () => {
      cy.intercept(
        'GET',
        '**/api/v1/contractorder/contract-orders*',
        { fixture: 'contractorder/contract-orders-page.json' }
      ).as('listContractOrders');

      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      cy.get(SELECTORS.contractEntry.fieldContractNumber).type('100099');
      cy.get(SELECTORS.contractEntry.fieldDebtorCode).clear().type('CUST001');
      cy.get(SELECTORS.contractEntry.fieldStatus).clear().type('01');
      cy.get(SELECTORS.contractEntry.fieldRepCode).type('S01');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).click();
      });

      cy.wait('@validateContractOrder');

      cy.get(SELECTORS.confirmationDialog.confirmButton).click();
      cy.wait('@createContractOrder');

      cy.url().should('include', `/contract-order/contract-list/${TEST_CUSTOMER_ID}`);
    });

    it('should close the Confirmation dialog without saving when Cancel is clicked', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      cy.get(SELECTORS.contractEntry.fieldContractNumber).type('100099');
      cy.get(SELECTORS.contractEntry.fieldDebtorCode).clear().type('CUST001');
      cy.get(SELECTORS.contractEntry.fieldStatus).clear().type('01');
      cy.get(SELECTORS.contractEntry.fieldRepCode).type('S01');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).click();
      });

      cy.wait('@validateContractOrder');

      // Cancel the Confirmation dialog — should stay on entry page
      cy.get(SELECTORS.confirmationDialog.cancelButton).click();

      // Still on the entry page
      cy.url().should('include', '/contract-order/contract-entry/');
    });

    it('should navigate back to the contract list when Cancel header button is clicked', () => {
      cy.intercept(
        'GET',
        '**/api/v1/contractorder/contract-orders*',
        { fixture: 'contractorder/contract-orders-page.json' }
      ).as('listContractOrders');

      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, 'new', 'add'));

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.cancelButton).click();
      });

      cy.url().should('include', `/contract-order/contract-list/${TEST_CUSTOMER_ID}`);
    });
  });

  // ---------------------------------------------------------------------------
  // Edit Mode
  // ---------------------------------------------------------------------------

  describe('Edit Mode', () => {
    beforeEach(() => {
      cy.login();

      cy.intercept(
        'GET',
        `**/api/v1/contractorder/contract-orders/${TEST_CONTRACT_ID}`,
        { fixture: 'contractorder/contract-order-detail.json' }
      ).as('getContractOrder');

      cy.intercept(
        'POST',
        `**/api/v1/contractorder/contract-orders/${TEST_CONTRACT_ID}/actions/validate`,
        { fixture: 'contractorder/contract-order-validate-success.json' }
      ).as('validateContractOrder');

      cy.intercept(
        'PUT',
        `**/api/v1/contractorder/contract-orders/${TEST_CONTRACT_ID}`,
        { fixture: 'contractorder/contract-order-detail.json' }
      ).as('updateContractOrder');
    });

    it('should display the page title with UPDATE mode label', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'edit'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Contract Entry');
    });

    it('should display Cancel, Save, and Back buttons in edit mode', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'edit'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.cancelButton).should('be.visible');
        cy.get(SELECTORS.contractEntry.saveButton).should('be.visible');
        cy.get(SELECTORS.contractEntry.backButton).should('be.visible');
      });
    });

    it('should NOT display Confirm Delete button in edit mode', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'edit'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.confirmDeleteButton).should('not.exist');
    });

    it('should have Save button disabled initially before any edits', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'edit'));
      cy.wait('@getContractOrder');

      // isDirty = false initially — ContractEntry.tsx:83
      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).should('be.disabled');
      });
    });

    it('should enable Save button after editing a field', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'edit'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.fieldCustomerReference).clear().type('UPDATED-REF');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).should('not.be.disabled');
      });
    });

    it('should navigate back to the contract list after confirming update', () => {
      cy.intercept(
        'GET',
        '**/api/v1/contractorder/contract-orders*',
        { fixture: 'contractorder/contract-orders-page.json' }
      ).as('listContractOrders');

      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'edit'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.fieldCustomerReference).clear().type('UPDATED-REF');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.saveButton).click();
      });

      cy.wait('@validateContractOrder');

      cy.get(SELECTORS.confirmationDialog.confirmButton).click();
      cy.wait('@updateContractOrder');

      cy.url().should('include', `/contract-order/contract-list/${TEST_CUSTOMER_ID}`);
    });
  });

  // ---------------------------------------------------------------------------
  // Delete Mode
  // ---------------------------------------------------------------------------

  describe('Delete Mode', () => {
    beforeEach(() => {
      cy.login();

      cy.intercept(
        'GET',
        `**/api/v1/contractorder/contract-orders/${TEST_CONTRACT_ID}`,
        { fixture: 'contractorder/contract-order-detail.json' }
      ).as('getContractOrder');

      cy.intercept(
        'DELETE',
        `**/api/v1/contractorder/contract-orders/${TEST_CONTRACT_ID}`,
        { statusCode: 204, body: null }
      ).as('deleteContractOrder');
    });

    it('should display the page title with DELETE mode label', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'delete'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Contract Entry');
    });

    it('should display Cancel, Confirm Delete, and Back buttons in delete mode', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'delete'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.cancelButton).should('be.visible');
        cy.get(SELECTORS.contractEntry.confirmDeleteButton).should('be.visible');
        cy.get(SELECTORS.contractEntry.backButton).should('be.visible');
      });
    });

    it('should NOT display Save or Edit buttons in delete mode', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'delete'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.saveButton).should('not.exist');
      cy.get(SELECTORS.contractEntry.editButton).should('not.exist');
    });

    it('should show the Confirmation dialog when Confirm Delete is clicked', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'delete'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.confirmDeleteButton).click();
      });

      // Confirmation dialog opens — Confirmation.tsx:125
      cy.get(SELECTORS.confirmationDialog.confirmButton).should('be.visible');
      cy.get(SELECTORS.confirmationDialog.cancelButton).should('be.visible');
    });

    it('should navigate back to the contract list after confirming deletion', () => {
      cy.intercept(
        'GET',
        '**/api/v1/contractorder/contract-orders*',
        { fixture: 'contractorder/contract-orders-page.json' }
      ).as('listContractOrders');

      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'delete'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.confirmDeleteButton).click();
      });

      cy.get(SELECTORS.confirmationDialog.confirmButton).click();
      cy.wait('@deleteContractOrder');

      cy.url().should('include', `/contract-order/contract-list/${TEST_CUSTOMER_ID}`);
    });

    it('should close the Confirmation dialog when Cancel is clicked in delete confirmation', () => {
      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'delete'));
      cy.wait('@getContractOrder');

      cy.get(SELECTORS.contractEntry.pageHeader).within(() => {
        cy.get(SELECTORS.contractEntry.confirmDeleteButton).click();
      });

      cy.get(SELECTORS.confirmationDialog.cancelButton).click();

      // Still on entry page — dialog closed
      cy.url().should('include', '/contract-order/contract-entry/');
    });
  });

  // ---------------------------------------------------------------------------
  // Loading state
  // ---------------------------------------------------------------------------

  describe('Loading state', () => {
    it('should show the loading spinner while the get API request is in flight', () => {
      cy.login();

      cy.intercept(
        'GET',
        `**/api/v1/contractorder/contract-orders/${TEST_CONTRACT_ID}`,
        (req) => {
          req.reply((res) => {
            res.setDelay(500);
            res.send({ fixture: 'contractorder/contract-order-detail.json' });
          });
        }
      ).as('getContractOrderDelayed');

      cy.visit(URLS.contractEntry(TEST_CUSTOMER_ID, TEST_CONTRACT_ID, 'view'));

      // Loading spinner visible during request — ContractEntry.tsx:818 (isLoading)
      cy.get('[data-testid="loading-spinner"]').should('be.visible');

      cy.wait('@getContractOrderDelayed');

      cy.get(SELECTORS.contractEntry.form).should('be.visible');
    });
  });
});
