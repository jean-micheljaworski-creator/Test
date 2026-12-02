/**
 * Centralized configuration for Salesperson (SLMENSEL) Cypress E2E tests
 * This file contains all selectors and URLs for the salesperson selection list page.
 *
 * DO NOT add new selectors to cypress/support/constants.ts — use this file for salesperson tests.
 */

// Selectors organized by page/component
export const SELECTORS = {
  salespersonSelectionList: {
    // PageLayout skeleton selectors (PageLayout.tsx:73,75,78,106)
    pageLayout: '[data-testid="page-layout"]',
    pageHeader: '[data-testid="page-header"]',
    pageTitle: '[data-testid="page-title"]',
    pageContent: '[data-testid="page-content"]',

    // Header action buttons (GlobalActionsToolbar.tsx:62) — keys from SalespersonSelectionList.tsx:148,155
    cancelButton: '[data-testid="action-btn-cancel"]',
    backButton: '[data-testid="action-btn-back"]',

    // DataGrid selectors (DataGrid.tsx:103,104,114,122,123,141,157)
    dataGridContainer: '[data-testid="data-grid-container"]',
    dataGridTable: '[data-testid="data-grid-table"]',
    dataGridLoading: '[data-testid="data-grid-loading"]',
    dataGridEmpty: '[data-testid="data-grid-empty"]',
    // Dynamic row selectors — use with string concatenation: e.g. SELECTORS.salespersonSelectionList.dataGridRow('A01')
    dataGridRow: (personId: string) => `[data-testid="data-grid-row-${personId}"]`,
    rowSelectAction: (personId: string) => `[data-testid="row-action-select-${personId}"]`,

    // DataPagination selectors (DataPagination.tsx:85,95,104,111,122,137,150,161,167)
    paginationContainer: '[data-testid="pagination-container"]',
    paginationInfo: '[data-testid="pagination-info"]',
    paginationFirst: '[data-testid="pagination-first"]',
    paginationPrev: '[data-testid="pagination-prev"]',
    paginationNext: '[data-testid="pagination-next"]',
    paginationLast: '[data-testid="pagination-last"]',
    paginationPageSize: '[data-testid="pagination-page-size"]',
    paginationPage: (pageNum: number) => `[data-testid="pagination-page-${pageNum}"]`,
  },
} as const;

// URL paths (relative to baseUrl configured in cypress.config.ts)
export const URLS = {
  salespersonSelectionList: '/salesperson/salesperson-selection-list',
} as const;
