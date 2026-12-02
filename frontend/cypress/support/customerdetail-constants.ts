/**
 * Centralized configuration for Customer Detail Maintenance (CUSTMNT1) Cypress E2E tests.
 * Covers Screen 1 (Customer Identification) and Screen 2 (Balance / Sales).
 *
 * DO NOT add new selectors to cypress/support/constants.ts — use this file for customerdetail tests.
 */

// Selectors organized by page/component
export const SELECTORS = {
  // ---------------------------------------------------------------------------
  // Screen 1 — Customer Identification (Screen1CustomerIdentification.tsx)
  // Uses PageLayout skeleton: page-layout is the header card; page-content is the sibling body card.
  // ---------------------------------------------------------------------------
  screen1: {
    // PageLayout skeleton selectors (PageLayout.tsx:73,75,78,106)
    pageLayout: '[data-testid="page-layout"]',
    pageHeader: '[data-testid="page-header"]',
    pageTitle: '[data-testid="page-title"]',
    pageContent: '[data-testid="page-content"]',

    // Validation message area — rendered when message.type === 'error' (PageLayout.tsx:95)
    pageMessageError: '[data-testid="page-message-error"]',

    // Header action buttons (GlobalActionsToolbar.tsx:62) — keys from Screen1CustomerIdentification.tsx:317,324,333
    cancelButton: '[data-testid="action-btn-cancel"]',
    nextButton: '[data-testid="action-btn-next"]',
    backButton: '[data-testid="action-btn-back"]',

    // TextInput fields — targeted by HTML id set via the `id` prop (Screen1CustomerIdentification.tsx:364-549)
    // readOnly=false (default) → wrapper is <div>, input is accessible via find('input')
    customerCodeInput: '#customerCode',
    nameInput: '#name',
    statementAccountCodeInput: '#statementAccountCode',
    relatedAccountCodeInput: '#relatedAccountCode',
    taxRegistrationInput: '#taxRegistration',
    bankNumberInput: '#bankNumber',
    bankAccountNumberInput: '#bankAccountNumber',
    forexCodeInput: '#forexCode',
    customerGroupCodeInput: '#customerGroupCode',
    // customerGroupDescription is disabled (readOnly=false, disabled=true) — wrapper is <div>
    customerGroupDescriptionInput: '#customerGroupDescription',
    repCodeInput: '#repCode',
    // salespersonName is disabled (readOnly=false, disabled=true) — wrapper is <div>
    salespersonNameInput: '#salespersonName',
    distributorCodeInput: '#distributorCode',
    // distributorName is disabled (readOnly=false, disabled=true) — wrapper is <div>
    distributorNameInput: '#distributorName',
  },

  // ---------------------------------------------------------------------------
  // Screen 2 — Balance / Sales (Screen2BalanceSales.tsx)
  // Does NOT use PageLayout — renders a raw div.page-layout (CSS class only, no data-testid).
  // GlobalActionsToolbar and Form are used directly.
  // ---------------------------------------------------------------------------
  screen2: {
    // GlobalActionsToolbar (GlobalActionsToolbar.tsx:48, Screen2BalanceSales.tsx:550)
    globalActionsToolbar: '[data-testid="global-actions-toolbar"]',

    // Action buttons (GlobalActionsToolbar.tsx:62,81)
    // primaryActions: key='save' (Screen2BalanceSales.tsx:504)
    saveButton: '[data-testid="action-btn-save"]',
    // secondaryActions: key='cancel' (Screen2BalanceSales.tsx:514)
    cancelButton: '[data-testid="action-btn-cancel"]',

    // Form skeleton selector (Form.tsx:95, Screen2BalanceSales.tsx:564)
    form: '[data-testid="form"]',

    // Form field inputs — targeted by HTML id equal to the Form field key (Form/fields.tsx:60)
    // All rendered as TextInput (type text or number) — wrapper is <div>, input via find('input')
    termsCodeInput: '#termsCode',
    creditLimitInput: '#creditLimit',
    settlementDiscountCodeInput: '#settlementDiscountCode',
    interestCodeInput: '#interestCode',
    creditGuaranteeTextInput: '#creditGuaranteeText',
    backorderFlagInput: '#backorderFlag',
    languageCodeInput: '#languageCode',
    dateLoadedInput: '#dateLoaded',
    changeDateInput: '#changeDate',
    lastSaleDateInput: '#lastSaleDate',
    dateLastPaymentInput: '#dateLastPayment',
    dateLastStatementInput: '#dateLastStatement',
    balanceInput: '#balance',
    linkedProspectCustomerNumberInput: '#linkedProspectCustomerNumber',
    lastSaleAmountInput: '#lastSaleAmount',
    lastPaymentAmountInput: '#lastPaymentAmount',
    currentPeriodPaymentAmountInput: '#currentPeriodPaymentAmount',
    currentPeriodClaimAmountInput: '#currentPeriodClaimAmount',
    currentPeriodSalesAmountInput: '#currentPeriodSalesAmount',
    currentPeriodCostAmountInput: '#currentPeriodCostAmount',
    yearToDateSalesAmountInput: '#yearToDateSalesAmount',
    priorYearSalesAmountInput: '#priorYearSalesAmount',
    aging30DaysAmountInput: '#aging30DaysAmount',
    aging60DaysAmountInput: '#aging60DaysAmount',
    aging90DaysAmountInput: '#aging90DaysAmount',
    aging120DaysAmountInput: '#aging120DaysAmount',
    aging150DaysAmountInput: '#aging150DaysAmount',
    aging180DaysAmountInput: '#aging180DaysAmount',
  },
} as const;

// URL paths (relative to baseUrl configured in cypress.config.ts)
// Route pattern: /customer-detail/screen-1-customer-identification/:customerCode (App.tsx:64)
// Route pattern: /customer-detail/screen-2-balance-sales/:customerCode (App.tsx:69)
export const URLS = {
  screen1: (customerCode: string) =>
    `/customer-detail/screen-1-customer-identification/${encodeURIComponent(customerCode)}`,
  screen2: (customerCode: string) =>
    `/customer-detail/screen-2-balance-sales/${encodeURIComponent(customerCode)}`,
} as const;
