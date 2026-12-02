/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/customerdetail-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /customer-detail/screen-2-balance-sales/:customerCode verified in App.tsx lines 67-71
  (routeConfigs array, id: 'CUSTMNT1_SCREEN2', component: Screen2BalanceSalesPage)

API Endpoints Validated:
- GET  /api/v1/customerdetail/customers/{customerCode}                         verified in customer-detail-api.ts line 30  (getCustomer)
- POST /api/v1/customerdetail/customers/{customerCode}/actions/validate-balance-sales verified in customer-detail-api.ts line 174 (validateCustomerBalanceSales)
- PUT  /api/v1/customerdetail/customers/{customerCode}                         verified in customer-detail-api.ts line 160 (updateCustomer)

Selectors Validated:
- [data-testid="global-actions-toolbar"]         verified in GlobalActionsToolbar.tsx line 48 (Screen2BalanceSales.tsx line 550)
- [data-testid="action-btn-save"]                verified in GlobalActionsToolbar.tsx line 81 (key='save', Screen2BalanceSales.tsx line 504, primaryActions)
- [data-testid="action-btn-cancel"]              verified in GlobalActionsToolbar.tsx line 81 (key='cancel', Screen2BalanceSales.tsx line 514, secondaryActions)
- [data-testid="form"]                           verified in Form.tsx line 95 (Screen2BalanceSales.tsx line 564)
- #termsCode                                     verified via Form field key='termsCode' → fields.tsx:60 (TextInput id=config.key) → Screen2BalanceSales.tsx line 571
- #creditLimit                                   verified via Form field key='creditLimit' → fields.tsx:60 → Screen2BalanceSales.tsx line 574
- #settlementDiscountCode                        verified via Form field key='settlementDiscountCode' → Screen2BalanceSales.tsx line 576
- #interestCode                                  verified via Form field key='interestCode' → Screen2BalanceSales.tsx line 578
- #creditGuaranteeText                           verified via Form field key='creditGuaranteeText' → Screen2BalanceSales.tsx line 580
- #backorderFlag                                 verified via Form field key='backorderFlag' → Screen2BalanceSales.tsx line 582
- #languageCode                                  verified via Form field key='languageCode' → Screen2BalanceSales.tsx line 584
- #balance                                       verified via Form field key='balance' → Screen2BalanceSales.tsx line 656
- #linkedProspectCustomerNumber                  verified via Form field key='linkedProspectCustomerNumber' → Screen2BalanceSales.tsx line 659

Validation Date: 2026-10-30
All data verified through static code analysis
*/

const TEST_CUSTOMER_CODE = 'CUST001';

describe('Screen 2 — Balance / Sales (CUSTMNT1)', () => {
  beforeEach(() => {
    cy.login();

    // Intercept GET customer called on mount (Screen2BalanceSales.tsx:159)
    cy.intercept(
      'GET',
      `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}`,
      { fixture: 'customerdetail/customer-detail.json' }
    ).as('getCustomer');
  });

  // ---------------------------------------------------------------------------
  // Page Layout — Screen 2 uses raw div.page-layout (no PageLayout skeleton)
  // ---------------------------------------------------------------------------

  describe('Page Layout', () => {
    it('should display the Screen 2 heading with customer code', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.contains('Screen 2').should('be.visible');
      cy.contains('Balance').should('be.visible');
      cy.contains(TEST_CUSTOMER_CODE).should('be.visible');
    });

    it('should display the GlobalActionsToolbar with Save and Cancel buttons', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen2.globalActionsToolbar).should('be.visible');
      cy.get(SELECTORS.screen2.saveButton).should('be.visible');
      cy.get(SELECTORS.screen2.cancelButton).should('be.visible');
    });

    it('should render the form with all sections', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen2.form).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // Field Population — loaded data fills the form
  // ---------------------------------------------------------------------------

  describe('Field population from loaded data', () => {
    it('should populate Credit & Terms fields from the API response', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      // All Form fields use TextInput with readOnly=false → wrapper is <div>, inner <input> holds value
      cy.get(SELECTORS.screen2.termsCodeInput).find('input').should('have.value', 'NET30');
      cy.get(SELECTORS.screen2.creditLimitInput).find('input').should('have.value', '50000');
      cy.get(SELECTORS.screen2.settlementDiscountCodeInput).find('input').should('have.value', 'SD01');
      cy.get(SELECTORS.screen2.interestCodeInput).find('input').should('have.value', 'INT1');
      cy.get(SELECTORS.screen2.languageCodeInput).find('input').should('have.value', 'EN');
    });

    it('should populate Balance & Linked Record fields from the API response', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen2.balanceInput).find('input').should('have.value', '12500');
      cy.get(SELECTORS.screen2.linkedProspectCustomerNumberInput)
        .find('input')
        .should('have.value', '100');
    });

    it('should populate date fields with yyyy-MM-dd strings from the API response', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen2.dateLoadedInput).find('input').should('have.value', '2020-01-15');
      cy.get(SELECTORS.screen2.lastSaleDateInput).find('input').should('have.value', '2024-09-30');
      cy.get(SELECTORS.screen2.dateLastPaymentInput).find('input').should('have.value', '2024-10-01');
    });

    it('should populate Sales History section fields', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen2.lastSaleAmountInput).find('input').should('have.value', '3200');
      cy.get(SELECTORS.screen2.lastPaymentAmountInput).find('input').should('have.value', '2000');
      cy.get(SELECTORS.screen2.yearToDateSalesAmountInput).find('input').should('have.value', '42000');
      cy.get(SELECTORS.screen2.priorYearSalesAmountInput).find('input').should('have.value', '38000');
    });

    it('should populate Aging section fields', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen2.aging30DaysAmountInput).find('input').should('have.value', '5000');
      cy.get(SELECTORS.screen2.aging60DaysAmountInput).find('input').should('have.value', '3000');
      cy.get(SELECTORS.screen2.aging90DaysAmountInput).find('input').should('have.value', '2500');
      cy.get(SELECTORS.screen2.aging120DaysAmountInput).find('input').should('have.value', '1500');
    });
  });

  // ---------------------------------------------------------------------------
  // Client-side validation — IN37 pattern (linkedProspectCustomerNumber <= 0)
  // ---------------------------------------------------------------------------

  describe('Client-side validation', () => {
    it('should not call the validate API when linkedProspectCustomerNumber is zero', () => {
      cy.intercept(
        'POST',
        `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}/actions/validate-balance-sales`
      ).as('validateBalanceShouldNotBeCalled');

      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      // Set linkedProspectCustomerNumber to 0 — triggers IN37 client-side guard (Screen2BalanceSales.tsx:244-251)
      cy.get(SELECTORS.screen2.linkedProspectCustomerNumberInput)
        .find('input')
        .clear()
        .type('0');

      cy.get(SELECTORS.screen2.saveButton).click();

      // Validate balance API must NOT have been called
      cy.get('@validateBalanceShouldNotBeCalled.all').should('have.length', 0);
    });
  });

  // ---------------------------------------------------------------------------
  // Server-side validation — validate-balance-sales API
  // ---------------------------------------------------------------------------

  describe('Server-side validation', () => {
    it('should display an error when balance exceeds credit limit (OES0373)', () => {
      cy.intercept(
        'POST',
        `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}/actions/validate-balance-sales`,
        { fixture: 'customerdetail/validate-balance-error-credit.json' }
      ).as('validateBalanceError');

      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen2.saveButton).click();
      cy.wait('@validateBalanceError');

      // OES0373 renders inline error on creditLimit and balance fields (not in validationMessage area)
      // The error message is mapped in formErrors (Screen2BalanceSales.tsx:490-498)
      // The Form component applies error styling to those inputs — verify the error text appears
      cy.contains('Customer balance exceeds credit limit').should('be.visible');
    });

    it('should call updateCustomer after successful balance validation', () => {
      cy.intercept(
        'POST',
        `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}/actions/validate-balance-sales`,
        { fixture: 'customerdetail/validate-balance-success.json' }
      ).as('validateBalanceSuccess');

      cy.intercept(
        'PUT',
        `**/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}`,
        { fixture: 'customerdetail/customer-detail-updated.json' }
      ).as('updateCustomer');

      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));
      cy.wait('@getCustomer');

      cy.get(SELECTORS.screen2.saveButton).click();
      cy.wait('@validateBalanceSuccess');
      cy.wait('@updateCustomer');

      // Verify the PUT request was made
      cy.get('@updateCustomer').then((interception: any) => {
        expect(interception.request.url).to.include(
          `/api/v1/customerdetail/customers/${TEST_CUSTOMER_CODE}`
        );
        expect(interception.request.method).to.equal('PUT');
      });
    });
  });

  // ---------------------------------------------------------------------------
  // API interception — GET customer parameters
  // ---------------------------------------------------------------------------

  describe('API request parameters', () => {
    it('should call the GET customer API with the customerCode from the URL', () => {
      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));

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
    it('should disable the Save button while the customer data is being fetched', () => {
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

      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));

      // Save is disabled while isLoading=true (Screen2BalanceSales.tsx:508)
      cy.get(SELECTORS.screen2.saveButton).should('be.disabled');

      cy.wait('@getCustomerDelayed');

      // After data arrives Save becomes enabled
      cy.get(SELECTORS.screen2.saveButton).should('not.be.disabled');
    });

    it('should show a loading message before the customer data arrives', () => {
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

      cy.visit(URLS.screen2(TEST_CUSTOMER_CODE));

      // Loading text is visible while data is in flight (Screen2BalanceSales.tsx:529)
      cy.contains('Loading...').should('be.visible');

      cy.wait('@getCustomerDelayed');

      // After data arrives the form is rendered
      cy.get(SELECTORS.screen2.form).should('be.visible');
    });
  });
});
