/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/customerdetail-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /customer-detail/screen-1-customer-identification/:customerCode verified in App.tsx lines 63-66
  (routeConfigs array, id: 'CUSTMNT1', component: Screen1CustomerIdentificationPage)

API Endpoints Validated:
- GET /api/v1/customerdetail/customers/{customerCode} verified in customer-detail-api.ts line 30 (getCustomer)
- POST /api/v1/customerdetail/customers/{customerCode}/actions/validate-identification verified in customer-detail-api.ts line 188 (validateCustomerIdentification)

Selectors Validated:
- [data-testid="page-layout"]         verified in PageLayout.tsx line 73   — header card (NOT content wrapper)
- [data-testid="page-header"]         verified in PageLayout.tsx line 75   — within header card
- [data-testid="page-title"]          verified in PageLayout.tsx line 78   — h1 title element
- [data-testid="page-content"]        verified in PageLayout.tsx line 106  — sibling body card content
- [data-testid="page-message-error"]  verified in PageLayout.tsx line 95   — message.type='error' renders data-testid="page-message-error"
- [data-testid="action-btn-cancel"]   verified in GlobalActionsToolbar.tsx line 62 (key='cancel', Screen1CustomerIdentification.tsx line 317)
- [data-testid="action-btn-next"]     verified in GlobalActionsToolbar.tsx line 62 (key='next', Screen1CustomerIdentification.tsx line 324)
- [data-testid="action-btn-back"]     verified in GlobalActionsToolbar.tsx line 62 (key='back', Screen1CustomerIdentification.tsx line 333)
- #customerCode                       verified in Screen1CustomerIdentification.tsx line 364 (TextInput id="customerCode")
- #name                               verified in Screen1CustomerIdentification.tsx line 376 (TextInput id="name")
- #statementAccountCode               verified in Screen1CustomerIdentification.tsx line 390 (TextInput id="statementAccountCode")
- #relatedAccountCode                 verified in Screen1CustomerIdentification.tsx line 397 (TextInput id="relatedAccountCode")
- #taxRegistration                    verified in Screen1CustomerIdentification.tsx line 404 (TextInput id="taxRegistration")
- #bankNumber                         verified in Screen1CustomerIdentification.tsx line 411 (TextInput id="bankNumber")
- #bankAccountNumber                  verified in Screen1CustomerIdentification.tsx line 418 (TextInput id="bankAccountNumber")
- #forexCode                          verified in Screen1CustomerIdentification.tsx line 425 (TextInput id="forexCode")
- #customerGroupCode                  verified in Screen1CustomerIdentification.tsx line 449 (TextInput id="customerGroupCode")
- #customerGroupDescription           verified in Screen1CustomerIdentification.tsx line 471 (TextInput id="customerGroupDescription", disabled=true)
- #repCode                            verified in Screen1CustomerIdentification.tsx line 487 (TextInput id="repCode")
- #salespersonName                    verified in Screen1CustomerIdentification.tsx line 509 (TextInput id="salespersonName", disabled=true)
- #distributorCode                    verified in Screen1CustomerIdentification.tsx line 520 (TextInput id="distributorCode")
- #distributorName                    verified in Screen1CustomerIdentification.tsx line 541 (TextInput id="distributorName", disabled=true)

Validation Date: 2026-10-30
All data verified through static code analysis
*/

const TEST_CUSTOMER_CODE = 'CUST001';

describe('Screen 1 — Customer Identification (CUSTMNT1)', () => {
  beforeEach(() => {
    cy.login();

    // Intercept GET customer on page load (Screen1CustomerIdentification.tsx:130)
    cy.intercept(
      'GET',
      `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}`,
      { fixture: 'customerdetail/customer-detail.json' }
    ).as('getCustomer');
  });

  // ---------------------------------------------------------------------------
  // Page Layout
  // ---------------------------------------------------------------------------

  describe('Page Layout', () => {
    it('should display the page title "Customer Identification"', () => {
      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      // page-layout is the header card (not the content wrapper)
      cy.get(SELECTORS.screen1.pageLayout).should('be.visible');
      cy.get(SELECTORS.screen1.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Customer Identification');
    });

    it('should display Cancel, Next and Back action buttons in the page header', () => {
      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen1.pageHeader).within(() => {
        cy.get(SELECTORS.screen1.cancelButton).should('be.visible');
        cy.get(SELECTORS.screen1.nextButton).should('be.visible');
        cy.get(SELECTORS.screen1.backButton).should('be.visible');
      });
    });

    it('should render the form fields inside the page-content area', () => {
      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      // page-content is a sibling card, NOT nested inside page-layout (PageLayout.tsx:106)
      cy.get(SELECTORS.screen1.pageContent).should('be.visible');
      cy.get(SELECTORS.screen1.customerCodeInput).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // Field Population — loaded data fills the form
  // ---------------------------------------------------------------------------

  describe('Field population from loaded data', () => {
    it('should populate customer code and name fields from the API response', () => {
      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      // TextInput with readOnly=false → wrapper is <div>, inner <input> holds value
      cy.get(SELECTORS.screen1.customerCodeInput).find('input').should('have.value', 'CUST001');
      cy.get(SELECTORS.screen1.nameInput).find('input').should('have.value', 'Test Customer Ltd');
    });

    it('should populate secondary identification fields', () => {
      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen1.statementAccountCodeInput).find('input').should('have.value', 'SA001');
      cy.get(SELECTORS.screen1.relatedAccountCodeInput).find('input').should('have.value', 'RA001');
      cy.get(SELECTORS.screen1.taxRegistrationInput).find('input').should('have.value', 'TAX123456');
      cy.get(SELECTORS.screen1.forexCodeInput).find('input').should('have.value', 'USD');
    });

    it('should populate assignment fields including resolved descriptions', () => {
      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen1.customerGroupCodeInput).find('input').should('have.value', 'RT');
      // customerGroupDescription is disabled=true (not readOnly) — wrapper is <div>, inner input has value
      cy.get(SELECTORS.screen1.customerGroupDescriptionInput)
        .find('input')
        .should('have.value', 'Retail Customers')
        .and('be.disabled');

      cy.get(SELECTORS.screen1.repCodeInput).find('input').should('have.value', 'A01');
      cy.get(SELECTORS.screen1.salespersonNameInput)
        .find('input')
        .should('have.value', 'Alice Anderson')
        .and('be.disabled');

      cy.get(SELECTORS.screen1.distributorCodeInput).find('input').should('have.value', 'D1');
      cy.get(SELECTORS.screen1.distributorNameInput)
        .find('input')
        .should('have.value', 'Main Distributor')
        .and('be.disabled');
    });
  });

  // ---------------------------------------------------------------------------
  // Client-side validation — empty required fields
  // ---------------------------------------------------------------------------

  describe('Client-side validation', () => {
    it('should show a validation error and not call the validate API when customer name is cleared', () => {
      cy.intercept(
        'POST',
        `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}/actions/validate-identification`,
      ).as('validateIdShouldNotBeCalled');

      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      // Clear the name field (IN32 pattern — client-side guard)
      cy.get(SELECTORS.screen1.nameInput).find('input').clear();

      cy.get(SELECTORS.screen1.pageHeader).within(() => {
        cy.get(SELECTORS.screen1.nextButton).click();
      });

      // page-message-error should appear (PageLayout message prop, type='error')
      cy.get(SELECTORS.screen1.pageMessageError).should('be.visible');

      // Validate API must NOT have been called
      cy.get('@validateIdShouldNotBeCalled.all').should('have.length', 0);
    });
  });

  // ---------------------------------------------------------------------------
  // Server-side validation — API returns validation failure
  // ---------------------------------------------------------------------------

  describe('Server-side validation', () => {
    it('should display the error message when the API returns a salesperson not found error', () => {
      cy.intercept(
        'POST',
        `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}/actions/validate-identification`,
        { fixture: 'customerdetail/validate-identification-error-repcode.json' }
      ).as('validateIdError');

      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen1.pageHeader).within(() => {
        cy.get(SELECTORS.screen1.nextButton).click();
      });

      cy.wait('@validateIdError');

      // Validation message from API appears in the page-message-error area (PageLayout.tsx:95)
      cy.get(SELECTORS.screen1.pageMessageError)
        .should('be.visible')
        .and('contain.text', 'Salesperson code does not exist');
    });

    it('should navigate to Screen 2 when validation passes', () => {
      cy.intercept(
        'POST',
        `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}/actions/validate-identification`,
        { fixture: 'customerdetail/validate-identification-success.json' }
      ).as('validateIdSuccess');

      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen1.pageHeader).within(() => {
        cy.get(SELECTORS.screen1.nextButton).click();
      });

      cy.wait('@validateIdSuccess');

      // After successful validation, route changes to Screen 2
      cy.url().should('include', '/customer-detail/screen-2-balance-sales/');
    });
  });

  // ---------------------------------------------------------------------------
  // API interception — GET customer parameters
  // ---------------------------------------------------------------------------

  describe('API request parameters', () => {
    it('should call the GET customer API with the customerCode from the URL', () => {
      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));

      cy.wait('@getCustomer').then((interception) => {
        expect(interception.request.url).to.include(
          `/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}`
        );
      });
    });
  });

  // ---------------------------------------------------------------------------
  // Loading state
  // ---------------------------------------------------------------------------

  describe('Loading state', () => {
    it('should show a loading indicator while the customer data is being fetched', () => {
      cy.intercept(
        'GET',
        `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}`,
        (req) => {
          req.reply((res) => {
            res.setDelay(500);
            res.send({ fixture: 'customerdetail/customer-detail.json' });
          });
        }
      ).as('getCustomerDelayed');

      cy.visit(URLS.screen1(TEST_CUSTOMER_CODE));

      // Before data arrives the loading text is visible (Screen1CustomerIdentification.tsx:351)
      cy.contains('Loading...').should('be.visible');

      cy.wait('@getCustomerDelayed');

      // After data arrives the form fields appear
      cy.get(SELECTORS.screen1.customerCodeInput).should('be.visible');
    });
  });
});
