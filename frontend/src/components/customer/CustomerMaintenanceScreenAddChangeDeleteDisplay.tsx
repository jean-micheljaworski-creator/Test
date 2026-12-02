/**
 * Legacy program: WWCUSTS
 * Display File: WCUSTSD
 */
import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { format, parseISO } from 'date-fns';
import PageLayout from '../common/PageLayout/PageLayout';
import { TextInput } from '../common/Input/TextInput/TextInput';
import { DateInput } from '../common/Input/DateInput/DateInput';
import { Form } from '../common/Form/Form';
import type { ActionButton } from '../common/GlobalActionsToolbar/GlobalActionsToolbar';
import { customerApiService } from '../../api/customer/customer-api';
import { CustomerDto } from '../../types/customer/customer-dto';
import { CustomerCreateRequestDto } from '../../types/customer/customer-create-request-dto';
import { CustomerUpdateRequestDto } from '../../types/customer/customer-update-request-dto';
import { useNavigation } from '../../hooks/useNavigation';
import { ROUTES } from '../../routes';
import ConfirmationDialog from './ConfirmationDialog';
import DialogPanel from '../common/Dialog/BaseDialog/DialogPanel';
import { SalespersonSelectionList } from '../salesperson/SalespersonSelectionList';
import CustomerGroupSelectionList from '../customergroup/CustomerGroupSelectionList';
import { ZzctlZzsflDistributorSelectionSubfileScreen } from '../distributor/ZzctlZzsflDistributorSelectionSubfileScreen';
import type { SalespersonDto } from '../../types/salesperson/salesperson-dto';
import type { CustomerGroupDto } from '../../types/customergroup/customer-group-dto';
import type { DistributorDto } from '../../types/distributor/distributor-dto';

interface CustomerMaintenanceScreenAddChangeDeleteDisplayProps {
  /** If provided → dialog/embedded mode: call instead of navigate on complete */
  onComplete?: (result: CustomerDto) => void;
  /** If provided → dialog/embedded mode: call instead of navigate on cancel */
  onCancel?: () => void;
  /** Optional pre-fill for dialog-mode usage */
  initialValues?: Partial<CustomerCreateRequestDto>;
}

interface FormValues {
  customerCode: string;            // RPG: ZWBCCD, ALPHANUMERIC 11A — editable only on Add
  name: string;                    // RPG: ZWG4TX, ALPHANUMERIC 40A — accepts lowercase
  statementAccountCode: string;    // RPG: ZWB2CD, ALPHANUMERIC 11A
  relatedAccountCode: string;      // RPG: ZWB3CD, ALPHANUMERIC 11A
  taxRegistration: string;         // RPG: ZWHITX, ALPHANUMERIC 15A
  bankNumber: string;              // RPG: ZWE0NB, PACKED 9P 0 — stored as string in form
  bankAccountNumber: string;       // RPG: ZWJUN0, PACKED 15P 0 — stored as string in form
  forexCode: string;               // RPG: ZWDVCD, ALPHANUMERIC 3A
  customerGroupCode: string;       // RPG: ZWBNCD, ALPHANUMERIC 2A — must exist in CUSGRP
  customerGroupDescription: string; // RPG: ZWKHTX, ALPHANUMERIC 40A — OUTPUT ONLY, looked up
  repCode: string;                 // RPG: ZPERSON, ALPHANUMERIC 3A — must exist in SLMEN
  salespersonName: string;         // RPG: PNAME, ALPHANUMERIC 34A — OUTPUT ONLY, looked up
  distributorCode: string;         // RPG: ZDSDCDE, ALPHANUMERIC 2A — must exist in DISTS
  distributorName: string;         // RPG: DNAME, ALPHANUMERIC 34A — OUTPUT ONLY, looked up
  creditLimit: string;             // RPG: ZWGIVA, PACKED 15P 2 — stored as string in form
  termsCode: string;               // RPG: ZWBTCD, ALPHANUMERIC 3A
  settlementDiscountCode: string;  // RPG: ZWAOCD, ALPHANUMERIC 3A
  interestCode: string;            // RPG: ZWBBCD, ALPHANUMERIC 3A
  creditGuarantee: string;         // RPG: ZWG4T0, ALPHANUMERIC 10A
  backOrderStatus: string;         // RPG: ZWC7ST, ALPHANUMERIC 1A
  languageCode: string;            // RPG: ZWDAST, ALPHANUMERIC 1A
  dateLoaded: string;              // RPG: ZWBPD0, DATE — yyyy-MM-dd string
  modifiedDate: string;            // RPG: ZWBAD0, DATE — enforced system timestamp on Change
  lastSaleDate: string;            // RPG: ZWARDT, DATE — yyyy-MM-dd string
}

const EMPTY_FORM_VALUES: FormValues = {
  customerCode: '',
  name: '',
  statementAccountCode: '',
  relatedAccountCode: '',
  taxRegistration: '',
  bankNumber: '',
  bankAccountNumber: '',
  forexCode: '',
  customerGroupCode: '',
  customerGroupDescription: '',
  repCode: '',
  salespersonName: '',
  distributorCode: '',
  distributorName: '',
  creditLimit: '',
  termsCode: '',
  settlementDiscountCode: '',
  interestCode: '',
  creditGuarantee: '',
  backOrderStatus: '',
  languageCode: '',
  dateLoaded: '',
  modifiedDate: '',
  lastSaleDate: '',
};

const dtoToFormValues = (dto: CustomerDto): FormValues => ({
  customerCode: dto.customerCode ?? '',
  name: dto.name ?? '',
  statementAccountCode: dto.statementAccountCode ?? '',
  relatedAccountCode: dto.relatedAccountCode ?? '',
  taxRegistration: dto.taxRegistration ?? '',
  bankNumber: dto.bankNumber != null ? String(dto.bankNumber) : '',
  bankAccountNumber: dto.bankAccountNumber != null ? String(dto.bankAccountNumber) : '',
  forexCode: dto.forexCode ?? '',
  customerGroupCode: dto.customerGroupCode ?? '',
  customerGroupDescription: dto.customerGroupDescription ?? '',
  repCode: dto.repCode ?? '',
  salespersonName: dto.salespersonName ?? '',
  distributorCode: dto.distributorCode ?? '',
  distributorName: dto.distributorName ?? '',
  creditLimit: dto.creditLimit != null ? String(dto.creditLimit) : '',
  termsCode: dto.termsCode ?? '',
  settlementDiscountCode: dto.settlementDiscountCode ?? '',
  interestCode: dto.interestCode ?? '',
  creditGuarantee: dto.creditGuarantee ?? '',
  backOrderStatus: dto.backOrderStatus ?? '',
  languageCode: dto.languageCode ?? '',
  dateLoaded: dto.dateLoaded ?? '',
  modifiedDate: dto.modifiedDate ?? '',
  lastSaleDate: dto.lastSaleDate ?? '',
});

const formValuesToCreateDto = (values: FormValues): CustomerCreateRequestDto => ({
  customerCode: values.customerCode,
  name: values.name,
  statementAccountCode: values.statementAccountCode || undefined,
  relatedAccountCode: values.relatedAccountCode || undefined,
  taxRegistration: values.taxRegistration || undefined,
  bankNumber: values.bankNumber ? Number(values.bankNumber) : undefined,
  bankAccountNumber: values.bankAccountNumber ? Number(values.bankAccountNumber) : undefined,
  forexCode: values.forexCode || undefined,
  customerGroupCode: values.customerGroupCode || undefined,
  repCode: values.repCode || undefined,
  distributorCode: values.distributorCode || undefined,
  termsCode: values.termsCode || undefined,
  creditLimit: values.creditLimit ? Number(values.creditLimit) : undefined,
  settlementDiscountCode: values.settlementDiscountCode || undefined,
  interestCode: values.interestCode || undefined,
  creditGuarantee: values.creditGuarantee || undefined,
  backOrderStatus: values.backOrderStatus || undefined,
  languageCode: values.languageCode || undefined,
  dateLoaded: values.dateLoaded || undefined,
  lastSaleDate: values.lastSaleDate || undefined,
});

const formValuesToUpdateDto = (values: FormValues): CustomerUpdateRequestDto => ({
  name: values.name,
  statementAccountCode: values.statementAccountCode || undefined,
  relatedAccountCode: values.relatedAccountCode || undefined,
  taxRegistration: values.taxRegistration || undefined,
  bankNumber: values.bankNumber ? Number(values.bankNumber) : undefined,
  bankAccountNumber: values.bankAccountNumber ? Number(values.bankAccountNumber) : undefined,
  forexCode: values.forexCode || undefined,
  customerGroupCode: values.customerGroupCode || undefined,
  repCode: values.repCode || undefined,
  distributorCode: values.distributorCode || undefined,
  termsCode: values.termsCode || undefined,
  creditLimit: values.creditLimit ? Number(values.creditLimit) : undefined,
  settlementDiscountCode: values.settlementDiscountCode || undefined,
  interestCode: values.interestCode || undefined,
  creditGuarantee: values.creditGuarantee || undefined,
  backOrderStatus: values.backOrderStatus || undefined,
  languageCode: values.languageCode || undefined,
  dateLoaded: values.dateLoaded || undefined,
  lastSaleDate: values.lastSaleDate || undefined,
});

export const CustomerMaintenanceScreenAddChangeDeleteDisplay: React.FC<
  CustomerMaintenanceScreenAddChangeDeleteDisplayProps
> = ({ onComplete, onCancel, initialValues }) => {
  const params = useParams<{ customerCode: string; mode: string }>();
  const { navigateWithHistory } = useNavigation();

  // Decode route parameters immediately — params from URL are URL-encoded
  const customerCode = params.customerCode ? decodeURIComponent(params.customerCode) : 'new';
  const urlMode = params.mode ? decodeURIComponent(params.mode) : 'view';

  // Derive initial mode from URL param.
  // Valid URL mode values: 'add', 'edit', 'delete', 'view'
  const initialMode: 'add' | 'edit' | 'delete' | 'view' =
    urlMode === 'add' ? 'add' :
    urlMode === 'edit' ? 'edit' :
    urlMode === 'delete' ? 'delete' :
    'view';

  // ── Core form state ──────────────────────────────────────────────────────────
  const [mode, setMode] = useState<'add' | 'edit' | 'delete' | 'view'>(initialMode);
  const [data, setData] = useState<CustomerDto | null>(null);
  const [formValues, setFormValues] = useState<FormValues>({
    ...EMPTY_FORM_VALUES,
    // Default dateLoaded to today for Add mode (RPG: ZWBPD0 = %date() before first display)
    dateLoaded: mode === 'add' ? format(new Date(), 'yyyy-MM-dd') : '',
    // Pre-fill from initialValues when provided (dialog/embedded mode, add mode only)
    ...(initialValues && mode === 'add' ? {
      customerCode: initialValues.customerCode ?? '',
      name: initialValues.name ?? '',
      statementAccountCode: initialValues.statementAccountCode ?? '',
      relatedAccountCode: initialValues.relatedAccountCode ?? '',
      taxRegistration: initialValues.taxRegistration ?? '',
      bankNumber: initialValues.bankNumber != null ? String(initialValues.bankNumber) : '',
      bankAccountNumber: initialValues.bankAccountNumber != null ? String(initialValues.bankAccountNumber) : '',
      forexCode: initialValues.forexCode ?? '',
      customerGroupCode: initialValues.customerGroupCode ?? '',
      repCode: initialValues.repCode ?? '',
      distributorCode: initialValues.distributorCode ?? '',
      termsCode: initialValues.termsCode ?? '',
      creditLimit: initialValues.creditLimit != null ? String(initialValues.creditLimit) : '',
      settlementDiscountCode: initialValues.settlementDiscountCode ?? '',
      interestCode: initialValues.interestCode ?? '',
      creditGuarantee: initialValues.creditGuarantee ?? '',
      backOrderStatus: initialValues.backOrderStatus ?? '',
      languageCode: initialValues.languageCode ?? '',
      dateLoaded: initialValues.dateLoaded ?? format(new Date(), 'yyyy-MM-dd'),
      lastSaleDate: initialValues.lastSaleDate ?? '',
    } : {}),
  });
  const [isDirty, setIsDirty] = useState<boolean>(false);
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [message, setMessage] = useState<
    { text: string; type: 'success' | 'error' | 'warning' | 'info' } | undefined
  >(undefined);

  // ── Confirmation dialog state ────────────────────────────────────────────────
  // Used to show/hide the ConfirmationDialog (ZZCNF1 recap) before committing
  const [isConfirmationOpen, setIsConfirmationOpen] = useState<boolean>(false);
  const [confirmationData, setConfirmationData] = useState<CustomerDto | null>(null);
  const [pendingMode, setPendingMode] = useState<'add' | 'change' | 'delete'>('add');

  // ── Lookup dialog states (INQUIRY programs: SLMENSEL, CUSGRSEL, DISTSSEL) ───
  // These are read-only lookup dialogs dismissed by the user (view-and-close pattern).
  const [isSlmenselDialogOpen, setIsSlmenselDialogOpen] = useState<boolean>(false);
  const [isCusgrselDialogOpen, setIsCusgrselDialogOpen] = useState<boolean>(false);
  const [isDistsselDialogOpen, setIsDistsselDialogOpen] = useState<boolean>(false);

  useEffect(() => {
    if (mode === 'add') {
      // Add mode: start with empty form; dateLoaded defaults to today
      setFormValues({
        ...EMPTY_FORM_VALUES,
        dateLoaded: format(new Date(), 'yyyy-MM-dd'),
      });
      return;
    }

    // Change / Delete / Display mode: load existing record
    const loadCustomer = async () => {
      setIsLoading(true);
      setMessage(undefined);
      try {
        const dto = await customerApiService.getCustomer(customerCode);
        setData(dto);
        setFormValues(dtoToFormValues(dto));
      } catch {
        setMessage({ text: 'Failed to load customer record.', type: 'error' });
      } finally {
        setIsLoading(false);
      }
    };

    loadCustomer();
  }, [customerCode, mode]);

  const handleFieldChange = (key: string, value: string) => {
    setFormValues(prev => ({ ...prev, [key]: value }));
    setIsDirty(true);
    // Clear field-level error when user edits the field
    if (errors[key]) {
      setErrors(prev => {
        const next = { ...prev };
        delete next[key];
        return next;
      });
    }
  };

  // F3: Back — abandon and return to list
  const handleBack = () => {
    if (onCancel) {
      onCancel();
    } else {
      navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS);
    }
  };

  // F12: Cancel — same behavior as Back (both abandon without saving per business rules)
  const handleCancel = handleBack;

  const handleOrders = () => {
    // Program call - WWCONHDR - Calls Work with Orders program for the current customer (XWBCCD)
    navigateWithHistory(ROUTES.CONTRACT_ORDER_CONTRACT_LIST(customerCode));
  };

  // SLMENSEL (INQUIRY): open salesperson selection dialog
  const handleRepLookup = () => {
    setIsSlmenselDialogOpen(true);
  };
  const handleSlmenselClose = () => {
    setIsSlmenselDialogOpen(false);
  };

  // CUSGRSEL (INQUIRY): open customer group selection dialog
  const handleCustomerGroupLookup = () => {
    setIsCusgrselDialogOpen(true);
  };
  const handleCusgrselClose = () => {
    setIsCusgrselDialogOpen(false);
  };

  // DISTSSEL (INQUIRY): open distributor selection dialog
  const handleDistributorLookup = () => {
    setIsDistsselDialogOpen(true);
  };
  const handleDistsselClose = () => {
    setIsDistsselDialogOpen(false);
  };

  // CALENDAR for dateLoaded field (RPG: ZWBPD0)
  const handleDateLoadedLookup = () => {
    // Program call - CALENDAR - not_applicable_placeholder: CALENDAR is not generated in this session; no route to navigate to
  };

  // CALENDAR for modifiedDate field (RPG: ZWBAD0 — Chg-Date)
  const handleChangeDateLookup = () => {
    // Program call - CALENDAR - not_applicable_placeholder: CALENDAR is not generated in this session; no route to navigate to
    // NOTE: Any value entered here will be discarded on Change — the backend
    // always overwrites modifiedDate with today's date at save time.
  };

  // CALENDAR for lastSaleDate field (RPG: ZWARDT)
  const handleLastSaleDateLookup = () => {
    // Program call - CALENDAR - not_applicable_placeholder: CALENDAR is not generated in this session; no route to navigate to
  };

  const handleSave = async () => {
    setErrors({});
    setMessage(undefined);
    setIsSubmitting(true);

    try {
      if (mode === 'add') {
        const dto = formValuesToCreateDto(formValues);
        const validationResult = await customerApiService.validateCustomerCreate(dto);
        if (!validationResult.valid) {
          // Map businessErrorCode to field-level error
          const fieldErrors: Record<string, string> = {};
          const errorMsg = validationResult.businessErrorMessage ?? 'Validation failed.';
          // OEM0002: customerCode blank — indicator 31
          // Y2U0003: duplicate customerCode — indicator 31
          // OEM0012: name blank — indicator 32
          // OES0374: customerGroupCode not found — indicator 33
          // OEM0023: repCode not found — indicator 34
          // OEM0018: distributorCode not found — indicator 35
          const fieldMap: Record<string, string> = {
            customerCode: 'customerCode',
            name: 'name',
            customerGroupCode: 'customerGroupCode',
            repCode: 'repCode',
            distributorCode: 'distributorCode',
          };
          const errorFieldKey = validationResult.errorField
            ? (fieldMap[validationResult.errorField] ?? 'form')
            : 'form';
          if (errorFieldKey === 'form') {
            setMessage({ text: errorMsg, type: 'error' });
          } else {
            fieldErrors[errorFieldKey] = errorMsg;
            setErrors(fieldErrors);
          }
          return;
        }
        // Validation passed — build a CustomerDto-like object from form values for the recap
        const previewDto: CustomerDto = {
          customerCode: formValues.customerCode,
          name: formValues.name,
          statementAccountCode: formValues.statementAccountCode || undefined,
          relatedAccountCode: formValues.relatedAccountCode || undefined,
          taxRegistration: formValues.taxRegistration || undefined,
          bankNumber: formValues.bankNumber ? Number(formValues.bankNumber) : undefined,
          bankAccountNumber: formValues.bankAccountNumber ? Number(formValues.bankAccountNumber) : undefined,
          forexCode: formValues.forexCode || undefined,
          customerGroupCode: formValues.customerGroupCode || undefined,
          customerGroupDescription: formValues.customerGroupDescription || undefined,
          repCode: formValues.repCode || undefined,
          salespersonName: formValues.salespersonName || undefined,
          distributorCode: formValues.distributorCode || undefined,
          distributorName: formValues.distributorName || undefined,
          creditLimit: formValues.creditLimit ? Number(formValues.creditLimit) : undefined,
          termsCode: formValues.termsCode || undefined,
          settlementDiscountCode: formValues.settlementDiscountCode || undefined,
          interestCode: formValues.interestCode || undefined,
          creditGuarantee: formValues.creditGuarantee || undefined,
          backOrderStatus: formValues.backOrderStatus || undefined,
          languageCode: formValues.languageCode || undefined,
          dateLoaded: formValues.dateLoaded || undefined,
          modifiedDate: formValues.modifiedDate || undefined,
          lastSaleDate: formValues.lastSaleDate || undefined,
        };
        setConfirmationData(previewDto);
        setPendingMode('add');
        setIsConfirmationOpen(true);

      } else if (mode === 'edit') {
        const dto = formValuesToUpdateDto(formValues);
        const validationResult = await customerApiService.validateCustomerChange(customerCode, dto);
        if (!validationResult.valid) {
          const fieldErrors: Record<string, string> = {};
          const errorMsg = validationResult.businessErrorMessage ?? 'Validation failed.';
          const fieldMap: Record<string, string> = {
            name: 'name',
            customerGroupCode: 'customerGroupCode',
            repCode: 'repCode',
            distributorCode: 'distributorCode',
          };
          const errorFieldKey = validationResult.errorField
            ? (fieldMap[validationResult.errorField] ?? 'form')
            : 'form';
          if (errorFieldKey === 'form') {
            setMessage({ text: errorMsg, type: 'error' });
          } else {
            fieldErrors[errorFieldKey] = errorMsg;
            setErrors(fieldErrors);
          }
          return;
        }
        // Validation passed — build preview DTO for confirmation recap
        const previewDto: CustomerDto = {
          customerCode,
          name: formValues.name,
          statementAccountCode: formValues.statementAccountCode || undefined,
          relatedAccountCode: formValues.relatedAccountCode || undefined,
          taxRegistration: formValues.taxRegistration || undefined,
          bankNumber: formValues.bankNumber ? Number(formValues.bankNumber) : undefined,
          bankAccountNumber: formValues.bankAccountNumber ? Number(formValues.bankAccountNumber) : undefined,
          forexCode: formValues.forexCode || undefined,
          customerGroupCode: formValues.customerGroupCode || undefined,
          customerGroupDescription: formValues.customerGroupDescription || undefined,
          repCode: formValues.repCode || undefined,
          salespersonName: formValues.salespersonName || undefined,
          distributorCode: formValues.distributorCode || undefined,
          distributorName: formValues.distributorName || undefined,
          creditLimit: formValues.creditLimit ? Number(formValues.creditLimit) : undefined,
          termsCode: formValues.termsCode || undefined,
          settlementDiscountCode: formValues.settlementDiscountCode || undefined,
          interestCode: formValues.interestCode || undefined,
          creditGuarantee: formValues.creditGuarantee || undefined,
          backOrderStatus: formValues.backOrderStatus || undefined,
          languageCode: formValues.languageCode || undefined,
          dateLoaded: formValues.dateLoaded || undefined,
          // NOTE: modifiedDate shown in recap but backend overwrites with today on save
          modifiedDate: formValues.modifiedDate || undefined,
          lastSaleDate: formValues.lastSaleDate || undefined,
        };
        setConfirmationData(previewDto);
        setPendingMode('change');
        setIsConfirmationOpen(true);
      }
    } catch {
      setMessage({ text: 'An error occurred during validation. Please try again.', type: 'error' });
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDelete = () => {
    // No validation for delete — show confirmation dialog immediately
    setConfirmationData(data);
    setPendingMode('delete');
    setIsConfirmationOpen(true);
  };

  const handleConfirm = async () => {
    setIsConfirmationOpen(false);
    setIsSubmitting(true);
    setMessage(undefined);
    try {
      if (pendingMode === 'add') {
        const dto = formValuesToCreateDto(formValues);
        const result = await customerApiService.createCustomer(dto);
        // Stay on screen after save (form mode behavior per implementation guide)
        setData(result);
        setFormValues(dtoToFormValues(result));
        setMode('view');
        setIsDirty(false);
        setMessage({ text: 'Customer added successfully.', type: 'success' });
        if (onComplete) {
          onComplete(result);
        }
      } else if (pendingMode === 'change') {
        const dto = formValuesToUpdateDto(formValues);
        const result = await customerApiService.updateCustomer(customerCode, dto);
        // modifiedDate is overwritten by backend with today's date — refresh from response
        setData(result);
        setFormValues(dtoToFormValues(result));
        setMode('view');
        setIsDirty(false);
        setMessage({ text: 'Customer updated successfully.', type: 'success' });
        if (onComplete) {
          onComplete(result);
        }
      } else if (pendingMode === 'delete') {
        await customerApiService.deleteCustomer(customerCode);
        // After delete: navigate to Customer List Screen
        if (onComplete && data) {
          onComplete(data);
        } else {
          navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS);
        }
      }
    } catch {
      setMessage({ text: 'The operation failed. Please try again.', type: 'error' });
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleConfirmationClose = () => {
    setIsConfirmationOpen(false);
    // Per legacy: Cancel at confirmation screen returns directly to Customer List
    if (onCancel) {
      onCancel();
    } else {
      navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS);
    }
  };

  const modeCaption =
    mode === 'add' ? 'ADDITION' :
    mode === 'edit' ? 'UPDATE' :
    mode === 'delete' ? 'DELETE' :
    'DISPLAY';

  const pageTitle = `Customer Maintenance — ${modeCaption}`;
  // The modeCaption is shown in reverse image in legacy (DSPATR(RI) unconditional on ACTDSP).
  // In modern UI, use a visually highlighted badge/pill (bg-gray-800 text-white font-bold px-2 py-0.5 rounded text-sm)
  // rendered inside the PageLayout pageTitle or as a prominent header label.

  const isCodeProtected = mode !== 'add';
  const areFieldsProtected = mode === 'delete' || mode === 'view';
  const showLookupButtons = mode === 'add' || mode === 'edit';

  const headerButtons: ActionButton[] = [];

  if (mode === 'add' || mode === 'edit') {
    headerButtons.push({
      key: 'cancel',
      label: 'Cancel',
      onClick: handleCancel,
      variant: 'secondary',
      actionType: 'regular',
    });
    headerButtons.push({
      key: 'save',
      label: 'Save',
      onClick: handleSave,
      variant: 'primary',
      actionType: 'success',
      disabled: !isDirty || isSubmitting,
    });
  }

  if (mode === 'delete') {
    headerButtons.push({
      key: 'cancel',
      label: 'Cancel',
      onClick: handleCancel,
      variant: 'secondary',
      actionType: 'regular',
    });
    headerButtons.push({
      key: 'delete',
      label: 'Delete',
      onClick: handleDelete,
      variant: 'primary',
      actionType: 'delete',
      disabled: isSubmitting,
    });
  }

  // F8: Orders — available in all four modes
  headerButtons.push({
    key: 'orders',
    label: 'Orders',
    onClick: handleOrders,
    variant: 'secondary',
    actionType: 'regular',
  });
  // NOTE: PageLayout provides the Back button automatically (last/rightmost position)

  return (
    <PageLayout
      pageTitle={pageTitle}
      isLoading={isLoading}
      message={message}
      headerButtons={headerButtons}
    >
      {/* Mode caption badge — shown in reverse image in legacy (DSPATR(RI) unconditional) */}
      <div className="mb-4">
        <span className="bg-gray-800 text-white font-bold px-3 py-1 rounded text-sm tracking-wide">
          {modeCaption}
        </span>
      </div>

      {/* Customer Code field — RPG: ZWBCCD, ALPHANUMERIC 11A */}
      {/* Protected in edit/delete/view; editable only in add mode */}
      {/* Shown in reverse image (error highlight) when customerCode validation fails */}
      <div className="card mb-4">
        <div className="card-body">
          <TextInput
            label="Customer No."
            value={formValues.customerCode}
            onChange={e => handleFieldChange('customerCode', e.target.value)}
            maxLength={11}
            disabled={isCodeProtected || isSubmitting}
            required={true}
            error={errors['customerCode']}
            // Visual error flag: red border/highlight when customerCode validation fails (indicator 31)
            // TextInput renders this automatically via the `error` prop
            data-testid="field-customerCode"
          />
        </div>
      </div>

      {/* Main customer data fields — all protected when mode is delete or view */}
      <Form
        sections={[
          {
            key: 'basic',
            title: 'Customer Information',
            disabled: areFieldsProtected,
            fields: [
              {
                // RPG: ZWG4TX, ALPHANUMERIC 40A, accepts lowercase (CHECK(LC))
                // Required — must not be blank. Error highlight when indicator 32 is on.
                key: 'name',
                label: 'Name',
                type: 'text',
                placeholder: '',
                required: true,
                // Note: lowercase is accepted — do NOT add text-transform:uppercase style
              },
              {
                // RPG: ZWB2CD, ALPHANUMERIC 11A
                key: 'statementAccountCode',
                label: 'Statement Account',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWB3CD, ALPHANUMERIC 11A
                key: 'relatedAccountCode',
                label: 'Related Account',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWHITX, ALPHANUMERIC 15A
                key: 'taxRegistration',
                label: 'Tax Reg',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWE0NB, PACKED 9P 0 (EDTCDE 4 — no commas, suppress leading zeros)
                // Stored as string in formValues, converted to number on submit
                key: 'bankNumber',
                label: 'Bank',
                type: 'number',
                placeholder: '',
              },
              {
                // RPG: ZWJUN0, PACKED 15P 0 (EDTCDE 3 — commas, suppress leading zeros)
                // Stored as string in formValues, converted to number on submit
                key: 'bankAccountNumber',
                label: 'Bank A/C',
                type: 'number',
                placeholder: '',
              },
              {
                // RPG: ZWDVCD, ALPHANUMERIC 3A — Forex currency code
                key: 'forexCode',
                label: 'Forex',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWGIVA, PACKED 15P 2 (EDTCDE M — commas+sign, 2 decimal places)
                // Full 15-digit precision (maintenance screen uses REFFLD XWGIVA, not truncated like subfile)
                // Stored as string in formValues, converted to number on submit
                key: 'creditLimit',
                label: 'Credit Limit',
                type: 'number',
                placeholder: '',
              },
              {
                // RPG: ZWBTCD, ALPHANUMERIC 3A — Payment terms code
                key: 'termsCode',
                label: 'Terms',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWAOCD, ALPHANUMERIC 3A — Settlement discount code
                key: 'settlementDiscountCode',
                label: 'Settlement Discount',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWBBCD, ALPHANUMERIC 3A — Interest code
                key: 'interestCode',
                label: 'Interest',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWG4T0, ALPHANUMERIC 10A — Credit guarantee reference
                key: 'creditGuarantee',
                label: 'Credit Guarantee',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWC7ST, ALPHANUMERIC 1A — Back-order flag
                key: 'backOrderStatus',
                label: 'Back-Order',
                type: 'text',
                placeholder: '',
              },
              {
                // RPG: ZWDAST, ALPHANUMERIC 1A — Language code
                key: 'languageCode',
                label: 'Language',
                type: 'text',
                placeholder: '',
              },
            ],
          },
        ]}
        values={formValues as unknown as Record<string, string>}
        onValueChange={handleFieldChange}
        disabled={areFieldsProtected}
        errors={errors}
      />

      {/*
        Lookup-enabled fields (Customer Group, Rep, Distributor) and date fields cannot be
        rendered inside the Form sections because they need inline action buttons and
        adjacent description output fields. Render them directly below, using TextInput
        with the `button` prop for lookup and read-only TextInput for descriptions.
      */}

      {/* Customer Group Code — RPG: ZWBNCD, ALPHANUMERIC 2A */}
      {/* Must exist in CUSGRP. Error highlight when indicator 33 is on (DSPATR(RI)). */}
      {/* Description (ZWKHTX) shown alongside in HIGH_INTENSITY (bold) */}
      <div className="card mb-2">
        <div className="card-body">
          <div className="grid grid-cols-2 gap-4">
            <TextInput
              label="Customer Group"
              value={formValues.customerGroupCode}
              onChange={e => handleFieldChange('customerGroupCode', e.target.value)}
              maxLength={2}
              disabled={areFieldsProtected || isSubmitting}
              error={errors['customerGroupCode']}
              // Error highlight implements indicator 33 (REVERSE_IMAGE on ZWBNCD when ind 33 is on)
              button={
                showLookupButtons
                  ? {
                      key: 'cusgrselLookup',
                      label: 'Lookup',
                      onClick: handleCustomerGroupLookup,
                    }
                  : undefined
              }
              data-testid="field-customerGroupCode"
            />
            {/* ZWKHTX — Customer group description, OUTPUT ONLY, HIGH_INTENSITY (bold) */}
            <TextInput
              label="Customer Group Description"
              value={formValues.customerGroupDescription}
              readOnly={true}
              className="font-bold text-gray-700"
              // HIGH_INTENSITY → font-bold (see HOW TO INTERPRET COLORS: WHITE/DEFAULT → text-gray-700)
              data-testid="field-customerGroupDescription"
            />
          </div>
        </div>
      </div>

      {/* Rep / Salesperson Code — RPG: ZPERSON, ALPHANUMERIC 3A */}
      {/* Must exist in SLMEN. Error highlight when indicator 34 is on (DSPATR(RI)). */}
      {/* Salesperson name (PNAME) shown alongside in HIGH_INTENSITY (bold) */}
      <div className="card mb-2">
        <div className="card-body">
          <div className="grid grid-cols-2 gap-4">
            <TextInput
              label="Rep"
              value={formValues.repCode}
              onChange={e => handleFieldChange('repCode', e.target.value)}
              maxLength={3}
              disabled={areFieldsProtected || isSubmitting}
              error={errors['repCode']}
              // Error highlight implements indicator 34 (REVERSE_IMAGE on ZPERSON when ind 34 is on)
              button={
                showLookupButtons
                  ? {
                      key: 'slmenselLookup',
                      label: 'Lookup',
                      onClick: handleRepLookup,
                    }
                  : undefined
              }
              data-testid="field-repCode"
            />
            {/* PNAME — Salesperson full name, OUTPUT ONLY, HIGH_INTENSITY (bold) */}
            <TextInput
              label="Salesperson Name"
              value={formValues.salespersonName}
              readOnly={true}
              className="font-bold text-gray-700"
              // HIGH_INTENSITY → font-bold (see HOW TO INTERPRET COLORS: WHITE/DEFAULT → text-gray-700)
              data-testid="field-salespersonName"
            />
          </div>
        </div>
      </div>

      {/* Distributor Code — RPG: ZDSDCDE, ALPHANUMERIC 2A */}
      {/* Must exist in DISTS. Error highlight when indicator 35 is on (DSPATR(RI)). */}
      {/* Distributor name (DNAME) shown alongside in HIGH_INTENSITY (bold) */}
      <div className="card mb-2">
        <div className="card-body">
          <div className="grid grid-cols-2 gap-4">
            <TextInput
              label="Distributor"
              value={formValues.distributorCode}
              onChange={e => handleFieldChange('distributorCode', e.target.value)}
              maxLength={2}
              disabled={areFieldsProtected || isSubmitting}
              error={errors['distributorCode']}
              // Error highlight implements indicator 35 (REVERSE_IMAGE on ZDSDCDE when ind 35 is on)
              button={
                showLookupButtons
                  ? {
                      key: 'distsselLookup',
                      label: 'Lookup',
                      onClick: handleDistributorLookup,
                    }
                  : undefined
              }
              data-testid="field-distributorCode"
            />
            {/* DNAME — Distributor full name (34A), OUTPUT ONLY, HIGH_INTENSITY (bold) */}
            <TextInput
              label="Distributor Name"
              value={formValues.distributorName}
              readOnly={true}
              className="font-bold text-gray-700"
              // HIGH_INTENSITY → font-bold (see HOW TO INTERPRET COLORS: WHITE/DEFAULT → text-gray-700)
              data-testid="field-distributorName"
            />
          </div>
        </div>
      </div>

      {/* Date Fields — RPG: ZWBPD0 (Date Loaded), ZWBAD0 (Chg-Date), ZWARDT (Last Sale) */}
      {/* All three are DATE type (native L). Stored as yyyy-MM-dd strings in formValues. */}
      <div className="card mb-4">
        <div className="card-body">
          <div className="grid grid-cols-3 gap-4">

            {/* Date Loaded — RPG: ZWBPD0, DATE L */}
            {/* Defaults to today on Add (set in initial state). Editable in add/edit; protected in delete/view. */}
            {/* Lookup (CALENDAR) available in add/edit modes. */}
            <DateInput
              label="Date Loaded"
              value={formValues.dateLoaded ? parseISO(formValues.dateLoaded) : null}
              onChange={date => {
                handleFieldChange('dateLoaded', date ? format(date, 'yyyy-MM-dd') : '');
              }}
              disabled={areFieldsProtected || isSubmitting}
              dateFormat="yyyy-MM-dd"
              data-testid="field-dateLoaded"
            />
            {showLookupButtons && (
              <div className="flex items-end pb-1">
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={handleDateLoadedLookup}
                  title="Open date picker for Date Loaded"
                  data-testid="lookup-dateLoaded"
                >
                  Lookup
                </button>
              </div>
            )}

            {/* Chg-Date — RPG: ZWBAD0, DATE L */}
            {/* Although editable on screen in add/edit modes, the backend ALWAYS overwrites */}
            {/* this with today's date on Change. Show as editable per legacy display, but */}
            {/* any user-entered value is discarded by backend — this is documented behavior. */}
            {/* Lookup (CALENDAR) available in add/edit modes. */}
            <DateInput
              label="Chg-Date"
              value={formValues.modifiedDate ? parseISO(formValues.modifiedDate) : null}
              onChange={date => {
                handleFieldChange('modifiedDate', date ? format(date, 'yyyy-MM-dd') : '');
              }}
              disabled={areFieldsProtected || isSubmitting}
              dateFormat="yyyy-MM-dd"
              // NOTE: On Change, backend unconditionally overwrites this with today (XWBAD0 = %date()).
              // User-entered value is silently discarded at commit time — this is per legacy business rule.
              data-testid="field-modifiedDate"
            />
            {showLookupButtons && (
              <div className="flex items-end pb-1">
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={handleChangeDateLookup}
                  title="Open date picker for Chg-Date"
                  data-testid="lookup-modifiedDate"
                >
                  Lookup
                </button>
              </div>
            )}

            {/* Last Sale — RPG: ZWARDT, DATE L */}
            {/* Editable in add/edit; protected in delete/view. */}
            {/* Lookup (CALENDAR) available in add/edit modes. */}
            <DateInput
              label="Last Sale"
              value={formValues.lastSaleDate ? parseISO(formValues.lastSaleDate) : null}
              onChange={date => {
                handleFieldChange('lastSaleDate', date ? format(date, 'yyyy-MM-dd') : '');
              }}
              disabled={areFieldsProtected || isSubmitting}
              dateFormat="yyyy-MM-dd"
              data-testid="field-lastSaleDate"
            />
            {showLookupButtons && (
              <div className="flex items-end pb-1">
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={handleLastSaleDateLookup}
                  title="Open date picker for Last Sale"
                  data-testid="lookup-lastSaleDate"
                >
                  Lookup
                </button>
              </div>
            )}

          </div>
        </div>
      </div>

      {/* ── Lookup Dialogs (INQUIRY programs: SLMENSEL, CUSGRSEL, DISTSSEL) ──────── */}

      {/* SLMENSEL — Salesperson selection (INQUIRY: view-and-close) */}
      {/* Program call - SLMENSEL - Opens salesperson selection lookup dialog for the Rep field (ZPERSON) */}
      <DialogPanel
        isOpen={isSlmenselDialogOpen}
        onClose={handleSlmenselClose}
        size="xl"
      >
        <SalespersonSelectionList
          onComplete={(selected: SalespersonDto) => {
            setFormValues(prev => ({
              ...prev,
              repCode: selected.personId,
              salespersonName: selected.fullName,
            }));
            setIsDirty(true);
            handleSlmenselClose();
          }}
          onCancel={handleSlmenselClose}
        />
      </DialogPanel>

      {/* CUSGRSEL — Customer Group selection (INQUIRY: view-and-close) */}
      {/* Program call - CUSGRSEL - Opens customer group selection lookup dialog for the Customer Group field (ZWBNCD) */}
      <DialogPanel
        isOpen={isCusgrselDialogOpen}
        onClose={handleCusgrselClose}
        size="xl"
      >
        <CustomerGroupSelectionList
          onComplete={(selected: CustomerGroupDto) => {
            setFormValues(prev => ({
              ...prev,
              customerGroupCode: selected.customerGroupCode,
              customerGroupDescription: selected.description,
            }));
            setIsDirty(true);
            handleCusgrselClose();
          }}
          onCancel={handleCusgrselClose}
        />
      </DialogPanel>

      {/* DISTSSEL — Distributor selection (INQUIRY: view-and-close) */}
      {/* Program call - DISTSSEL - Opens distributor selection lookup dialog for the Distributor field (ZDSDCDE) */}
      <DialogPanel
        isOpen={isDistsselDialogOpen}
        onClose={handleDistsselClose}
        size="xl"
      >
        <ZzctlZzsflDistributorSelectionSubfileScreen
          onComplete={(selected: DistributorDto) => {
            setFormValues(prev => ({
              ...prev,
              distributorCode: selected.distributionCode,
              distributorName: selected.description,
            }));
            setIsDirty(true);
            handleDistsselClose();
          }}
          onCancel={handleDistsselClose}
        />
      </DialogPanel>

      {/* ── Confirmation Dialog (sibling: ConfirmationDialog from this program) ─── */}
      {/* Shown after validation passes (Add/Change) or when Delete is confirmed */}
      {/* Clicking Cancel on the confirmation dialog returns DIRECTLY to Customer List */}
      <ConfirmationDialog
        isOpen={isConfirmationOpen}
        onClose={handleConfirmationClose}
        onConfirm={handleConfirm}
        data={confirmationData}
        mode={pendingMode}
      />

    </PageLayout>
  );
};

export default CustomerMaintenanceScreenAddChangeDeleteDisplay;
