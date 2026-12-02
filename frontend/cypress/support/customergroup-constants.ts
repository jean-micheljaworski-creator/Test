/**
 * Centralized configuration for Customer Group (CUSGRSEL) Cypress E2E tests
 * This file contains all selectors and URLs for the customer group selection list page.
 *
 * DO NOT add new selectors to cypress/support/constants.ts — use this file for customergroup tests.
 */

// Selectors organized by page/component
export const SELECTORS = {
  customerGroupSelectionList: {
    // PageLayout skeleton selectors (PageLayout.tsx:73,75,78,106)
    pageLayout: '[data-testid="page-layout"]',
    pageHeader: '[data-testid="page-header"]',
    pageTitle: '[data-testid="page-title"]',
    pageContent: '[data-testid="page-content"]',

    // Header action buttons (GlobalActionsToolbar.tsx:62) — keys from CustomerGroupSelectionList.tsx:149,156
    cancelButton: '[data-testid="action-btn-cancel"]',
    backButton: '[data-testid="action-btn-back"]',

    // DataGrid selectors (DataGrid.tsx:103,104,114,122,123,141,157)
    dataGridContainer: '[data-testid="data-grid-container"]',
    dataGridTable: '[data-testid="data-grid-table"]',
    dataGridLoading: '[data-testid="data-grid-loading"]',
    dataGridEmpty: '[data-testid="data-grid-empty"]',
    // Dynamic row selectors — use with string concatenation: e.g. SELECTORS.customerGroupSelectionList.dataGridRow('AA')
    dataGridRow: (customerGroupCode: string) => `[data-testid="data-grid-row-${customerGroupCode}"]`,
    rowSelectAction: (customerGroupCode: string) => `[data-testid="row-action-select-${customerGroupCode}"]`,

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
  customerGroupSelectionList: '/customer-group/customer-group-selection-list',
} as const;
