/// <reference types="cypress" />

import { SELECTORS, URLS } from '../../support/customer-constants';

/*
VALIDATION RECORD - REQUIRED FOR ALL TESTS

Routes Validated:
- /customer/customer-list-screen-work-with-customers verified in App.tsx line 54
  (routeConfigs array, id: 'WWCUSTS', component: CustomerListScreenWorkWithCustomersPage)

API Endpoints Validated:
- GET /api/v1/customer/customers verified in customer-api.ts line 72 (listCustomers)

Selectors Validated:
- [data-testid="page-layout"] via PageLayout skeleton (PageLayout.tsx:73)
- [data-testid="page-header"] via PageLayout skeleton (PageLayout.tsx:75)
- [data-testid="page-title"] via PageLayout skeleton (PageLayout.tsx:78)
- [data-testid="page-content"] via PageLayout skeleton (PageLayout.tsx:106) — sibling, NOT nested in page-layout
- [data-testid="action-btn-add"] via GlobalActionsToolbar key 'add' (CustomerListScreenWorkWithCustomers.tsx:254)
- [data-testid="action-btn-back"] via GlobalActionsToolbar key 'back' (CustomerListScreenWorkWithCustomers.tsx:264)
- [data-testid="search-control"] via SearchControl (SearchControl.tsx)
- [data-testid="data-grid-container"] via DataGrid (DataGrid.tsx:103/122)
- [data-testid="data-grid-table"] via DataGrid (DataGrid.tsx:123)
- [data-testid="data-grid-loading"] via DataGrid (DataGrid.tsx:104)
- [data-testid="data-grid-empty"] via DataGrid (DataGrid.tsx:114)
- [data-testid="data-grid-row-{customerCode}"] via DataGrid keyExtractor (CustomerListScreenWorkWithCustomers.tsx:303)
- [data-testid="row-action-edit-{customerCode}"] via DataGrid action key 'edit' (CustomerListScreenWorkWithCustomers.tsx:210)
- [data-testid="row-action-delete-{customerCode}"] via DataGrid action key 'delete' (CustomerListScreenWorkWithCustomers.tsx:218)
- [data-testid="row-action-view-{customerCode}"] via DataGrid action key 'view' (CustomerListScreenWorkWithCustomers.tsx:225)
- [data-testid="pagination-container"] via DataPagination (DataPagination.tsx)
- [data-testid="pagination-info"] via DataPagination (DataPagination.tsx)
- [data-testid="pagination-next"] via DataPagination (DataPagination.tsx)

Validation Date: 2026-10-30
All data verified through static code analysis
*/

describe('Customer List Screen — Work with Customers (WWCUSTS)', () => {
  beforeEach(() => {
    cy.login();

    // Intercept the list API call — GET /api/v1/customer/customers (customer-api.ts:72)
    cy.intercept(
      'GET',
      '**/api/v1/customer/customers*',
      { fixture: 'customer/customers-page.json' }
    ).as('listCustomers');
  });

  // ---------------------------------------------------------------------------
  // Page Layout
  // ---------------------------------------------------------------------------

  describe('Page Layout', () => {
    it('should display the page title "Work with Customers"', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      // page-layout is the header card; page-title is inside it
      cy.get(SELECTORS.customerList.pageLayout).should('be.visible');
      cy.get(SELECTORS.customerList.pageTitle)
        .should('be.visible')
        .and('contain.text', 'Work with Customers');
    });

    it('should display the Add and Back header buttons in the page header', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.pageHeader).within(() => {
        cy.get(SELECTORS.customerList.addButton).should('be.visible');
        cy.get(SELECTORS.customerList.backButton).should('be.visible');
      });
    });

    it('should render page-content as a sibling element (not nested inside page-layout)', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      // page-content is NOT inside page-layout — both are independent cards
      cy.get(SELECTORS.customerList.pageContent).should('be.visible');
      cy.get(SELECTORS.customerList.dataGridContainer).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // Search Control
  // ---------------------------------------------------------------------------

  describe('Search Control', () => {
    it('should display the search control for filtering by customer code', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.searchControl).should('be.visible');
    });

    it('should update the searchFilter URL param when search is submitted', () => {
      cy.intercept('GET', '**/api/v1/customer/customers*', { fixture: 'customer/customers-page.json' }).as('listCustomersFiltered');

      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      // Type into the search input and press Enter to trigger handleSearch
      cy.get(SELECTORS.customerList.searchInput).type('CUST{enter}');

      cy.wait('@listCustomersFiltered');

      cy.url().should('include', 'searchFilter=CUST');
    });

    it('should reset page to 0 when a new search is submitted', () => {
      cy.intercept('GET', '**/api/v1/customer/customers*', { fixture: 'customer/customers-page.json' }).as('listCustomersSearch');

      cy.visit(`${URLS.customerList}?page=1`);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.searchInput).type('A{enter}');
      cy.wait('@listCustomersSearch');

      cy.url().should('include', 'page=0');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — populated list
  // ---------------------------------------------------------------------------

  describe('DataGrid with data', () => {
    it('should display the data grid table with customer rows', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.dataGridTable).should('be.visible');

      // Verify rows for each fixture record — keyed by customerCode
      cy.get(SELECTORS.customerList.dataGridRow('CUST001')).should('be.visible');
      cy.get(SELECTORS.customerList.dataGridRow('CUST002')).should('be.visible');
      cy.get(SELECTORS.customerList.dataGridRow('CUST003')).should('be.visible');
    });

    it('should display customer code and name columns', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.dataGridRow('CUST001'))
        .should('contain.text', 'CUST001')
        .and('contain.text', 'Acme Corporation');

      cy.get(SELECTORS.customerList.dataGridRow('CUST002'))
        .should('contain.text', 'CUST002')
        .and('contain.text', 'Beta Industries');
    });

    it('should display credit limit formatted with two decimal places', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      // Fixture: creditLimit 50000.00 — formatter applies toLocaleString with 2 decimals
      cy.get(SELECTORS.customerList.dataGridRow('CUST001'))
        .should('contain.text', '50,000.00');
    });

    it('should display last sale date formatted as yyyy/MM/dd', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      // Fixture: lastSaleDate "2026-09-15" — formatter converts hyphens to slashes
      cy.get(SELECTORS.customerList.dataGridRow('CUST001'))
        .should('contain.text', '2026/09/15');
    });

    it('should display Edit, Delete, and View action buttons for each row', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.rowEditAction('CUST001')).should('be.visible');
      cy.get(SELECTORS.customerList.rowDeleteAction('CUST001')).should('be.visible');
      cy.get(SELECTORS.customerList.rowViewAction('CUST001')).should('be.visible');
    });

    it('should display CustomerDetail and WorkWithOrders action buttons for each row', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.rowCustomerDetailAction('CUST001')).should('be.visible');
      cy.get(SELECTORS.customerList.rowWorkWithOrdersAction('CUST001')).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // DataGrid — empty state
  // ---------------------------------------------------------------------------

  describe('DataGrid empty state', () => {
    it('should display the empty message when no customers exist', () => {
      cy.intercept(
        'GET',
        '**/api/v1/customer/customers*',
        { fixture: 'customer/customers-empty.json' }
      ).as('listCustomersEmpty');

      cy.visit(URLS.customerList);
      cy.wait('@listCustomersEmpty');

      cy.get(SELECTORS.customerList.dataGridEmpty)
        .should('be.visible')
        .and('contain.text', 'No customers found.');
    });
  });

  // ---------------------------------------------------------------------------
  // Pagination
  // ---------------------------------------------------------------------------

  describe('Pagination', () => {
    it('should display the pagination container when data is loaded', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.paginationContainer).should('be.visible');
      cy.get(SELECTORS.customerList.paginationInfo).should('be.visible');
    });

    it('should update page query param when navigating to next page', () => {
      cy.intercept('GET', '**/api/v1/customer/customers*', {
        body: {
          items: [
            { customerCode: 'CUST001', name: 'Acme Corporation', creditLimit: 50000.00, lastSaleDate: '2026-09-15' },
            { customerCode: 'CUST002', name: 'Beta Industries', creditLimit: 25000.00, lastSaleDate: '2026-08-20' },
          ],
          page: 0,
          totalPages: 2,
          totalElements: 4,
          size: 2,
        },
      }).as('listCustomersMultiPage');

      cy.visit(URLS.customerList);
      cy.wait('@listCustomersMultiPage');

      cy.get(SELECTORS.customerList.paginationNext).should('not.be.disabled').click();

      // URL should now reflect page=2 (1-based URL display per DataPagination)
      cy.url().should('include', 'page=2');
    });
  });

  // ---------------------------------------------------------------------------
  // Navigation — row actions navigate to maintenance screen
  // ---------------------------------------------------------------------------

  describe('Navigation', () => {
    it('should navigate to the maintenance screen in edit mode when Edit action is clicked', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.rowEditAction('CUST001')).click();

      cy.url().should('include', '/customer/customer-maintenance-screen-add-change-delete-display/CUST001/edit');
    });

    it('should navigate to the maintenance screen in view mode when View action is clicked', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.rowViewAction('CUST001')).click();

      cy.url().should('include', '/customer/customer-maintenance-screen-add-change-delete-display/CUST001/view');
    });

    it('should navigate to the maintenance screen in delete mode when Delete action is clicked', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.rowDeleteAction('CUST001')).click();

      cy.url().should('include', '/customer/customer-maintenance-screen-add-change-delete-display/CUST001/delete');
    });

    it('should navigate to the maintenance screen in add mode when Add button is clicked', () => {
      cy.visit(URLS.customerList);
      cy.wait('@listCustomers');

      cy.get(SELECTORS.customerList.pageHeader).within(() => {
        cy.get(SELECTORS.customerList.addButton).click();
      });

      cy.url().should('include', '/customer/customer-maintenance-screen-add-change-delete-display/new/add');
    });
  });

  // ---------------------------------------------------------------------------
  // Loading state
  // ---------------------------------------------------------------------------

  describe('Loading state', () => {
    it('should show the loading spinner while the API request is in flight', () => {
      cy.intercept('GET', '**/api/v1/customer/customers*', (req) => {
        req.reply((res) => {
          res.setDelay(500);
          res.send({ fixture: 'customer/customers-page.json' });
        });
      }).as('listCustomersDelayed');

      cy.visit(URLS.customerList);

      cy.get(SELECTORS.customerList.dataGridLoading).should('be.visible');

      cy.wait('@listCustomersDelayed');

      cy.get(SELECTORS.customerList.dataGridTable).should('be.visible');
    });
  });

  // ---------------------------------------------------------------------------
  // API request parameters
  // ---------------------------------------------------------------------------

  describe('API request parameters', () => {
    it('should call the list API with page=0 on initial load', () => {
      cy.visit(URLS.customerList);

      cy.wait('@listCustomers').then((interception) => {
        const url = interception.request.url;
        expect(url).to.include('page=0');
      });
    });

    it('should pass searchFilter param when URL contains searchFilter', () => {
      cy.visit(`${URLS.customerList}?searchFilter=CUST`);

      cy.wait('@listCustomers').then((interception) => {
        const url = interception.request.url;
        expect(url).to.include('searchFilter=CUST');
      });
    });
  });
});
