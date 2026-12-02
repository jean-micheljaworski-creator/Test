/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/customergroup-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /customer-group/customer-group-selection-list verified in App.tsx line 39 (routeConfigs array, id: 'CUSGRSEL')

API Endpoints Validated:
- GET /api/v1/customergroup/customer-groups verified in customer-group-api.ts line 43 (listCustomerGroups)
- GET /api/v1/customergroup/customer-groups/{customerGroupCode} verified in customer-group-api.ts line 29 (getCustomerGroup)

Selectors Validated:
- [data-testid="page-layout"] — PageLayout header card (same skeleton as salesperson; salesperson-constants.ts:12)
- [data-testid="page-header"] — page header card (salesperson-constants.ts:13)
- [data-testid="page-title"] — page title element (salesperson-constants.ts:14)
- [data-testid="page-content"] — page body card (salesperson-constants.ts:15)
- [data-testid="action-btn-cancel"] — Cancel button (key='cancel', CustomerGroupSelectionList.tsx:149)
- [data-testid="action-btn-back"] — Back button (key='back', CustomerGroupSelectionList.tsx:156)
- [data-testid="data-grid-container"] — DataGrid outer wrapper (salesperson-constants.ts:22)
- [data-testid="data-grid-table"] — DataGrid table (salesperson-constants.ts:23)
- [data-testid="data-grid-loading"] — loading overlay (salesperson-constants.ts:24)
- [data-testid="data-grid-empty"] — empty state (salesperson-constants.ts:25)
- [data-testid^="data-grid-row-"] — keyed by customerGroupCode (CustomerGroupSelectionList.tsx:144)
- [data-testid^="row-action-select-"] — select action per row (actions key='select', CustomerGroupSelectionList.tsx:136)
- [data-testid="pagination-container"] — DataPagination wrapper (salesperson-constants.ts:31)
- [data-testid="pagination-info"] — pagination summary text (salesperson-constants.ts:32)
- [data-testid="pagination-next"] — next page button (salesperson-constants.ts:35)

Validation Date: 2026-10-30
All data verified through static code analysis
*/

describe('Customer Group Selection List (CUSGRSEL)', () => {
  beforeEach(() => {
    cy.login();

    // Intercept the list API call with paginated fixture data
    cy.intercept(
      'GET',
      '**/api/v1/customergroup/customer-groups*',
      { fixture: 'customergroup/customer-groups-page.json' }
    ).as('listCustomerGroups');
  });

  // ---------------------------------------------------------------------------
  // Page load and layout
  // ---------------------------------------------------------------------------

  describe('Page Layout', () => {
    it('should display the page title "Customer Group Selection List"', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      // page-layout and page-title are in the header card (not nested in page-content)
      cy.get(SELECTORS.customerGroupSelectionList.pageLayout).should('be.visible');
      cy.get(SELECTORS.customerGroupSelectionList.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Customer Group Selection List');
    });

    it('should display the Cancel and Back header buttons', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      cy.get(SELECTORS.customerGroupSelectionList.pageHeader).within(() => {
        cy.get(SELECTORS.customerGroupSelectionList.cancelButton).should('be.visible');
        cy.get(SELECTORS.customerGroupSelectionList.backButton).should('be.visible');
      });
    });

    it('should render the data grid inside page-content', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      // page-content is a sibling card, NOT nested inside page-layout
      cy.get(SELECTORS.customerGroupSelectionList.pageContent).should('be.visible');
      cy.get(SELECTORS.customerGroupSelectionList.dataGridContainer).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — populated list
  // ---------------------------------------------------------------------------

  describe('DataGrid with data', () => {
    it('should display the data grid table with customer group rows', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      cy.get(SELECTORS.customerGroupSelectionList.dataGridTable).should('be.visible');

      // Verify rows exist for each fixture record (keyed by customerGroupCode)
      cy.get(SELECTORS.customerGroupSelectionList.dataGridRow('AA')).should('be.visible');
      cy.get(SELECTORS.customerGroupSelectionList.dataGridRow('BB')).should('be.visible');
      cy.get(SELECTORS.customerGroupSelectionList.dataGridRow('CC')).should('be.visible');
    });

    it('should display customer group code and description columns', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      cy.get(SELECTORS.customerGroupSelectionList.dataGridRow('AA'))
        .should('contain.text', 'AA')
        .and('contain.text', 'Alpha Account Group');

      cy.get(SELECTORS.customerGroupSelectionList.dataGridRow('BB'))
        .should('contain.text', 'BB')
        .and('contain.text', 'Beta Business Group');
    });

    it('should display a Select action button for each row', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      cy.get(SELECTORS.customerGroupSelectionList.rowSelectAction('AA')).should('be.visible');
      cy.get(SELECTORS.customerGroupSelectionList.rowSelectAction('BB')).should('be.visible');
      cy.get(SELECTORS.customerGroupSelectionList.rowSelectAction('CC')).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — empty state
  // ---------------------------------------------------------------------------

  describe('DataGrid empty state', () => {
    it('should display the empty message when no customer groups exist', () => {
      cy.intercept(
        'GET',
        '**/api/v1/customergroup/customer-groups*',
        { fixture: 'customergroup/customer-groups-empty.json' }
      ).as('listCustomerGroupsEmpty');

      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroupsEmpty');

      cy.get(SELECTORS.customerGroupSelectionList.dataGridEmpty)
        .should('be.visible')
        .and('contain.text', 'No customer groups found.');
    });
  });

  // ---------------------------------------------------------------------------
  // Pagination
  // ---------------------------------------------------------------------------

  describe('Pagination', () => {
    it('should display the pagination container when data is loaded', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      cy.get(SELECTORS.customerGroupSelectionList.paginationContainer).should('be.visible');
      cy.get(SELECTORS.customerGroupSelectionList.paginationInfo).should('be.visible');
    });

    it('should update page query param when navigating to next page', () => {
      // Provide a multi-page fixture for this test
      cy.intercept('GET', '**/api/v1/customergroup/customer-groups*', {
        body: {
          items: [
            { customerGroupCode: 'AA', description: 'Alpha Account Group' },
            { customerGroupCode: 'BB', description: 'Beta Business Group' },
          ],
          page: 0,
          totalPages: 2,
          totalElements: 4,
          size: 2,
        },
      }).as('listCustomerGroupsMultiPage');

      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroupsMultiPage');

      // Next page button should be enabled on a multi-page response
      cy.get(SELECTORS.customerGroupSelectionList.paginationNext).should('not.be.disabled').click();

      // URL should now reflect page=2 (1-based in URL)
      cy.url().should('include', 'page=2');
    });
  });

  // ---------------------------------------------------------------------------
  // Navigation — Cancel and Back buttons
  // ---------------------------------------------------------------------------

  describe('Navigation', () => {
    it('should remain on the customer group selection list route after clicking Cancel', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      cy.get(SELECTORS.customerGroupSelectionList.cancelButton).click();

      // navigateWithHistory falls back to the same list route when no onCancel prop
      cy.url().should('include', URLS.customerGroupSelectionList);
    });

    it('should remain on the customer group selection list route after clicking Back', () => {
      cy.visit(URLS.customerGroupSelectionList);
      cy.wait('@listCustomerGroups');

      cy.get(SELECTORS.customerGroupSelectionList.backButton).click();

      // navigateWithHistory falls back to the same list route when no onBack prop
      cy.url().should('include', URLS.customerGroupSelectionList);
    });
  });

  // ---------------------------------------------------------------------------
  // API interception — request parameters
  // ---------------------------------------------------------------------------

  describe('API request parameters', () => {
    it('should call the list API with sort=customerGroupCode,asc and page=0 on initial load', () => {
      cy.visit(URLS.customerGroupSelectionList);

      cy.wait('@listCustomerGroups').then((interception) => {
        const url = interception.request.url;
        expect(url).to.include('sort=customerGroupCode%2Casc');
        expect(url).to.include('page=0');
      });
    });
  });

  // ---------------------------------------------------------------------------
  // Loading state
  // ---------------------------------------------------------------------------

  describe('Loading state', () => {
    it('should show the loading spinner while the API request is in flight', () => {
      // Delay the response so the loading state is visible
      cy.intercept('GET', '**/api/v1/customergroup/customer-groups*', (req) => {
        req.reply((res) => {
          res.setDelay(500);
          res.send({ fixture: 'customergroup/customer-groups-page.json' });
        });
      }).as('listCustomerGroupsDelayed');

      cy.visit(URLS.customerGroupSelectionList);

      cy.get(SELECTORS.customerGroupSelectionList.dataGridLoading).should('be.visible');

      cy.wait('@listCustomerGroupsDelayed');

      cy.get(SELECTORS.customerGroupSelectionList.dataGridTable).should('be.visible');
    });
  });
});
