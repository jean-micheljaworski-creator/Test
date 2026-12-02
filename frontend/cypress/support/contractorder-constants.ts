/**
 * Centralized configuration for Contract Order (WWCONHDR) Cypress E2E tests.
 * This file contains all selectors and URLs for the contract list and
 * contract entry pages.
 *
 * DO NOT add new selectors to cypress/support/constants.ts — use this file for contractorder tests.
 */

// Selectors organized by page/component
export const SELECTORS = {
  contractList: {
    // PageLayout skeleton selectors — header card (PageLayout skeleton)
    pageLayout: '[data-testid="page-layout"]',
    pageHeader: '[data-testid="page-header"]',
    pageTitle: '[data-testid="page-title"]',
    // page-content is a sibling card, NOT nested inside page-layout (PageLayout skeleton)
    pageContent: '[data-testid="page-content"]',

    // Header action buttons — keys from ContractList.tsx:185,192
    addContractButton: '[data-testid="action-btn-add-contract"]',
    cancelButton: '[data-testid="action-btn-cancel"]',
    backButton: '[data-testid="action-btn-back"]',

    // FilterControls skeleton selector (ContractList.tsx:327)
    filterControls: '[data-testid="filter-controls"]',

    // DataGrid skeleton selectors (DataGrid skeleton)
    dataGridContainer: '[data-testid="data-grid-container"]',
    dataGridTable: '[data-testid="data-grid-table"]',
    dataGridLoading: '[data-testid="data-grid-loading"]',
    dataGridEmpty: '[data-testid="data-grid-empty"]',

    // Dynamic row selectors — keyed by contractNumber (keyExtractor: ContractList.tsx:344)
    dataGridRow: (contractNumber: number) => `[data-testid="data-grid-row-${contractNumber}"]`,
    rowChangeAction: (contractNumber: number) => `[data-testid="row-action-change-${contractNumber}"]`,
    rowDeleteAction: (contractNumber: number) => `[data-testid="row-action-delete-${contractNumber}"]`,
    rowDisplayAction: (contractNumber: number) => `[data-testid="row-action-display-${contractNumber}"]`,
    rowLinesAction: (contractNumber: number) => `[data-testid="row-action-lines-${contractNumber}"]`,

    // DataPagination skeleton selectors (DataPagination skeleton)
    paginationContainer: '[data-testid="pagination-container"]',
    paginationInfo: '[data-testid="pagination-info"]',
    paginationFirst: '[data-testid="pagination-first"]',
    paginationPrev: '[data-testid="pagination-prev"]',
    paginationNext: '[data-testid="pagination-next"]',
    paginationLast: '[data-testid="pagination-last"]',
    paginationPageSize: '[data-testid="pagination-page-size"]',
    paginationPage: (pageNum: number) => `[data-testid="pagination-page-${pageNum}"]`,

    // Page message (PageLayout message prop)
    pageMessage: '[data-testid^="page-message-"]',
  },

  contractEntry: {
    // PageLayout skeleton selectors
    pageLayout: '[data-testid="page-layout"]',
    pageHeader: '[data-testid="page-header"]',
    pageTitle: '[data-testid="page-title"]',
    pageContent: '[data-testid="page-content"]',

    // Header action buttons — keys from ContractEntry.tsx header buttons per mode
    // view mode: edit + back
    editButton: '[data-testid="action-btn-edit"]',
    // edit/add mode: cancel + save + back
    // delete mode: cancel + confirm-delete + back
    saveButton: '[data-testid="action-btn-save"]',
    cancelButton: '[data-testid="action-btn-cancel"]',
    confirmDeleteButton: '[data-testid="action-btn-confirm-delete"]',
    backButton: '[data-testid="action-btn-back"]',

    // Form skeleton selector (ContractEntry.tsx:839)
    form: '[data-testid="form"]',

    // Form fields via BaseInput id prop — ContractEntry.tsx formSections
    // BaseInput exception: target by field key using #fieldKey
    fieldContractNumber: '#contractNumber',
    fieldDebtorCode: '#debtorCode',
    fieldCustomerReference: '#customerReference',
    fieldContractDate: '#contractDate',
    fieldStatus: '#status',
    fieldRepCode: '#repCode',
    fieldContractValue: '#contractValue',
    fieldAddressLine1: '#addressLine1',
    fieldAddressLine2: '#addressLine2',
    fieldAddressLine3: '#addressLine3',
    fieldAddressLine4: '#addressLine4',
    fieldPostCode: '#postCode',
    fieldCountry: '#country',

    // Page message (business error ZMSAGE) — ContractEntry.tsx:755
    pageMessage: '[data-testid^="page-message-"]',
  },

  confirmationDialog: {
    // DialogPanel is a skeleton component — no custom data-testid on wrapper
    // Action buttons within Confirmation.tsx:108,114
    cancelButton: '[data-testid="action-btn-cancel"]',
    confirmButton: '[data-testid="action-btn-confirm"]',
  },
} as const;

// URL paths (relative to baseUrl configured in cypress.config.ts)
export const URLS = {
  contractList: (customerId: string) =>
    `/contract-order/contract-list/${encodeURIComponent(customerId)}`,
  contractEntry: (customerId: string, contractId: string, mode: string) =>
    `/contract-order/contract-entry/${encodeURIComponent(customerId)}/${encodeURIComponent(contractId)}/${encodeURIComponent(mode)}`,
} as const;
