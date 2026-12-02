/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/distributor-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /distributor/zzctl-zzsfl-distributor-selection-subfile-screen verified in App.tsx line 44
  (routeConfigs array, id: 'DISTSSEL', component: ZzctlZzsflDistributorSelectionSubfileScreenPage)

API Endpoints Validated:
- GET /api/v1/distributor/distributors verified in distributor-api.ts line 43 (listDistributors)
- GET /api/v1/distributor/distributors/{distributionCode} verified in distributor-api.ts line 29 (getDistributor)

Selectors Validated:
- [data-testid="page-layout"] — skeleton PageLayout header card
- [data-testid="page-header"] — skeleton PageLayout toolbar area
- [data-testid="page-title"] — skeleton PageLayout title ("Distributor Selection", ZzctlZzsflDistributorSelectionSubfileScreen.tsx line 173)
- [data-testid="page-content"] — skeleton PageLayout body card, sibling of page-layout (NOT nested inside it)
- [data-testid="action-btn-cancel"] — GlobalActionsToolbar, key='cancel' (ZzctlZzsflDistributorSelectionSubfileScreen.tsx line 157)
- [data-testid="action-btn-back"] — GlobalActionsToolbar, key='back' (ZzctlZzsflDistributorSelectionSubfileScreen.tsx line 163)
- [data-testid="data-grid-container"] — skeleton DataGrid outer container
- [data-testid="data-grid-table"] — skeleton DataGrid table element
- [data-testid="data-grid-loading"] — skeleton DataGrid loading state
- [data-testid="data-grid-empty"] — skeleton DataGrid empty state (emptyMessage="No distributors found.", ZzctlZzsflDistributorSelectionSubfileScreen.tsx line 187)
- [data-testid="data-grid-row-{distributionCode}"] — skeleton DataGrid row, keyed by distributionCode (keyExtractor, ZzctlZzsflDistributorSelectionSubfileScreen.tsx line 188)
- [data-testid="row-action-select-{distributionCode}"] — skeleton DataGrid row action, key='select' (ZzctlZzsflDistributorSelectionSubfileScreen.tsx line 141)
- [data-testid="pagination-container"] — skeleton DataPagination outer container
- [data-testid="pagination-info"] — skeleton DataPagination info text
- [data-testid="pagination-next"] — skeleton DataPagination next page button

Validation Date: 2026-10-30
All data verified through static code analysis
*/

describe('Distributor Selection List (DISTSSEL)', () => {
  beforeEach(() => {
    cy.login();

    // Intercept the list API call with paginated fixture data
    cy.intercept(
      'GET',
      '**/api/v1/distributor/distributors*',
      { fixture: 'distributor/distributors-page.json' }
    ).as('listDistributors');
  });

  // ---------------------------------------------------------------------------
  // Page load and layout
  // ---------------------------------------------------------------------------

  describe('Page Layout', () => {
    it('should display the page title "Distributor Selection"', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      // page-layout is the header card — NOT a wrapper for page-content
      cy.get(SELECTORS.distributorSelectionList.pageLayout).should('be.visible');
      cy.get(SELECTORS.distributorSelectionList.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Distributor Selection');
    });

    it('should display the Cancel and Back header buttons scoped within page-header', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      cy.get(SELECTORS.distributorSelectionList.pageHeader).within(() => {
        cy.get(SELECTORS.distributorSelectionList.cancelButton).should('be.visible');
        cy.get(SELECTORS.distributorSelectionList.backButton).should('be.visible');
      });
    });

    it('should render the data grid inside page-content', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      // page-content is a sibling card of page-layout — query independently
      cy.get(SELECTORS.distributorSelectionList.pageContent).should('be.visible');
      cy.get(SELECTORS.distributorSelectionList.dataGridContainer).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — populated list
  // ---------------------------------------------------------------------------

  describe('DataGrid with data', () => {
    it('should display the data grid table with distributor rows', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      cy.get(SELECTORS.distributorSelectionList.dataGridTable).should('be.visible');

      // Verify rows exist for each fixture record (keyed by distributionCode)
      cy.get(SELECTORS.distributorSelectionList.dataGridRow('A1')).should('be.visible');
      cy.get(SELECTORS.distributorSelectionList.dataGridRow('B2')).should('be.visible');
      cy.get(SELECTORS.distributorSelectionList.dataGridRow('C3')).should('be.visible');
    });

    it('should display distributor code and description columns', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      cy.get(SELECTORS.distributorSelectionList.dataGridRow('A1'))
        .should('contain.text', 'A1')
        .and('contain.text', 'Alpha Distribution Company');

      cy.get(SELECTORS.distributorSelectionList.dataGridRow('B2'))
        .should('contain.text', 'B2')
        .and('contain.text', 'Beta Wholesale Distributors');
    });

    it('should display a Select action button for each row', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      cy.get(SELECTORS.distributorSelectionList.rowSelectAction('A1')).should('be.visible');
      cy.get(SELECTORS.distributorSelectionList.rowSelectAction('B2')).should('be.visible');
      cy.get(SELECTORS.distributorSelectionList.rowSelectAction('C3')).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — empty state
  // ---------------------------------------------------------------------------

  describe('DataGrid empty state', () => {
    it('should display the empty message when no distributors exist', () => {
      cy.intercept(
        'GET',
        '**/api/v1/distributor/distributors*',
        { fixture: 'distributor/distributors-empty.json' }
      ).as('listDistributorsEmpty');

      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributorsEmpty');

      cy.get(SELECTORS.distributorSelectionList.dataGridEmpty)
        .should('be.visible')
        .and('contain.text', 'No distributors found.');
    });
  });

  // ---------------------------------------------------------------------------
  // Pagination
  // ---------------------------------------------------------------------------

  describe('Pagination', () => {
    it('should display the pagination container when data is loaded', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      cy.get(SELECTORS.distributorSelectionList.paginationContainer).should('be.visible');
      cy.get(SELECTORS.distributorSelectionList.paginationInfo).should('be.visible');
    });

    it('should update page query param when navigating to next page', () => {
      // Provide a multi-page fixture for this test
      cy.intercept('GET', '**/api/v1/distributor/distributors*', {
        body: {
          items: [
            { distributionCode: 'A1', description: 'Alpha Distribution Company' },
            { distributionCode: 'B2', description: 'Beta Wholesale Distributors' },
          ],
          page: 0,
          totalPages: 2,
          totalElements: 4,
          size: 2,
        },
      }).as('listDistributorsMultiPage');

      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributorsMultiPage');

      // Next page button should be enabled on a multi-page response
      cy.get(SELECTORS.distributorSelectionList.paginationNext).should('not.be.disabled').click();

      // URL should now reflect page=2 (1-based in URL)
      cy.url().should('include', 'page=2');
    });
  });

  // ---------------------------------------------------------------------------
  // API interception — request parameters
  // ---------------------------------------------------------------------------

  describe('API request parameters', () => {
    it('should call the list API with sort=distributionCode,asc and page=0 on initial load', () => {
      cy.visit(URLS.distributorSelectionList);

      cy.wait('@listDistributors').then((interception) => {
        const url = interception.request.url;
        expect(url).to.include('sort=distributionCode%2Casc');
        expect(url).to.include('page=0');
      });
    });
  });

  // ---------------------------------------------------------------------------
  // Loading state
  // ---------------------------------------------------------------------------

  describe('Loading state', () => {
    it('should show the loading state in the grid while the API request is in flight', () => {
      // Delay the response so the loading state is visible
      cy.intercept('GET', '**/api/v1/distributor/distributors*', (req) => {
        req.reply((res) => {
          res.setDelay(500);
          res.send({ fixture: 'distributor/distributors-page.json' });
        });
      }).as('listDistributorsDelayed');

      cy.visit(URLS.distributorSelectionList);

      cy.get(SELECTORS.distributorSelectionList.dataGridLoading).should('be.visible');

      cy.wait('@listDistributorsDelayed');

      cy.get(SELECTORS.distributorSelectionList.dataGridTable).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // Navigation — Cancel and Back buttons (page mode — no onCancel prop)
  // ---------------------------------------------------------------------------

  describe('Navigation', () => {
    it('should remain on the distributor selection list route after clicking Cancel', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      cy.get(SELECTORS.distributorSelectionList.pageHeader).within(() => {
        cy.get(SELECTORS.distributorSelectionList.cancelButton).click();
      });

      // In page mode (no onCancel prop) the handler is a multi_program_placeholder — no navigation occurs
      cy.url().should('include', URLS.distributorSelectionList);
    });

    it('should remain on the distributor selection list route after clicking Back', () => {
      cy.visit(URLS.distributorSelectionList);
      cy.wait('@listDistributors');

      cy.get(SELECTORS.distributorSelectionList.pageHeader).within(() => {
        cy.get(SELECTORS.distributorSelectionList.backButton).click();
      });

      // In page mode (no onCancel prop) the handler is a multi_program_placeholder — no navigation occurs
      cy.url().should('include', URLS.distributorSelectionList);
    });
  });
});
