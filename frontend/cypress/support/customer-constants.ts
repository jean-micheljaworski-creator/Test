/**
 * Centralized configuration for Customer (WWCUSTS) Cypress E2E tests
 * This file contains all selectors and URLs for the customer list and
 * customer maintenance pages.
 *
 * DO NOT add new selectors to cypress/support/constants.ts — use this file for customer tests.
 */

// Selectors organized by page/component
export const SELECTORS = {
  customerList: {
    // PageLayout skeleton selectors — header card (PageLayout.tsx:73,75,78)
    pageLayout: '[data-testid="page-layout"]',
    pageHeader: '[data-testid="page-header"]',
    pageTitle: '[data-testid="page-title"]',
    // page-content is a sibling card, NOT nested inside page-layout (PageLayout.tsx:106)
    pageContent: '[data-testid="page-content"]',

    // Header action buttons — keys from CustomerListScreenWorkWithCustomers.tsx:254,264
    addButton: '[data-testid="action-btn-add"]',
    backButton: '[data-testid="action-btn-back"]',

    // SearchControl skeleton selector (SearchControl.tsx)
    searchControl: '[data-testid="search-control"]',
    searchInput: '[data-testid="search-control"] #search-input',

    // DataGrid skeleton selectors (DataGrid.tsx:103,104,114,122,123)
    dataGridContainer: '[data-testid="data-grid-container"]',
    dataGridTable: '[data-testid="data-grid-table"]',
    dataGridLoading: '[data-testid="data-grid-loading"]',
    dataGridEmpty: '[data-testid="data-grid-empty"]',

    // Dynamic row selectors — keyed by customerCode (keyExtractor: CustomerListScreenWorkWithCustomers.tsx:303)
    dataGridRow: (customerCode: string) => `[data-testid="data-grid-row-${customerCode}"]`,
    rowEditAction: (customerCode: string) => `[data-testid="row-action-edit-${customerCode}"]`,
    rowDeleteAction: (customerCode: string) => `[data-testid="row-action-delete-${customerCode}"]`,
    rowViewAction: (customerCode: string) => `[data-testid="row-action-view-${customerCode}"]`,
    rowCustomerDetailAction: (customerCode: string) => `[data-testid="row-action-customerDetail-${customerCode}"]`,
    rowWorkWithOrdersAction: (customerCode: string) => `[data-testid="row-action-workWithOrders-${customerCode}"]`,

    // DataPagination skeleton selectors (DataPagination.tsx)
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

  customerMaintenance: {
    // PageLayout skeleton selectors
    pageLayout: '[data-testid="page-layout"]',
    pageHeader: '[data-testid="page-header"]',
    pageTitle: '[data-testid="page-title"]',
    pageContent: '[data-testid="page-content"]',

    // Header action buttons — keys from CustomerMaintenanceScreenAddChangeDeleteDisplay.tsx:540,545,562,573
    cancelButton: '[data-testid="action-btn-cancel"]',
    saveButton: '[data-testid="action-btn-save"]',
    deleteButton: '[data-testid="action-btn-delete"]',
    ordersButton: '[data-testid="action-btn-orders"]',
    backButton: '[data-testid="action-btn-back"]',

    // Customer code TextInput — data-testid from line 611 (readOnly=false → div wrapper)
    // Use .find('input') for value assertions and interactions
    fieldCustomerCode: '[data-testid="field-customerCode"]',

    // Form fields (Form component) — use data-testid="form-field-{key}" or #fieldKey
    fieldName: '#name',
    fieldStatementAccountCode: '#statementAccountCode',
    fieldRelatedAccountCode: '#relatedAccountCode',
    fieldTaxRegistration: '#taxRegistration',
    fieldBankNumber: '#bankNumber',
    fieldBankAccountNumber: '#bankAccountNumber',
    fieldForexCode: '#forexCode',
    fieldCreditLimit: '#creditLimit',
    fieldTermsCode: '#termsCode',
    fieldSettlementDiscountCode: '#settlementDiscountCode',
    fieldInterestCode: '#interestCode',
    fieldCreditGuarantee: '#creditGuarantee',
    fieldBackOrderStatus: '#backOrderStatus',
    fieldLanguageCode: '#languageCode',

    // Lookup-enabled TextInput fields (readOnly=false → div wrapper) — CustomerMaintenanceScreen lines 751,768,806,843
    fieldCustomerGroupCode: '[data-testid="field-customerGroupCode"]',
    fieldRepCode: '[data-testid="field-repCode"]',
    fieldDistributorCode: '[data-testid="field-distributorCode"]',

    // Read-only output TextInput fields (readOnly=true → span wrapper) — lines 778,813,850
    // Use .should('contain.text', ...) — no inner input
    fieldCustomerGroupDescription: '[data-testid="field-customerGroupDescription"]',
    fieldSalespersonName: '[data-testid="field-salespersonName"]',
    fieldDistributorName: '[data-testid="field-distributorName"]',

    // DateInput fields (readOnly=false → div wrapper with inner input) — lines 876,907,933
    fieldDateLoaded: '[data-testid="field-dateLoaded"]',
    fieldModifiedDate: '[data-testid="field-modifiedDate"]',
    fieldLastSaleDate: '[data-testid="field-lastSaleDate"]',

    // Lookup buttons for date fields (only visible in add/edit modes) — lines 885,918,942
    lookupDateLoaded: '[data-testid="lookup-dateLoaded"]',
    lookupModifiedDate: '[data-testid="lookup-modifiedDate"]',
    lookupLastSaleDate: '[data-testid="lookup-lastSaleDate"]',

    // Field-level error indicators (TextInput error prop)
    errorCustomerCode: '[data-testid="input-error-customerCode"]',
    errorName: '[data-testid="input-error-name"]',

    // Page message
    pageMessage: '[data-testid^="page-message-"]',
  },

  confirmationDialog: {
    // ConfirmationDialog uses DialogPanel — data-testid values from ConfirmationDialog.tsx
    confCustomerCode: '[data-testid="conf-customerCode"]',
    confName: '[data-testid="conf-name"]',
    confStatementAccountCode: '[data-testid="conf-statementAccountCode"]',
    confRelatedAccountCode: '[data-testid="conf-relatedAccountCode"]',
    confTaxRegistration: '[data-testid="conf-taxRegistration"]',
    confBankNumber: '[data-testid="conf-bankNumber"]',
    confBankAccountNumber: '[data-testid="conf-bankAccountNumber"]',
    confForexCode: '[data-testid="conf-forexCode"]',
    confCustomerGroupCode: '[data-testid="conf-customerGroupCode"]',
    confRepCode: '[data-testid="conf-repCode"]',
    confSalespersonName: '[data-testid="conf-salespersonName"]',
    confDistributorCode: '[data-testid="conf-distributorCode"]',
    confCreditLimit: '[data-testid="conf-creditLimit"]',
    confTermsCode: '[data-testid="conf-termsCode"]',
    confBackOrderStatus: '[data-testid="conf-backOrderStatus"]',
    confLanguageCode: '[data-testid="conf-languageCode"]',
    confDateLoaded: '[data-testid="conf-dateLoaded"]',
    confModifiedDate: '[data-testid="conf-modifiedDate"]',
    confLastSaleDate: '[data-testid="conf-lastSaleDate"]',

    // Dialog footer action buttons (ConfirmationDialog.tsx:59,66)
    cancelButton: '[data-testid="action-btn-cancel"]',
    confirmButton: '[data-testid="action-btn-confirm"]',
  },
} as const;

// URL paths (relative to baseUrl configured in cypress.config.ts)
export const URLS = {
  customerList: '/customer/customer-list-screen-work-with-customers',
  customerMaintenance: (customerCode: string, mode: string) =>
    `/customer/customer-maintenance-screen-add-change-delete-display/${encodeURIComponent(customerCode)}/${encodeURIComponent(mode)}`,
} as const;
