/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/salesperson-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /salesperson/salesperson-selection-list verified in App.tsx line 34 (routeConfigs array, id: 'SLMENSEL')

API Endpoints Validated:
- GET /api/v1/salesperson/salespersons verified in salesperson-api.ts line 46 (listSalespersons)
- GET /api/v1/salesperson/salespersons/{personId} verified in salesperson-api.ts line 31 (getSalesperson)

Selectors Validated:
- [data-testid="page-layout"] verified in PageLayout.tsx line 73
- [data-testid="page-header"] verified in PageLayout.tsx line 75
- [data-testid="page-title"] verified in PageLayout.tsx line 78
- [data-testid="page-content"] verified in PageLayout.tsx line 106
- [data-testid="action-btn-cancel"] verified in GlobalActionsToolbar.tsx line 62 (key='cancel', SalespersonSelectionList.tsx line 148)
- [data-testid="action-btn-back"] verified in GlobalActionsToolbar.tsx line 62 (key='back', SalespersonSelectionList.tsx line 155)
- [data-testid="data-grid-container"] verified in DataGrid.tsx line 103/122
- [data-testid="data-grid-table"] verified in DataGrid.tsx line 123
- [data-testid="data-grid-loading"] verified in DataGrid.tsx line 104
- [data-testid="data-grid-empty"] verified in DataGrid.tsx line 114
- [data-testid^="data-grid-row-"] verified in DataGrid.tsx line 141 (keyed by personId)
- [data-testid^="row-action-select-"] verified in DataGrid.tsx line 157 (action key='select', SalespersonSelectionList.tsx line 136)
- [data-testid="pagination-container"] verified in DataPagination.tsx line 94
- [data-testid="pagination-info"] verified in DataPagination.tsx line 95
- [data-testid="pagination-next"] verified in DataPagination.tsx line 150

Validation Date: 2026-10-30
All data verified through static code analysis
*/

describe('Salesperson Selection List (SLMENSEL)', () => {
  beforeEach(() => {
    cy.login();

    // Intercept the list API call with paginated fixture data
    cy.intercept(
      'GET',
      '**/api/v1/salesperson/salespersons*',
      { fixture: 'salesperson/salespersons-page.json' }
    ).as('listSalespersons');
  });

  // ---------------------------------------------------------------------------
  // Page load and layout
  // ---------------------------------------------------------------------------

  describe('Page Layout', () => {
    it('should display the page title "Salesperson Selection List"', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      // page-layout and page-title are in the header card (not nested in page-content)
      cy.get(SELECTORS.salespersonSelectionList.pageLayout).should('be.visible');
      cy.get(SELECTORS.salespersonSelectionList.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Salesperson Selection List');
    });

    it('should display the Cancel and Back header buttons', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      cy.get(SELECTORS.salespersonSelectionList.pageHeader).within(() => {
        cy.get(SELECTORS.salespersonSelectionList.cancelButton).should('be.visible');
        cy.get(SELECTORS.salespersonSelectionList.backButton).should('be.visible');
      });
    });

    it('should render the data grid inside page-content', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      // page-content is a sibling card, NOT nested inside page-layout
      cy.get(SELECTORS.salespersonSelectionList.pageContent).should('be.visible');
      cy.get(SELECTORS.salespersonSelectionList.dataGridContainer).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — populated list
  // ---------------------------------------------------------------------------

  describe('DataGrid with data', () => {
    it('should display the data grid table with salesperson rows', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      cy.get(SELECTORS.salespersonSelectionList.dataGridTable).should('be.visible');

      // Verify rows exist for each fixture record (keyed by personId)
      cy.get(SELECTORS.salespersonSelectionList.dataGridRow('A01')).should('be.visible');
      cy.get(SELECTORS.salespersonSelectionList.dataGridRow('B02')).should('be.visible');
      cy.get(SELECTORS.salespersonSelectionList.dataGridRow('C03')).should('be.visible');
    });

    it('should display salesperson code and full name columns', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      cy.get(SELECTORS.salespersonSelectionList.dataGridRow('A01'))
        .should('contain.text', 'A01')
        .and('contain.text', 'Alice Anderson');

      cy.get(SELECTORS.salespersonSelectionList.dataGridRow('B02'))
        .should('contain.text', 'B02')
        .and('contain.text', 'Bob Baker');
    });

    it('should display a Select action button for each row', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      cy.get(SELECTORS.salespersonSelectionList.rowSelectAction('A01')).should('be.visible');
      cy.get(SELECTORS.salespersonSelectionList.rowSelectAction('B02')).should('be.visible');
      cy.get(SELECTORS.salespersonSelectionList.rowSelectAction('C03')).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — empty state
  // ---------------------------------------------------------------------------

  describe('DataGrid empty state', () => {
    it('should display the empty message when no salespersons exist', () => {
      cy.intercept(
        'GET',
        '**/api/v1/salesperson/salespersons*',
        { fixture: 'salesperson/salespersons-empty.json' }
      ).as('listSalespersonsEmpty');

      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersonsEmpty');

      cy.get(SELECTORS.salespersonSelectionList.dataGridEmpty)
        .should('be.visible')
        .and('contain.text', 'No salespersons found.');
    });
  });

  // ---------------------------------------------------------------------------
  // Pagination
  // ---------------------------------------------------------------------------

  describe('Pagination', () => {
    it('should display the pagination container when data is loaded', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      cy.get(SELECTORS.salespersonSelectionList.paginationContainer).should('be.visible');
      cy.get(SELECTORS.salespersonSelectionList.paginationInfo).should('be.visible');
    });

    it('should update page query param when navigating to next page', () => {
      // Provide a multi-page fixture for this test
      cy.intercept('GET', '**/api/v1/salesperson/salespersons*', {
        body: {
          items: [
            { personId: 'A01', fullName: 'Alice Anderson' },
            { personId: 'B02', fullName: 'Bob Baker' },
          ],
          page: 0,
          totalPages: 2,
          totalElements: 4,
          size: 2,
        },
      }).as('listSalespersonsMultiPage');

      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersonsMultiPage');

      // Next page button should be enabled on a multi-page response
      cy.get(SELECTORS.salespersonSelectionList.paginationNext).should('not.be.disabled').click();

      // URL should now reflect page=2 (1-based in URL)
      cy.url().should('include', 'page=2');
    });
  });

  // ---------------------------------------------------------------------------
  // Navigation — Cancel and Back buttons
  // ---------------------------------------------------------------------------

  describe('Navigation', () => {
    it('should remain on the salesperson selection list route after clicking Cancel', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      cy.get(SELECTORS.salespersonSelectionList.cancelButton).click();

      // navigateWithHistory falls back to the same list route when no onCancel prop
      cy.url().should('include', URLS.salespersonSelectionList);
    });

    it('should remain on the salesperson selection list route after clicking Back', () => {
      cy.visit(URLS.salespersonSelectionList);
      cy.wait('@listSalespersons');

      cy.get(SELECTORS.salespersonSelectionList.backButton).click();

      // navigateWithHistory falls back to the same list route when no onBack prop
      cy.url().should('include', URLS.salespersonSelectionList);
    });
  });

  // ---------------------------------------------------------------------------
  // API interception — request parameters
  // ---------------------------------------------------------------------------

  describe('API request parameters', () => {
    it('should call the list API with sort=personId,asc and page=0 on initial load', () => {
      cy.visit(URLS.salespersonSelectionList);

      cy.wait('@listSalespersons').then((interception) => {
        const url = interception.request.url;
        expect(url).to.include('sort=personId%2Casc');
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
      cy.intercept('GET', '**/api/v1/salesperson/salespersons*', (req) => {
        req.reply((res) => {
          res.setDelay(500);
          res.send({ fixture: 'salesperson/salespersons-page.json' });
        });
      }).as('listSalespersonsDelayed');

      cy.visit(URLS.salespersonSelectionList);

      cy.get(SELECTORS.salespersonSelectionList.dataGridLoading).should('be.visible');

      cy.wait('@listSalespersonsDelayed');

      cy.get(SELECTORS.salespersonSelectionList.dataGridTable).should('be.visible');
    });
  });
});
