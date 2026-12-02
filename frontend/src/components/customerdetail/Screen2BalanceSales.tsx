/**
 * Legacy program: CUSTMNT1
 * Display File: CUSTMNT1FMCF
 */
import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { useNavigation } from '../../hooks/useNavigation';
import { ROUTES } from '../../routes';
import { customerDetailApiService } from '../../api/customerdetail/customer-detail-api';
import type {
  CustomerDetailDto,
  CustomerDetailUpdateRequestDto,
  CustomerDetailBalanceSalesValidateRequestDto,
  CustomerDetailBalanceSalesValidateResultDto,
} from '../../types/customerdetail';
import { Form } from '../common/Form/Form';
import GlobalActionsToolbar from '../common/GlobalActionsToolbar/GlobalActionsToolbar';

interface Screen2BalanceSalesProps {
  onComplete?: () => void;   // If provided → dialog mode: call on successful save
  onCancel?: () => void;     // If provided → dialog mode: call on Cancel button
}

export const Screen2BalanceSales: React.FC<Screen2BalanceSalesProps> = ({
  onComplete,
  onCancel,
}) => {
  // URL parameter (decoded immediately)
  const params = useParams<{ customerCode: string }>();
  const customerCode = params.customerCode ? decodeURIComponent(params.customerCode) : '';

  const { navigateWithHistory } = useNavigation();

  // Loaded full customer record (needed to supply Screen-1 fields in the updateCustomer payload)
  const [data, setData] = useState<CustomerDetailDto | null>(null);

  // Loading / submitting state
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);

  // Dirty flag — true once any Screen-2 field value changes from the loaded baseline
  const [isDirty, setIsDirty] = useState<boolean>(false);

  // --- Editable Screen-2 form fields (all initialized from loaded CustomerDetailDto) ---

  // RPG: SWBTCD (CUSTS.XWBTCD) — Payment terms code — alphanumeric
  const [termsCode, setTermsCode] = useState<string>('');

  // RPG: SWGIVA (CUSTS.XWGIVA) — Credit limit — numeric 15.2
  // Visual rule: text-red-600 font-bold when balanceCreditError is set (IN36 condition)
  const [creditLimit, setCreditLimit] = useState<string>('');

  // RPG: SWAOCD (CUSTS.XWAOCD) — Settlement discount code — alphanumeric
  const [settlementDiscountCode, setSettlementDiscountCode] = useState<string>('');

  // RPG: SWBBCD (CUSTS.XWBBCD) — Interest code — alphanumeric
  const [interestCode, setInterestCode] = useState<string>('');

  // RPG: SWG4T0 (CUSTS.XWG4T0) — Credit guarantee text — alphanumeric
  const [creditGuaranteeText, setCreditGuaranteeText] = useState<string>('');

  // RPG: SWC7ST (CUSTS.XWC7ST) — Backorder flag — alphanumeric
  const [backorderFlag, setBackorderFlag] = useState<string>('');

  // RPG: SWDAST (CUSTS.XWDAST) — Language code — alphanumeric
  const [languageCode, setLanguageCode] = useState<string>('');

  // RPG: SWBPD0 (CUSTS.XWBPD0) — Date loaded — date (yyyy-MM-dd exchange format)
  const [dateLoaded, setDateLoaded] = useState<string>('');

  // RPG: SWBAD0 (CUSTS.XWBAD0) — Change date — date (yyyy-MM-dd exchange format)
  const [changeDate, setChangeDate] = useState<string>('');

  // RPG: SWARDT (CUSTS.XWARDT) — Last sale date — date (yyyy-MM-dd exchange format)
  const [lastSaleDate, setLastSaleDate] = useState<string>('');

  // RPG: SWASDT (CUSTS.XWASDT) — Date last payment — date (yyyy-MM-dd exchange format)
  const [dateLastPayment, setDateLastPayment] = useState<string>('');

  // RPG: SWBQDT (CUSTS.XWBQDT) — Date last statement — date (yyyy-MM-dd exchange format)
  const [dateLastStatement, setDateLastStatement] = useState<string>('');

  // RPG: SWIDV0 (CUSTS.XWIDV0) — Current balance — numeric 15.2
  // Visual rule: text-red-600 font-bold when balanceCreditError is set (IN36 condition)
  const [balance, setBalance] = useState<string>('');

  // RPG: XUSNO (CUSF.CUSNO) — Linked prospect/customer number — numeric 5.0, required
  // Visual rule: text-red-600 font-bold when prospectNumberError is set (IN37 condition)
  const [linkedProspectCustomerNumber, setLinkedProspectCustomerNumber] = useState<string>('');

  // --- Sales / amount fields (all numeric, 2 decimal places) ---

  // RPG: SWF0VA (CUSTS.XWF0VA) — Amount of last sale
  const [lastSaleAmount, setLastSaleAmount] = useState<string>('');

  // RPG: SWFAVA (CUSTS.XWFAVA) — Amount of last payment
  const [lastPaymentAmount, setLastPaymentAmount] = useState<string>('');

  // RPG: SWFBVA (CUSTS.XWFBVA) — Current period payment amount
  const [currentPeriodPaymentAmount, setCurrentPeriodPaymentAmount] = useState<string>('');

  // RPG: SWFCVA (CUSTS.XWFCVA) — Current period claim amount
  const [currentPeriodClaimAmount, setCurrentPeriodClaimAmount] = useState<string>('');

  // RPG: SWFDVA (CUSTS.XWFDVA) — Current period sales amount
  const [currentPeriodSalesAmount, setCurrentPeriodSalesAmount] = useState<string>('');

  // RPG: SWFEVA (CUSTS.XWFEVA) — Current period cost amount
  const [currentPeriodCostAmount, setCurrentPeriodCostAmount] = useState<string>('');

  // RPG: SWFFVA (CUSTS.XWFFVA) — Year-to-date sales amount
  const [yearToDateSalesAmount, setYearToDateSalesAmount] = useState<string>('');

  // RPG: SWFGVA (CUSTS.XWFGVA) — Prior year sales amount
  const [priorYearSalesAmount, setPriorYearSalesAmount] = useState<string>('');

  // RPG: SWFHVA (CUSTS.XWFHVA) — Aging 30-day bucket
  const [aging30DaysAmount, setAging30DaysAmount] = useState<string>('');

  // RPG: SWFIVA (CUSTS.XWFIVA) — Aging 60-day bucket
  const [aging60DaysAmount, setAging60DaysAmount] = useState<string>('');

  // RPG: SWFJVA (CUSTS.XWFJVA) — Aging 90-day bucket
  const [aging90DaysAmount, setAging90DaysAmount] = useState<string>('');

  // RPG: SWFKVA (CUSTS.XWFKVA) — Aging 120-day bucket
  const [aging120DaysAmount, setAging120DaysAmount] = useState<string>('');

  // RPG: SWFLVA (CUSTS.XWFLVA) — Aging 150-day bucket
  const [aging150DaysAmount, setAging150DaysAmount] = useState<string>('');

  // RPG: SWGGVA (CUSTS.XWGGVA) — Aging 180-day bucket
  const [aging180DaysAmount, setAging180DaysAmount] = useState<string>('');

  // --- Validation error state ---

  // IN36 condition: balance exceeds credit limit (OES0373)
  // Visual rule: when set, creditLimit and balance fields get text-red-600 font-bold styling
  const [balanceCreditError, setBalanceCreditError] = useState<string | undefined>(undefined);

  // IN37 condition: linkedProspectCustomerNumber is zero or not found in CUSFL3 (CNP0008 / CNP0002)
  // Visual rule: when set, linkedProspectCustomerNumber field gets text-red-600 font-bold styling
  const [prospectNumberError, setProspectNumberError] = useState<string | undefined>(undefined);

  // General validation message (ZMSAGE — output-only, displays last error message)
  // Visual rule: text-red-600 font-bold when present (IN99 condition)
  const [validationMessage, setValidationMessage] = useState<string | undefined>(undefined);

  // Prospect/customer prompt dialog state (for CUSFSEL placeholder)
  const [isProspectDialogOpen, setIsProspectDialogOpen] = useState<boolean>(false);

  // Date prompt open states — one per date field
  const [isDateLoadedPromptOpen, setIsDateLoadedPromptOpen] = useState<boolean>(false);
  const [isChangeDatePromptOpen, setIsChangeDatePromptOpen] = useState<boolean>(false);
  const [isLastSaleDatePromptOpen, setIsLastSaleDatePromptOpen] = useState<boolean>(false);
  const [isDateLastPaymentPromptOpen, setIsDateLastPaymentPromptOpen] = useState<boolean>(false);
  const [isDateLastStatementPromptOpen, setIsDateLastStatementPromptOpen] = useState<boolean>(false);

  // --- Data Loading ---
  useEffect(() => {
    if (!customerCode) return;
    setIsLoading(true);
    customerDetailApiService
      .getCustomer(customerCode)
      .then((dto: CustomerDetailDto) => {
        setData(dto);
        // Populate all Screen-2 editable fields from the loaded DTO
        setTermsCode(dto.termsCode ?? '');
        setCreditLimit(dto.creditLimit != null ? String(dto.creditLimit) : '');
        setSettlementDiscountCode(dto.settlementDiscountCode ?? '');
        setInterestCode(dto.interestCode ?? '');
        setCreditGuaranteeText(dto.creditGuarantee ?? '');
        setBackorderFlag(dto.backOrderStatus ?? '');
        setLanguageCode(dto.languageCode ?? '');
        setDateLoaded(dto.dateLoaded ?? '');
        setChangeDate(dto.modifiedDate ?? '');
        setLastSaleDate(dto.lastSaleDate ?? '');
        setDateLastPayment(dto.lastPaymentDate ?? '');
        setDateLastStatement(dto.lastStatementDate ?? '');
        setBalance(dto.balance != null ? String(dto.balance) : '');
        setLinkedProspectCustomerNumber(dto.prospectNumber != null ? String(dto.prospectNumber) : '');
        setLastSaleAmount(dto.lastSaleAmount != null ? String(dto.lastSaleAmount) : '');
        setLastPaymentAmount(dto.lastPaymentAmount != null ? String(dto.lastPaymentAmount) : '');
        setCurrentPeriodPaymentAmount(dto.currentPaymentAmount != null ? String(dto.currentPaymentAmount) : '');
        setCurrentPeriodClaimAmount(dto.currentClaimAmount != null ? String(dto.currentClaimAmount) : '');
        setCurrentPeriodSalesAmount(dto.currentSalesAmount != null ? String(dto.currentSalesAmount) : '');
        setCurrentPeriodCostAmount(dto.currentCostAmount != null ? String(dto.currentCostAmount) : '');
        setYearToDateSalesAmount(dto.yearToDateSalesAmount != null ? String(dto.yearToDateSalesAmount) : '');
        setPriorYearSalesAmount(dto.lastYearSalesAmount != null ? String(dto.lastYearSalesAmount) : '');
        setAging30DaysAmount(dto.ageing030DaysAmount != null ? String(dto.ageing030DaysAmount) : '');
        setAging60DaysAmount(dto.ageing060DaysAmount != null ? String(dto.ageing060DaysAmount) : '');
        setAging90DaysAmount(dto.ageing090DaysAmount != null ? String(dto.ageing090DaysAmount) : '');
        setAging120DaysAmount(dto.ageing120DaysAmount != null ? String(dto.ageing120DaysAmount) : '');
        setAging150DaysAmount(dto.ageing150DaysAmount != null ? String(dto.ageing150DaysAmount) : '');
        setAging180DaysAmount(dto.ageing180DaysAmount != null ? String(dto.ageing180DaysAmount) : '');
        setIsDirty(false);
      })
      .finally(() => setIsLoading(false));
  }, [customerCode]);

  // --- Field Change Handler ---
  const handleFieldChange = (key: string, value: string) => {
    const str = value != null ? String(value) : '';
    switch (key) {
      case 'termsCode': setTermsCode(str); break;
      case 'creditLimit': setCreditLimit(str); break;
      case 'settlementDiscountCode': setSettlementDiscountCode(str); break;
      case 'interestCode': setInterestCode(str); break;
      case 'creditGuaranteeText': setCreditGuaranteeText(str); break;
      case 'backorderFlag': setBackorderFlag(str); break;
      case 'languageCode': setLanguageCode(str); break;
      case 'dateLoaded': setDateLoaded(str); break;
      case 'changeDate': setChangeDate(str); break;
      case 'lastSaleDate': setLastSaleDate(str); break;
      case 'dateLastPayment': setDateLastPayment(str); break;
      case 'dateLastStatement': setDateLastStatement(str); break;
      case 'balance': setBalance(str); break;
      case 'linkedProspectCustomerNumber': setLinkedProspectCustomerNumber(str); break;
      case 'lastSaleAmount': setLastSaleAmount(str); break;
      case 'lastPaymentAmount': setLastPaymentAmount(str); break;
      case 'currentPeriodPaymentAmount': setCurrentPeriodPaymentAmount(str); break;
      case 'currentPeriodClaimAmount': setCurrentPeriodClaimAmount(str); break;
      case 'currentPeriodSalesAmount': setCurrentPeriodSalesAmount(str); break;
      case 'currentPeriodCostAmount': setCurrentPeriodCostAmount(str); break;
      case 'yearToDateSalesAmount': setYearToDateSalesAmount(str); break;
      case 'priorYearSalesAmount': setPriorYearSalesAmount(str); break;
      case 'aging30DaysAmount': setAging30DaysAmount(str); break;
      case 'aging60DaysAmount': setAging60DaysAmount(str); break;
      case 'aging90DaysAmount': setAging90DaysAmount(str); break;
      case 'aging120DaysAmount': setAging120DaysAmount(str); break;
      case 'aging150DaysAmount': setAging150DaysAmount(str); break;
      case 'aging180DaysAmount': setAging180DaysAmount(str); break;
      default: break;
    }
    setIsDirty(true);
  };

  // --- Validation Helpers ---
  const clearValidationErrors = () => {
    setBalanceCreditError(undefined);
    setProspectNumberError(undefined);
    setValidationMessage(undefined);
  };

  // Returns true if client-side checks pass (does not replace backend validation)
  const runClientValidation = (): boolean => {
    clearValidationErrors();
    const prospectNum = parseInt(linkedProspectCustomerNumber, 10);
    if (isNaN(prospectNum) || prospectNum <= 0) {
      // IN37 / CNP0008: Linked prospect/customer number is zero or invalid
      setProspectNumberError('Linked prospect/customer number must be a non-zero value.');
      // Note: ZMSAGE is not populated for CNP0008 in the legacy program — no setValidationMessage here
      return false;
    }
    return true;
  };

  // --- Save Handler ---
  const handleSave = async () => {
    if (!customerCode || !data) return;
    if (!runClientValidation()) return;

    setIsSubmitting(true);
    clearValidationErrors();

    try {
      // Step 1: Call validateCustomerBalanceSales (maps to legacy VALID2)
      const validateRequest: CustomerDetailBalanceSalesValidateRequestDto = {
        creditLimit: creditLimit !== '' ? parseFloat(creditLimit) : undefined,
        balance: balance !== '' ? parseFloat(balance) : undefined,
        prospectNumber: parseInt(linkedProspectCustomerNumber, 10),
      };

      const validateResult: CustomerDetailBalanceSalesValidateResultDto =
        await customerDetailApiService.validateCustomerBalanceSales(customerCode, validateRequest);

      if (!validateResult.valid) {
        // Handle specific error codes from the validate endpoint
        const code = validateResult.businessErrorCode ?? '';
        const msg = validateResult.businessErrorMessage ?? '';

        if (code === 'OES0373') {
          // IN36: balance exceeds credit limit — highlight both creditLimit and balance in red
          // Note: ZMSAGE is not populated for OES0373 in the legacy program
          setBalanceCreditError(msg || 'Customer balance exceeds credit limit.');
          // Do NOT set validationMessage for OES0373 (matches legacy behavior)
        } else if (code === 'CNP0008') {
          // IN37: linked prospect/customer number is zero
          setProspectNumberError(msg || 'Linked prospect/customer number must be non-zero.');
          // Do NOT set validationMessage for CNP0008 (matches legacy behavior)
        } else if (code === 'CNP0002') {
          // IN37: linked prospect/customer number not found in CUSFL3
          setProspectNumberError(msg || 'Linked prospect/customer number does not exist in the reference.');
          // CNP0002 IS shown in ZMSAGE in the legacy program
          setValidationMessage(msg || 'Linked prospect/customer number does not exist in the reference.');
        } else {
          // Unknown error code — show in validation message area
          setValidationMessage(msg);
        }
        return; // Do not proceed to update
      }

      // Step 2: All validations passed — call updateCustomer with all fields from both panels
      // Screen-1 fields are taken from the loaded `data` DTO (loaded on entry to this screen).
      // Screen-2 fields are taken from the current form state.
      const updateRequest: CustomerDetailUpdateRequestDto = {
        // --- Screen-1 fields (from loaded data, not editable on this screen) ---
        name: data.name,
        statementAccountCode: data.statementAccountCode,
        relatedAccountCode: data.relatedAccountCode,
        taxRegistration: data.taxRegistration,
        bankNumber: data.bankNumber,
        bankAccountNumber: data.bankAccountNumber,
        forexCode: data.forexCode,
        customerGroupCode: data.customerGroupCode,
        repCode: data.repCode ?? '',
        distributorCode: data.distributorCode ?? '',
        // --- Screen-2 fields (from current form state) ---
        termsCode: termsCode || undefined,
        creditLimit: creditLimit !== '' ? parseFloat(creditLimit) : undefined,
        settlementDiscountCode: settlementDiscountCode || undefined,
        interestCode: interestCode || undefined,
        creditGuarantee: creditGuaranteeText || undefined,
        backOrderStatus: backorderFlag || undefined,
        languageCode: languageCode || undefined,
        dateLoaded: dateLoaded || undefined,
        modifiedDate: changeDate || undefined,
        lastSaleDate: lastSaleDate || undefined,
        lastPaymentDate: dateLastPayment || undefined,
        lastStatementDate: dateLastStatement || undefined,
        balance: balance !== '' ? parseFloat(balance) : undefined,
        prospectNumber: parseInt(linkedProspectCustomerNumber, 10),
        lastSaleAmount: lastSaleAmount !== '' ? parseFloat(lastSaleAmount) : undefined,
        lastPaymentAmount: lastPaymentAmount !== '' ? parseFloat(lastPaymentAmount) : undefined,
        currentPaymentAmount: currentPeriodPaymentAmount !== '' ? parseFloat(currentPeriodPaymentAmount) : undefined,
        currentClaimAmount: currentPeriodClaimAmount !== '' ? parseFloat(currentPeriodClaimAmount) : undefined,
        currentSalesAmount: currentPeriodSalesAmount !== '' ? parseFloat(currentPeriodSalesAmount) : undefined,
        currentCostAmount: currentPeriodCostAmount !== '' ? parseFloat(currentPeriodCostAmount) : undefined,
        yearToDateSalesAmount: yearToDateSalesAmount !== '' ? parseFloat(yearToDateSalesAmount) : undefined,
        lastYearSalesAmount: priorYearSalesAmount !== '' ? parseFloat(priorYearSalesAmount) : undefined,
        currentAmount: data.currentAmount,
        ageing030DaysAmount: aging30DaysAmount !== '' ? parseFloat(aging30DaysAmount) : undefined,
        ageing060DaysAmount: aging60DaysAmount !== '' ? parseFloat(aging60DaysAmount) : undefined,
        ageing090DaysAmount: aging90DaysAmount !== '' ? parseFloat(aging90DaysAmount) : undefined,
        ageing120DaysAmount: aging120DaysAmount !== '' ? parseFloat(aging120DaysAmount) : undefined,
        ageing150DaysAmount: aging150DaysAmount !== '' ? parseFloat(aging150DaysAmount) : undefined,
        ageing180DaysAmount: aging180DaysAmount !== '' ? parseFloat(aging180DaysAmount) : undefined,
      };

      await customerDetailApiService.updateCustomer(customerCode, updateRequest);

      // Step 3: After successful save — navigate to WWCUSTS (external program)
      if (onComplete) {
        onComplete();
      } else {
        // Program call - WWCUSTS - Navigate to Work with Customers after successful save
        navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS);
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  // --- Cancel Handler ---
  // F3 — "Cancel" button behavior: Cancels the entire transaction (no save). Returns to WWCUSTS.
  const handleCancel = () => {
    if (onCancel) {
      // Dialog mode: notify parent to close
      onCancel();
    } else {
      // Program call - WWCUSTS - Cancel entire transaction — navigate back to Work with Customers without saving
      navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS);
    }
  };

  // --- Prospect/Customer Prompt Handlers (CUSFSEL — F4 on linkedProspectCustomerNumber) ---
  const handleOpenProspectPrompt = () => {
    setIsProspectDialogOpen(true);
  };

  const handleProspectPromptComplete = (selectedValue: number) => {
    // Program call - CUSFSEL - multi_program_placeholder
    // This will be replaced with the CUSFSEL dialog component when implemented.
    // If selectedValue is non-zero, update linkedProspectCustomerNumber.
    if (selectedValue > 0) {
      setLinkedProspectCustomerNumber(String(selectedValue));
      setIsDirty(true);
    }
    setIsProspectDialogOpen(false);
  };

  const handleProspectPromptCancel = () => {
    setIsProspectDialogOpen(false);
  };

  // --- Date Prompt Handlers (CALENDAR — F4 on date fields) ---

  // dateLoaded
  const handleDateLoadedPromptOpen = () => setIsDateLoadedPromptOpen(true);
  const handleDateLoadedPromptComplete = (_selectedDate: string) => {
    // Program call - CALENDAR - multi_program_placeholder
    // Replace with CALENDAR result when integrated: setDateLoaded(selectedDate); setIsDirty(true);
    setIsDateLoadedPromptOpen(false);
  };
  const handleDateLoadedPromptCancel = () => setIsDateLoadedPromptOpen(false);

  // changeDate
  const handleChangeDatePromptOpen = () => setIsChangeDatePromptOpen(true);
  const handleChangeDatePromptComplete = (_selectedDate: string) => {
    // Program call - CALENDAR - multi_program_placeholder
    // Replace with CALENDAR result when integrated: setChangeDate(selectedDate); setIsDirty(true);
    setIsChangeDatePromptOpen(false);
  };
  const handleChangeDatePromptCancel = () => setIsChangeDatePromptOpen(false);

  // lastSaleDate
  const handleLastSaleDatePromptOpen = () => setIsLastSaleDatePromptOpen(true);
  const handleLastSaleDatePromptComplete = (_selectedDate: string) => {
    // Program call - CALENDAR - multi_program_placeholder
    // Replace with CALENDAR result when integrated: setLastSaleDate(selectedDate); setIsDirty(true);
    setIsLastSaleDatePromptOpen(false);
  };
  const handleLastSaleDatePromptCancel = () => setIsLastSaleDatePromptOpen(false);

  // dateLastPayment
  const handleDateLastPaymentPromptOpen = () => setIsDateLastPaymentPromptOpen(true);
  const handleDateLastPaymentPromptComplete = (_selectedDate: string) => {
    // Program call - CALENDAR - multi_program_placeholder
    // Replace with CALENDAR result when integrated: setDateLastPayment(selectedDate); setIsDirty(true);
    setIsDateLastPaymentPromptOpen(false);
  };
  const handleDateLastPaymentPromptCancel = () => setIsDateLastPaymentPromptOpen(false);

  // dateLastStatement
  const handleDateLastStatementPromptOpen = () => setIsDateLastStatementPromptOpen(true);
  const handleDateLastStatementPromptComplete = (_selectedDate: string) => {
    // Program call - CALENDAR - multi_program_placeholder
    // Replace with CALENDAR result when integrated: setDateLastStatement(selectedDate); setIsDirty(true);
    setIsDateLastStatementPromptOpen(false);
  };
  const handleDateLastStatementPromptCancel = () => setIsDateLastStatementPromptOpen(false);

  // Suppress unused warning — handlers are wired for future integration
  void isDirty;
  void handleProspectPromptComplete;
  void handleProspectPromptCancel;
  void handleDateLoadedPromptComplete;
  void handleDateLoadedPromptCancel;
  void handleChangeDatePromptComplete;
  void handleChangeDatePromptCancel;
  void handleLastSaleDatePromptComplete;
  void handleLastSaleDatePromptCancel;
  void handleDateLastPaymentPromptComplete;
  void handleDateLastPaymentPromptCancel;
  void handleDateLastStatementPromptComplete;
  void handleDateLastStatementPromptCancel;

  // --- Form Values ---
  const formValues: Record<string, string | number | Date | null> = {
    termsCode,
    creditLimit,
    settlementDiscountCode,
    interestCode,
    creditGuaranteeText,
    backorderFlag,
    languageCode,
    // Date fields rendered as text (type: 'text' with button) — values are yyyy-MM-dd strings
    dateLoaded,
    changeDate,
    lastSaleDate,
    dateLastPayment,
    dateLastStatement,
    balance,
    linkedProspectCustomerNumber,
    lastSaleAmount,
    lastPaymentAmount,
    currentPeriodPaymentAmount,
    currentPeriodClaimAmount,
    currentPeriodSalesAmount,
    currentPeriodCostAmount,
    yearToDateSalesAmount,
    priorYearSalesAmount,
    aging30DaysAmount,
    aging60DaysAmount,
    aging90DaysAmount,
    aging120DaysAmount,
    aging150DaysAmount,
    aging180DaysAmount,
  };

  // formErrors object for field-level red highlights
  // The Form component's errors prop maps field key → error message and applies error styling
  const formErrors: Record<string, string> = {};
  if (balanceCreditError) {
    // IN36: both creditLimit and balance get error styling
    formErrors['creditLimit'] = balanceCreditError;
    formErrors['balance'] = balanceCreditError;
  }
  if (prospectNumberError) {
    // IN37: linkedProspectCustomerNumber gets error styling
    formErrors['linkedProspectCustomerNumber'] = prospectNumberError;
  }

  // --- GlobalActionsToolbar buttons ---
  // Screen 2 is always in edit mode. Button order for edit mode: [Cancel] [Save]
  const primaryActions = [
    {
      key: 'save',
      label: 'Save',
      variant: 'primary' as const,
      // Save button: disabled when isSubmitting or isLoading
      disabled: isSubmitting || isLoading,
      onClick: handleSave,
    },
  ];

  const secondaryActions = [
    {
      key: 'cancel',
      label: 'Cancel',
      // F3: Cancel button — cancels entire transaction, skips save, ends program
      variant: 'secondary' as const,
      disabled: isSubmitting,
      onClick: handleCancel,
    },
  ];

  if (isLoading) {
    return (
      <div className="page-layout">
        <div className="card">
          <div className="card-body">
            <p className="text-gray-700">Loading...</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="page-layout">
      <div className="card">
        <div className="card-header">
          <h1 className="card-title text-gray-700">
            Screen 2 — Balance / Sales
            {customerCode && (
              <span className="ml-2 text-gray-500 text-sm font-normal">
                Customer: {customerCode}
              </span>
            )}
          </h1>
        </div>

        <GlobalActionsToolbar
          primaryActions={primaryActions}
          secondaryActions={secondaryActions}
        />

        <div className="card-body">
          {/* ZMSAGE: Validation message area (OUTPUT only — RPG: ZMSAGE, usage: OUTPUT)
              Visual rule: text-red-600 font-bold when IN99 (validationMessage present) */}
          {validationMessage && (
            <div className="alert alert-error mb-4">
              <p className="text-red-600 font-bold">{validationMessage}</p>
            </div>
          )}

          <Form
            sections={[
              {
                key: 'creditTerms',
                title: 'Credit & Terms',
                fields: [
                  // termsCode — RPG: SWBTCD / CUSTS.XWBTCD
                  { key: 'termsCode', label: 'Payment Terms Code', type: 'text' },
                  // creditLimit — RPG: SWGIVA / CUSTS.XWGIVA — 15.2 numeric
                  // Visual rule IN36: error styling applied via formErrors['creditLimit']
                  { key: 'creditLimit', label: 'Credit Limit', type: 'number' },
                  // settlementDiscountCode — RPG: SWAOCD / CUSTS.XWAOCD
                  { key: 'settlementDiscountCode', label: 'Settlement Discount Code', type: 'text' },
                  // interestCode — RPG: SWBBCD / CUSTS.XWBBCD
                  { key: 'interestCode', label: 'Interest Code', type: 'text' },
                  // creditGuaranteeText — RPG: SWG4T0 / CUSTS.XWG4T0
                  { key: 'creditGuaranteeText', label: 'Credit Guarantee', type: 'text' },
                  // backorderFlag — RPG: SWC7ST / CUSTS.XWC7ST
                  { key: 'backorderFlag', label: 'Backorder Flag', type: 'text' },
                  // languageCode — RPG: SWDAST / CUSTS.XWDAST
                  { key: 'languageCode', label: 'Language Code', type: 'text' },
                ],
              },
              {
                key: 'dates',
                title: 'Dates',
                // Date fields use type: 'text' with F4 button to trigger CALENDAR placeholder.
                // DateFieldConfig does not support button; text type with button is used instead.
                fields: [
                  // dateLoaded — RPG: SWBPD0 / CUSTS.XWBPD0 — F4 → CALENDAR placeholder
                  {
                    key: 'dateLoaded',
                    label: 'Date Loaded',
                    type: 'text',
                    button: {
                      key: 'promptDateLoaded',
                      label: 'F4',
                      onClick: handleDateLoadedPromptOpen,
                    },
                  },
                  // changeDate — RPG: SWBAD0 / CUSTS.XWBAD0 — F4 → CALENDAR placeholder
                  {
                    key: 'changeDate',
                    label: 'Chg-Date',
                    type: 'text',
                    button: {
                      key: 'promptChangeDate',
                      label: 'F4',
                      onClick: handleChangeDatePromptOpen,
                    },
                  },
                  // lastSaleDate — RPG: SWARDT / CUSTS.XWARDT — F4 → CALENDAR placeholder
                  {
                    key: 'lastSaleDate',
                    label: 'Last Sale',
                    type: 'text',
                    button: {
                      key: 'promptLastSaleDate',
                      label: 'F4',
                      onClick: handleLastSaleDatePromptOpen,
                    },
                  },
                  // dateLastPayment — RPG: SWASDT / CUSTS.XWASDT — F4 → CALENDAR placeholder
                  {
                    key: 'dateLastPayment',
                    label: 'Date Last Pay',
                    type: 'text',
                    button: {
                      key: 'promptDateLastPayment',
                      label: 'F4',
                      onClick: handleDateLastPaymentPromptOpen,
                    },
                  },
                  // dateLastStatement — RPG: SWBQDT / CUSTS.XWBQDT — F4 → CALENDAR placeholder
                  {
                    key: 'dateLastStatement',
                    label: 'Date Last Stmt',
                    type: 'text',
                    button: {
                      key: 'promptDateLastStatement',
                      label: 'F4',
                      onClick: handleDateLastStatementPromptOpen,
                    },
                  },
                ],
              },
              {
                key: 'balanceLinked',
                title: 'Balance & Linked Record',
                fields: [
                  // balance — RPG: SWIDV0 / CUSTS.XWIDV0 — 15.2 numeric
                  // Visual rule IN36: error styling applied via formErrors['balance']
                  { key: 'balance', label: 'Current Balance', type: 'number' },
                  // linkedProspectCustomerNumber — RPG: XUSNO / CUSF.CUSNO — 5-digit, required
                  // Visual rule IN37: error styling applied via formErrors['linkedProspectCustomerNumber']
                  // F4 → CUSFSEL prompt placeholder
                  {
                    key: 'linkedProspectCustomerNumber',
                    label: 'Linked Prospect/Customer No.',
                    type: 'number',
                    required: true,
                    button: {
                      key: 'promptProspect',
                      label: 'F4',
                      onClick: handleOpenProspectPrompt,
                    },
                  },
                ],
              },
              {
                key: 'salesHistory',
                title: 'Sales History',
                fields: [
                  // lastSaleAmount — RPG: SWF0VA / CUSTS.XWF0VA
                  { key: 'lastSaleAmount', label: 'Last Sale Amount', type: 'number' },
                  // lastPaymentAmount — RPG: SWFAVA / CUSTS.XWFAVA
                  { key: 'lastPaymentAmount', label: 'Last Payment Amount', type: 'number' },
                  // currentPeriodPaymentAmount — RPG: SWFBVA / CUSTS.XWFBVA
                  { key: 'currentPeriodPaymentAmount', label: 'Current Period Payments', type: 'number' },
                  // currentPeriodClaimAmount — RPG: SWFCVA / CUSTS.XWFCVA
                  { key: 'currentPeriodClaimAmount', label: 'Current Period Claims', type: 'number' },
                  // currentPeriodSalesAmount — RPG: SWFDVA / CUSTS.XWFDVA
                  { key: 'currentPeriodSalesAmount', label: 'Current Period Sales', type: 'number' },
                  // currentPeriodCostAmount — RPG: SWFEVA / CUSTS.XWFEVA
                  { key: 'currentPeriodCostAmount', label: 'Current Period Cost', type: 'number' },
                  // yearToDateSalesAmount — RPG: SWFFVA / CUSTS.XWFFVA
                  { key: 'yearToDateSalesAmount', label: 'YTD Sales', type: 'number' },
                  // priorYearSalesAmount — RPG: SWFGVA / CUSTS.XWFGVA
                  { key: 'priorYearSalesAmount', label: 'Prior Year Sales', type: 'number' },
                ],
              },
              {
                key: 'aging',
                title: 'Aging',
                fields: [
                  // aging30DaysAmount — RPG: SWFHVA / CUSTS.XWFHVA
                  { key: 'aging30DaysAmount', label: '30 Days', type: 'number' },
                  // aging60DaysAmount — RPG: SWFIVA / CUSTS.XWFIVA
                  { key: 'aging60DaysAmount', label: '60 Days', type: 'number' },
                  // aging90DaysAmount — RPG: SWFJVA / CUSTS.XWFJVA
                  { key: 'aging90DaysAmount', label: '90 Days', type: 'number' },
                  // aging120DaysAmount — RPG: SWFKVA / CUSTS.XWFKVA
                  { key: 'aging120DaysAmount', label: '120 Days', type: 'number' },
                  // aging150DaysAmount — RPG: SWFLVA / CUSTS.XWFLVA
                  { key: 'aging150DaysAmount', label: '150 Days', type: 'number' },
                  // aging180DaysAmount — RPG: SWGGVA / CUSTS.XWGGVA
                  { key: 'aging180DaysAmount', label: '180 Days', type: 'number' },
                ],
              },
            ]}
            values={formValues}
            onValueChange={handleFieldChange}
            disabled={false}  // Always edit mode on this screen
            errors={formErrors}
          />

          {/* Prospect/Customer prompt dialog placeholder (CUSFSEL) */}
          {isProspectDialogOpen && (
            <div>
              {/* Program call - CUSFSEL - multi_program_placeholder */}
              {/* This will be replaced with the CUSFSEL dialog component */}
            </div>
          )}

          {/* Date prompt placeholders — each rendered when its open state is true */}
          {isDateLoadedPromptOpen && (
            <div>
              {/* Program call - CALENDAR - multi_program_placeholder */}
              {/* Date Loaded calendar picker for SWBPD0 */}
            </div>
          )}
          {isChangeDatePromptOpen && (
            <div>
              {/* Program call - CALENDAR - multi_program_placeholder */}
              {/* Change Date calendar picker for SWBAD0 */}
            </div>
          )}
          {isLastSaleDatePromptOpen && (
            <div>
              {/* Program call - CALENDAR - multi_program_placeholder */}
              {/* Last Sale Date calendar picker for SWARDT */}
            </div>
          )}
          {isDateLastPaymentPromptOpen && (
            <div>
              {/* Program call - CALENDAR - multi_program_placeholder */}
              {/* Date Last Payment calendar picker for SWASDT */}
            </div>
          )}
          {isDateLastStatementPromptOpen && (
            <div>
              {/* Program call - CALENDAR - multi_program_placeholder */}
              {/* Date Last Statement calendar picker for SWBQDT */}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Screen2BalanceSales;
