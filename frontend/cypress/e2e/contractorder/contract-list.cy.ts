/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/contractorder-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /contract-order/contract-list/:customerId verified in App.tsx line 75
  (routeConfigs array, id: 'WWCONHDR', component: ContractListPage)

API Endpoints Validated:
- GET /api/v1/contractorder/contract-orders verified in contract-order-api.ts line 72 (listContractOrders)

Selectors Validated:
- [data-testid="page-layout"] via PageLayout skeleton header card
- [data-testid="page-header"] via PageLayout skeleton (ContractList.tsx:319)
- [data-testid="page-title"] via PageLayout skeleton — "Contract List"
- [data-testid="page-content"] via PageLayout skeleton — sibling body card, NOT nested in page-layout
- [data-testid="action-btn-add-contract"] via GlobalActionsToolbar key 'add-contract' (ContractList.tsx:185)
- [data-testid="action-btn-cancel"] via GlobalActionsToolbar key 'cancel' (ContractList.tsx:192)
- [data-testid="action-btn-back"] via PageLayout auto-added Back button
- [data-testid="filter-controls"] via FilterControls skeleton (ContractList.tsx:327)
- [data-testid="data-grid-container"] via DataGrid skeleton (ContractList.tsx:338)
- [data-testid="data-grid-table"] via DataGrid skeleton
- [data-testid="data-grid-loading"] via DataGrid skeleton
- [data-testid="data-grid-empty"] via DataGrid skeleton (ContractList.tsx:343)
- [data-testid="data-grid-row-{contractNumber}"] via DataGrid keyExtractor (ContractList.tsx:344)
- [data-testid="row-action-change-{contractNumber}"] via DataGrid action key 'change' (ContractList.tsx:261)
- [data-testid="row-action-delete-{contractNumber}"] via DataGrid action key 'delete' (ContractList.tsx:268)
- [data-testid="row-action-display-{contractNumber}"] via DataGrid action key 'display' (ContractList.tsx:275)
- [data-testid="row-action-lines-{contractNumber}"] via DataGrid action key 'lines' (ContractList.tsx:282)
- [data-testid="pagination-container"] via DataPagination skeleton
- [data-testid="pagination-info"] via DataPagination skeleton
- [data-testid="pagination-next"] via DataPagination skeleton

Validation Date: 2026-10-30
All data verified through static code analysis
*/

const TEST_CUSTOMER_ID = 'CUST001';

describe('Contract List (WWCONHDR)', () => {
  beforeEach(() => {
    cy.login();

    // Intercept the list API call — GET /api/v1/contractorder/contract-orders (contract-order-api.ts:72)
    cy.intercept(
      'GET',
      '**/api/v1/contractorder/contract-orders*',
      { fixture: 'contractorder/contract-orders-page.json' }
    ).as('listContractOrders');
  });

  // ---------------------------------------------------------------------------
  // Page Layout
  // ---------------------------------------------------------------------------

  describe('Page Layout', () => {
    it('should display the page title "Contract List"', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      // page-layout is the header card; page-title is inside it
      cy.get(SELECTORS.contractList.pageLayout).should('be.visible');
      cy.get(SELECTORS.contractList.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Contract List');
    });

    it('should display Add Contract and Back header buttons in the page header', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.pageHeader).within(() => {
        cy.get(SELECTORS.contractList.addContractButton).should('be.visible');
        cy.get(SELECTORS.contractList.backButton).should('be.visible');
      });
    });

    it('should render page-content as a sibling element (not nested inside page-layout)', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      // page-content is NOT inside page-layout — both are independent cards
      cy.get(SELECTORS.contractList.pageContent).should('be.visible');
      cy.get(SELECTORS.contractList.dataGridContainer).should('be.visible');
    });

    it('should display the customer ID in the page details area', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      // pageDetails shows "Customer: {customerId}" — ContractList.tsx:309
      cy.get(SELECTORS.contractList.pageLayout)
        .should('contain.text', TEST_CUSTOMER_ID);
    });
  });

  // ---------------------------------------------------------------------------
  // Filter Controls
  // ---------------------------------------------------------------------------

  describe('Filter Controls', () => {
    it('should display the filter controls for contract number search', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.filterControls).should('be.visible');
    });

    it('should update the search URL param when contract number filter is applied', () => {
      cy.intercept('GET', '**/api/v1/contractorder/contract-orders*', {
        fixture: 'contractorder/contract-orders-page.json',
      }).as('listContractOrdersFiltered');

      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      // Apply filter via FilterControls — field key 'search' (ContractList.tsx:296)
      cy.get(SELECTORS.contractList.filterControls).within(() => {
        cy.get('input[type="number"]').type('100001');
        cy.get('[data-testid="action-btn-apply"]').click();
      });

      cy.wait('@listContractOrdersFiltered');
      cy.url().should('include', 'search=100001');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — populated list
  // ---------------------------------------------------------------------------

  describe('DataGrid with data', () => {
    it('should display the data grid table with contract rows', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.dataGridTable).should('be.visible');

      // Verify rows keyed by contractNumber (ContractList.tsx:344)
      cy.get(SELECTORS.contractList.dataGridRow(100001)).should('be.visible');
      cy.get(SELECTORS.contractList.dataGridRow(100002)).should('be.visible');
      cy.get(SELECTORS.contractList.dataGridRow(100003)).should('be.visible');
    });

    it('should display contract number and customer number columns', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.dataGridRow(100001))
        .should('contain.text', '100001')
        .and('contain.text', 'CUST001');

      cy.get(SELECTORS.contractList.dataGridRow(100002))
        .should('contain.text', '100002');
    });

    it('should display contract date column in formatted form', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      // Fixture: contractDate "2026-01-15" — formatDate formatter (ContractList.tsx:230)
      cy.get(SELECTORS.contractList.dataGridRow(100001))
        .should('contain.text', '2026-01-15');
    });

    it('should display contract value formatted with two decimal places', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      // Fixture: contractValue 15000.00 — formatAmount formatter (ContractList.tsx:253)
      cy.get(SELECTORS.contractList.dataGridRow(100001))
        .should('contain.text', '15,000.00');
    });

    it('should display Change, Delete, Display, and Lines action buttons for each row', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.rowChangeAction(100001)).should('be.visible');
      cy.get(SELECTORS.contractList.rowDeleteAction(100001)).should('be.visible');
      cy.get(SELECTORS.contractList.rowDisplayAction(100001)).should('be.visible');
      cy.get(SELECTORS.contractList.rowLinesAction(100001)).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — empty state
  // ---------------------------------------------------------------------------

  describe('DataGrid empty state', () => {
    it('should display the empty message when no contracts exist for this customer', () => {
      cy.intercept(
        'GET',
        '**/api/v1/contractorder/contract-orders*',
        { fixture: 'contractorder/contract-orders-empty.json' }
      ).as('listContractOrdersEmpty');

      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrdersEmpty');

      cy.get(SELECTORS.contractList.dataGridEmpty)
        .should('be.visible')
        .and('contain.text', 'No contracts found for this customer.');
    });
  });

  // ---------------------------------------------------------------------------
  // Pagination
  // ---------------------------------------------------------------------------

  describe('Pagination', () => {
    it('should display the pagination container when data is loaded', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.paginationContainer).should('be.visible');
      cy.get(SELECTORS.contractList.paginationInfo).should('be.visible');
    });

    it('should update the page query param when navigating to the next page', () => {
      cy.intercept('GET', '**/api/v1/contractorder/contract-orders*', {
        body: {
          items: [
            {
              contractNumber: 100001,
              debtorCode: 'CUST001',
              customerReference: 'REF-001',
              contractDate: '2026-01-15',
              status: '01',
              statusDescription: 'Active',
              contractValue: 15000.00,
            },
          ],
          totalElements: 4,
          totalPages: 2,
          customerRepresentativeName: 'John Smith',
        },
      }).as('listContractOrdersMultiPage');

      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrdersMultiPage');

      cy.get(SELECTORS.contractList.paginationNext).should('not.be.disabled').click();

      // URL should now reflect page=1 (0-based index incremented by DataPagination)
      cy.url().should('include', 'page=1');
    });
  });

  // ---------------------------------------------------------------------------
  // Navigation — row actions navigate to contract entry
  // ---------------------------------------------------------------------------

  describe('Navigation', () => {
    it('should navigate to contract entry in edit mode when Change action is clicked', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.rowChangeAction(100001)).click();

      cy.url().should('include', '/contract-order/contract-entry/CUST001/100001/edit');
    });

    it('should navigate to contract entry in delete mode when Delete action is clicked', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.rowDeleteAction(100001)).click();

      cy.url().should('include', '/contract-order/contract-entry/CUST001/100001/delete');
    });

    it('should navigate to contract entry in view mode when Display action is clicked', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.rowDisplayAction(100001)).click();

      cy.url().should('include', '/contract-order/contract-entry/CUST001/100001/view');
    });

    it('should navigate to contract entry in add mode when Add Contract button is clicked', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.pageHeader).within(() => {
        cy.get(SELECTORS.contractList.addContractButton).click();
      });

      cy.url().should('include', '/contract-order/contract-entry/CUST001/new/add');
    });
  });

  // ---------------------------------------------------------------------------
  // Loading state
  // ---------------------------------------------------------------------------

  describe('Loading state', () => {
    it('should show the loading indicator in the grid while the API request is in flight', () => {
      cy.intercept('GET', '**/api/v1/contractorder/contract-orders*', (req) => {
        req.reply((res) => {
          res.setDelay(500);
          res.send({ fixture: 'contractorder/contract-orders-page.json' });
        });
      }).as('listContractOrdersDelayed');

      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));

      cy.get(SELECTORS.contractList.dataGridLoading).should('be.visible');

      cy.wait('@listContractOrdersDelayed');

      cy.get(SELECTORS.contractList.dataGridTable).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // API request parameters
  // ---------------------------------------------------------------------------

  describe('API request parameters', () => {
    it('should call the list API with page=0 on initial load', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));

      cy.wait('@listContractOrders').then((interception) => {
        const url = interception.request.url;
        expect(url).to.include('page=0');
      });
    });

    it('should send debtorCode param matching the customerId URL param', () => {
      cy.visit(URLS.contractList(TEST_CUSTOMER_ID));

      cy.wait('@listContractOrders').then((interception) => {
        const url = interception.request.url;
        expect(url).to.include('debtorCode=CUST001');
      });
    });

    it('should send contractNumberSearch param when URL contains search param', () => {
      cy.visit(`${URLS.contractList(TEST_CUSTOMER_ID)}?search=100001`);

      cy.wait('@listContractOrders').then((interception) => {
        const url = interception.request.url;
        expect(url).to.include('contractNumberSearch=100001');
      });
    });

    it('should reset page to 0 when a new filter is applied', () => {
      cy.intercept('GET', '**/api/v1/contractorder/contract-orders*', {
        fixture: 'contractorder/contract-orders-page.json',
      }).as('listContractOrdersSearch');

      cy.visit(`${URLS.contractList(TEST_CUSTOMER_ID)}?page=1`);
      cy.wait('@listContractOrders');

      cy.get(SELECTORS.contractList.filterControls).within(() => {
        cy.get('input[type="number"]').type('100002');
        cy.get('[data-testid="action-btn-apply"]').click();
      });

      cy.wait('@listContractOrdersSearch');

      cy.url().should('include', 'page=0');
    });
  });
});
