/**
 * Centralized configuration for Distributor (DISTSSEL) Cypress E2E tests
 * This file contains all selectors and URLs for the distributor selection list page.
 *
 * DO NOT add new selectors to cypress/support/constants.ts — use this file for distributor tests.
 */

// Selectors organized by page/component
export const SELECTORS = {
  distributorSelectionList: {
    // PageLayout skeleton selectors — header card (PageLayout.tsx)
    pageLayout: '[data-testid="page-layout"]',
    pageHeader: '[data-testid="page-header"]',
    pageTitle: '[data-testid="page-title"]',
    // page-content is a sibling card to page-layout (NOT nested inside page-layout)
    pageContent: '[data-testid="page-content"]',

    // Header action buttons (GlobalActionsToolbar) — keys from ZzctlZzsflDistributorSelectionSubfileScreen.tsx:157,163
    cancelButton: '[data-testid="action-btn-cancel"]',
    backButton: '[data-testid="action-btn-back"]',

    // DataGrid skeleton selectors (DataGrid.tsx)
    dataGridContainer: '[data-testid="data-grid-container"]',
    dataGridTable: '[data-testid="data-grid-table"]',
    dataGridLoading: '[data-testid="data-grid-loading"]',
    dataGridEmpty: '[data-testid="data-grid-empty"]',
    // Dynamic row selectors — keyed by distributionCode (keyExtractor: ZzctlZzsflDistributorSelectionSubfileScreen.tsx:188)
    dataGridRow: (distributionCode: string) => `[data-testid="data-grid-row-${distributionCode}"]`,
    rowSelectAction: (distributionCode: string) => `[data-testid="row-action-select-${distributionCode}"]`,

    // DataPagination skeleton selectors (DataPagination.tsx)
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
  distributorSelectionList: '/distributor/zzctl-zzsfl-distributor-selection-subfile-screen',
} as const;
