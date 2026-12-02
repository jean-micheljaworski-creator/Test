/**
 * Legacy program: CUSTMNT1
 * Display File: CUSTMNT1FMCF
 */
import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { useNavigation } from '../../hooks/useNavigation';
import { ROUTES } from '../../routes';
import { customerDetailApiService } from '../../api/customerdetail/customer-detail-api';
import type {
  CustomerDetailDto,
  CustomerDetailIdentificationValidateRequestDto,
  CustomerDetailIdentificationValidateResultDto,
} from '../../types/customerdetail';
import PageLayout from '../common/PageLayout/PageLayout';
import Button from '../common/Button/Button';
import { TextInput } from '../common/Input/TextInput/TextInput';
import DialogPanel from '../common/Dialog/BaseDialog/DialogPanel';
import { SalespersonSelectionList } from '../salesperson/SalespersonSelectionList';
import { CustomerGroupSelectionList } from '../customergroup/CustomerGroupSelectionList';
import { ZzctlZzsflDistributorSelectionSubfileScreen } from '../distributor/ZzctlZzsflDistributorSelectionSubfileScreen';
import type { SalespersonDto } from '../../types/salesperson/salesperson-dto';
import type { CustomerGroupDto } from '../../types/customergroup/customer-group-dto';
import type { DistributorDto } from '../../types/distributor/distributor-dto';

interface Screen1CustomerIdentificationProps {
  onComplete?: (customerCode: string) => void; // Dialog mode: called after successful validation
  onCancel?: () => void;                        // Dialog mode: called on Back or Cancel
  initialValues?: Partial<CustomerDetailDto>;  // Pre-fill data (optional, for embedded use)
}

/** Local form state matching Screen 1 (ZZFT01) fields */
interface Screen1FormData {
  // RPG: SWBCCD  — 11A — primary key, required. Highlighted red+bold when IN31 is active.
  customerCode: string;
  // RPG: SWG4TX  — 40A — customer name, required. Highlighted red+bold when IN32 is active.
  name: string;
  // RPG: SWB2CD  — alphanumeric, no validated length from DDS — statement account code
  statementAccountCode: string;
  // RPG: SWB3CD  — alphanumeric — related account code
  relatedAccountCode: string;
  // RPG: SWHITX  — alphanumeric — tax registration number
  taxRegistration: string;
  // RPG: SWE0NB  — alphanumeric — bank transit number
  bankNumber: string;
  // RPG: SWJUN0  — alphanumeric — bank account number
  bankAccountNumber: string;
  // RPG: SWDVCD  — alphanumeric — forex code
  forexCode: string;
  // RPG: SWBNCD  — 2A — customer group code, optional. Highlighted red+bold when IN33 is active.
  customerGroupCode: string;
  // RPG: SWKHTX  — OUTPUT only, read-only display. Resolved group description.
  customerGroupDescription: string;
  // RPG: SPERSON — 3A — salesperson code, required. Highlighted red+bold when IN34 is active.
  repCode: string;
  // RPG: PNAME   — OUTPUT only, read-only display. Resolved salesperson name.
  salespersonName: string;
  // RPG: SDSDCDE — 2A — distributor code, required. Highlighted red+bold when IN35 is active.
  distributorCode: string;
  // RPG: DNAME   — OUTPUT only, read-only display. Resolved distributor name.
  distributorName: string;
}

/** Field-level error indicators mirroring RPG indicators IN31–IN35 */
interface Screen1Errors {
  customerCode: boolean;    // IN31: customerCode is blank
  name: boolean;             // IN32: name is blank
  customerGroupCode: boolean;// IN33: group code entered but not found
  repCode: boolean;          // IN34: salesperson not found
  distributorCode: boolean;  // IN35: distributor not found
}

export const Screen1CustomerIdentification: React.FC<Screen1CustomerIdentificationProps> = ({
  onComplete,
  onCancel,
  initialValues: _initialValues,
}) => {
  // Form data mirroring ZZFT01 screen fields
  const [data, setData] = useState<Screen1FormData>({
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
  });

  // Field-level error indicators (IN31–IN35)
  const [errors, setErrors] = useState<Screen1Errors>({
    customerCode: false,
    name: false,
    customerGroupCode: false,
    repCode: false,
    distributorCode: false,
  });

  // ZMSAGE: validation message shown when any rule fails (red+bold when IN99 is active)
  const [validationMessage, setValidationMessage] = useState<string>('');

  // isLoading: tracks the initial data fetch
  const [isLoading, setIsLoading] = useState<boolean>(true);

  // isSubmitting: tracks the validate API call in progress
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);

  // isDirty: tracks whether the form has been modified since load
  const [_isDirty, setIsDirty] = useState<boolean>(false);

  // Dialog state for Salesperson Lookup (SLMENSEL — inquiry dialog)
  const [isSlmenselDialogOpen, setIsSlmenselDialogOpen] = useState<boolean>(false);

  // Dialog state for Customer Group Lookup (CUSGRSEL — inquiry dialog)
  const [isCusgrselDialogOpen, setIsCusgrselDialogOpen] = useState<boolean>(false);

  // Dialog state for Distributor Lookup (DISTSSEL — inquiry dialog)
  const [isDistsselDialogOpen, setIsDistsselDialogOpen] = useState<boolean>(false);

  const params = useParams<{ customerCode: string }>();
  // CRITICAL: Decode immediately — URL params are encoded
  const customerCode = params.customerCode ? decodeURIComponent(params.customerCode) : '';

  const { navigateWithHistory } = useNavigation();

  useEffect(() => {
    if (!customerCode) return;

    setIsLoading(true);

    customerDetailApiService
      .getCustomer(customerCode)
      .then((dto: CustomerDetailDto) => {
        setData({
          customerCode: dto.customerCode ?? '',
          name: dto.name ?? '',
          statementAccountCode: dto.statementAccountCode ?? '',
          relatedAccountCode: dto.relatedAccountCode ?? '',
          taxRegistration: dto.taxRegistration ?? '',
          // bankNumber is numeric in DTO (number | undefined); coerce to string for form field
          bankNumber: dto.bankNumber !== undefined ? String(dto.bankNumber) : '',
          // bankAccountNumber is numeric in DTO (number | undefined); coerce to string for form field
          bankAccountNumber: dto.bankAccountNumber !== undefined ? String(dto.bankAccountNumber) : '',
          forexCode: dto.forexCode ?? '',
          customerGroupCode: dto.customerGroupCode ?? '',
          customerGroupDescription: dto.customerGroupDescription ?? '',
          repCode: dto.repCode ?? '',
          salespersonName: dto.salespersonName ?? '',
          distributorCode: dto.distributorCode ?? '',
          distributorName: dto.distributorName ?? '',
        });
        setIsDirty(false);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [customerCode]);

  const handleFieldChange = (field: keyof Screen1FormData, value: string) => {
    setData(prev => ({ ...prev, [field]: value }));
    setIsDirty(true);
    // Clear the field-specific error indicator when the operator edits the field
    if (field === 'customerCode') setErrors(prev => ({ ...prev, customerCode: false }));
    if (field === 'name') setErrors(prev => ({ ...prev, name: false }));
    if (field === 'customerGroupCode') setErrors(prev => ({ ...prev, customerGroupCode: false }));
    if (field === 'repCode') setErrors(prev => ({ ...prev, repCode: false }));
    if (field === 'distributorCode') setErrors(prev => ({ ...prev, distributorCode: false }));
  };

  const handleSubmit = async () => {
    // Clear error state before each validation pass (mirrors start of VALID1)
    setErrors({ customerCode: false, name: false, customerGroupCode: false, repCode: false, distributorCode: false });
    setValidationMessage('');

    // Client-side required check for customerCode (IN31 pattern)
    if (!data.customerCode.trim()) {
      setErrors(prev => ({ ...prev, customerCode: true }));
      setValidationMessage('Customer code is required.');
      return;
    }

    // Client-side required check for name (IN32 pattern)
    if (!data.name.trim()) {
      setErrors(prev => ({ ...prev, name: true }));
      setValidationMessage('Customer name is required.');
      return;
    }

    setIsSubmitting(true);

    const request: CustomerDetailIdentificationValidateRequestDto = {
      name: data.name,
      customerGroupCode: data.customerGroupCode || undefined,
      repCode: data.repCode,
      distributorCode: data.distributorCode,
    };

    customerDetailApiService
      .validateCustomerIdentification(customerCode, request)
      .then((result: CustomerDetailIdentificationValidateResultDto) => {
        if (!result.valid) {
          // Map businessErrorCode to field-level indicator
          const code = result.businessErrorCode ?? '';
          const newErrors: Screen1Errors = { customerCode: false, name: false, customerGroupCode: false, repCode: false, distributorCode: false };

          if (code === 'OEM0002') newErrors.customerCode = true;        // IN31
          if (code === 'OEM0012') newErrors.name = true;                 // IN32
          if (code === 'OES0374') newErrors.customerGroupCode = true;   // IN33
          if (code === 'OEM0023') newErrors.repCode = true;             // IN34
          if (code === 'OEM0018') newErrors.distributorCode = true;     // IN35

          setErrors(newErrors);
          setValidationMessage(result.businessErrorMessage ?? '');

          // Update resolved descriptions from the validation result (even on failure, backend may return partial resolutions)
          setData(prev => ({
            ...prev,
            customerGroupDescription: result.customerGroupDescription ?? prev.customerGroupDescription,
            salespersonName: result.salespersonName ?? prev.salespersonName,
            distributorName: result.distributorName ?? prev.distributorName,
          }));
          return;
        }

        // Validation passed — update resolved descriptions, then navigate to Screen 2
        setData(prev => ({
          ...prev,
          customerGroupDescription: result.customerGroupDescription ?? prev.customerGroupDescription,
          salespersonName: result.salespersonName ?? prev.salespersonName,
          distributorName: result.distributorName ?? prev.distributorName,
        }));

        if (onComplete) {
          // Dialog mode: hand the customerCode to the parent
          onComplete(customerCode);
        } else {
          // Page mode: advance to Screen 2 (Balance / Sales)
          navigateWithHistory(ROUTES.CUSTOMER_DETAIL_SCREEN_2_BALANCE_SALES(customerCode));
        }
      })
      .finally(() => {
        setIsSubmitting(false);
      });
  };

  const handleBack = () => {
    if (onCancel) {
      // Dialog mode: notify parent to close
      onCancel();
    } else {
      // Page mode: return to Work with Customers (WWCUSTS)
      // Program call - WWCUSTS - Returns to the Work with Customers program that invoked CUSTMNT1. No save occurs.
      navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS);
    }
  };

  const handleCancel = () => {
    // F12 Cancel has identical effect to F3 Back on Screen 1: end without saving, return to WWCUSTS
    handleBack();
  };

  // Salesperson lookup (SLMENSEL — inquiry dialog)
  const handleOpenSalespersonLookup = () => {
    setIsSlmenselDialogOpen(true);
  };

  const handleSalespersonSelected = (selectedCode: string, selectedName: string) => {
    // Program call - SLMENSEL - SLMENSEL returns the selected salesperson code and name back to this screen.
    setData(prev => ({ ...prev, repCode: selectedCode, salespersonName: selectedName }));
    setErrors(prev => ({ ...prev, repCode: false }));
    setIsDirty(true);
    setIsSlmenselDialogOpen(false);
  };

  const handleSalespersonLookupClose = () => {
    setIsSlmenselDialogOpen(false);
  };

  // Customer Group lookup (CUSGRSEL — inquiry dialog)
  const handleOpenCustomerGroupLookup = () => {
    setIsCusgrselDialogOpen(true);
  };

  const handleCustomerGroupSelected = (selectedCode: string, selectedDescription: string) => {
    // Program call - CUSGRSEL - CUSGRSEL returns the selected customer group code and description back to this screen.
    setData(prev => ({ ...prev, customerGroupCode: selectedCode, customerGroupDescription: selectedDescription }));
    setErrors(prev => ({ ...prev, customerGroupCode: false }));
    setIsDirty(true);
    setIsCusgrselDialogOpen(false);
  };

  const handleCustomerGroupLookupClose = () => {
    setIsCusgrselDialogOpen(false);
  };

  // Distributor lookup (DISTSSEL — inquiry dialog)
  const handleOpenDistributorLookup = () => {
    setIsDistsselDialogOpen(true);
  };

  const handleDistributorSelected = (selectedCode: string, selectedName: string) => {
    // Program call - DISTSSEL - DISTSSEL returns the selected distributor code and name back to this screen.
    setData(prev => ({ ...prev, distributorCode: selectedCode, distributorName: selectedName }));
    setErrors(prev => ({ ...prev, distributorCode: false }));
    setIsDirty(true);
    setIsDistsselDialogOpen(false);
  };

  const handleDistributorLookupClose = () => {
    setIsDistsselDialogOpen(false);
  };

  const headerButtons = [
    {
      key: 'cancel',
      label: 'Cancel',
      onClick: handleCancel,
      buttonStyling: 'outlined' as const,
      actionType: 'regular' as const,
      // F12: cancel and end program without saving any changes and without displaying Screen 2
    },
    {
      key: 'next',
      label: 'Next',
      onClick: handleSubmit,
      buttonStyling: 'full' as const,
      actionType: 'success' as const,
      disabled: isSubmitting,
      // Enter: validate Screen 1 fields and advance to Screen 2 when all rules pass
    },
    {
      key: 'back',
      label: 'Back',
      onClick: handleBack,
      buttonStyling: 'outlined' as const,
      actionType: 'regular' as const,
      // F3: cancel and end program without saving any changes and without displaying Screen 2 (always last)
    },
  ];

  return (
    <PageLayout
      pageTitle="Customer Identification"
      message={validationMessage ? { type: 'error', text: validationMessage } : undefined}
      headerButtons={headerButtons}
      isLoading={isLoading}
    >
      {isLoading ? (
        <div className="card">
          <p>Loading...</p>
        </div>
      ) : (
        <>
          {/* === Section: Core Identification === */}
          <div className="card">
            <div className="card-header">
              <h2 className="card-title">Customer Identification</h2>
            </div>
            <div className="card-body">

              {/* SWBCCD — 11A — Customer Code — required — IN31 → red+bold on error */}
              <TextInput
                id="customerCode"
                label="Customer Code"
                value={data.customerCode}
                onChange={e => handleFieldChange('customerCode', e.target.value)}
                maxLength={11}
                required
                error={errors.customerCode ? 'Customer code is required.' : undefined}
                // COLOR_RED + HIGH_INTENSITY when IN31 is active
                className={errors.customerCode ? 'text-red-600 font-bold' : undefined}
              />

              {/* SWG4TX — 40A — Customer Name — required — IN32 → red+bold on error */}
              <TextInput
                id="name"
                label="Customer Name"
                value={data.name}
                onChange={e => handleFieldChange('name', e.target.value)}
                maxLength={40}
                required
                error={errors.name ? 'Customer name is required.' : undefined}
                // COLOR_RED + HIGH_INTENSITY when IN32 is active
                className={errors.name ? 'text-red-600 font-bold' : undefined}
              />

              {/* SWB2CD — Statement Account Code — no DDS length constraint, no business validation */}
              <TextInput
                id="statementAccountCode"
                label="Statement Account Code"
                value={data.statementAccountCode}
                onChange={e => handleFieldChange('statementAccountCode', e.target.value)}
              />

              {/* SWB3CD — Related Account Code — no DDS length constraint, no business validation */}
              <TextInput
                id="relatedAccountCode"
                label="Related Account Code"
                value={data.relatedAccountCode}
                onChange={e => handleFieldChange('relatedAccountCode', e.target.value)}
              />

              {/* SWHITX — Tax Registration Number — no DDS length constraint, no business validation */}
              <TextInput
                id="taxRegistration"
                label="Tax Registration Number"
                value={data.taxRegistration}
                onChange={e => handleFieldChange('taxRegistration', e.target.value)}
              />

              {/* SWE0NB — Bank Transit Number — stored as string; DTO type is number|undefined but form edits as string */}
              <TextInput
                id="bankNumber"
                label="Bank Transit Number"
                value={data.bankNumber}
                onChange={e => handleFieldChange('bankNumber', e.target.value)}
              />

              {/* SWJUN0 — Bank Account Number — stored as string; DTO type is number|undefined but form edits as string */}
              <TextInput
                id="bankAccountNumber"
                label="Bank Account Number"
                value={data.bankAccountNumber}
                onChange={e => handleFieldChange('bankAccountNumber', e.target.value)}
              />

              {/* SWDVCD — Foreign Exchange Code — no business validation */}
              <TextInput
                id="forexCode"
                label="Foreign Exchange Code"
                value={data.forexCode}
                onChange={e => handleFieldChange('forexCode', e.target.value)}
              />
            </div>
          </div>

          {/* === Section: Group / Salesperson / Distributor === */}
          <div className="card mt-4">
            <div className="card-header">
              <h2 className="card-title">Assignments</h2>
            </div>
            <div className="card-body">

              {/* SWBNCD — 2A — Customer Group Code — optional; if non-blank must exist in CUSGRP — IN33 → red+bold */}
              <div className="flex items-end gap-2">
                <TextInput
                  id="customerGroupCode"
                  label="Customer Group Code"
                  value={data.customerGroupCode}
                  onChange={e => handleFieldChange('customerGroupCode', e.target.value)}
                  maxLength={2}
                  error={errors.customerGroupCode ? 'Customer group code does not exist in the customer group reference.' : undefined}
                  // COLOR_RED + HIGH_INTENSITY when IN33 is active
                  className={errors.customerGroupCode ? 'text-red-600 font-bold' : undefined}
                />
                {/* F4 Lookup button for customer group — opens CUSGRSEL dialog */}
                <Button
                  variant="outlined"
                  action="regular"
                  onClick={handleOpenCustomerGroupLookup}
                  title="Lookup customer group (F4)"
                  type="button"
                >
                  Lookup
                </Button>
              </div>

              {/* SWKHTX — OUTPUT only — Customer Group Description — PROTECTED (disabled) */}
              <TextInput
                id="customerGroupDescription"
                label="Customer Group Description"
                value={data.customerGroupDescription}
                disabled={true}
                // PROTECTED: always read-only, no conditional; defaultColor = GREEN → use text-gray-700 (normal display)
                className="text-gray-700"
                onChange={() => { /* read-only */ }}
              />

              {/* SPERSON — 3A — Salesperson Code — must exist in SLMEN — IN34 → red+bold */}
              <div className="flex items-end gap-2">
                <TextInput
                  id="repCode"
                  label="Salesperson Code"
                  value={data.repCode}
                  onChange={e => handleFieldChange('repCode', e.target.value)}
                  maxLength={3}
                  error={errors.repCode ? 'Salesperson code does not exist in the salesperson reference.' : undefined}
                  // COLOR_RED + HIGH_INTENSITY when IN34 is active
                  className={errors.repCode ? 'text-red-600 font-bold' : undefined}
                />
                {/* F4 Lookup button for salesperson — opens SLMENSEL dialog */}
                <Button
                  variant="outlined"
                  action="regular"
                  onClick={handleOpenSalespersonLookup}
                  title="Lookup salesperson (F4)"
                  type="button"
                >
                  Lookup
                </Button>
              </div>

              {/* PNAME — OUTPUT only — Salesperson Name — PROTECTED (disabled) */}
              <TextInput
                id="salespersonName"
                label="Salesperson Name"
                value={data.salespersonName}
                disabled={true}
                // PROTECTED: always read-only; defaultColor = GREEN → use text-gray-700
                className="text-gray-700"
                onChange={() => { /* read-only */ }}
              />

              {/* SDSDCDE — 2A — Distributor Code — must exist in DISTS — IN35 → red+bold */}
              <div className="flex items-end gap-2">
                <TextInput
                  id="distributorCode"
                  label="Distributor Code"
                  value={data.distributorCode}
                  onChange={e => handleFieldChange('distributorCode', e.target.value)}
                  maxLength={2}
                  error={errors.distributorCode ? 'Distributor code does not exist in the distributor reference.' : undefined}
                  // COLOR_RED + HIGH_INTENSITY when IN35 is active
                  className={errors.distributorCode ? 'text-red-600 font-bold' : undefined}
                />
                {/* F4 Lookup button for distributor — opens DISTSSEL dialog */}
                <Button
                  variant="outlined"
                  action="regular"
                  onClick={handleOpenDistributorLookup}
                  title="Lookup distributor (F4)"
                  type="button"
                >
                  Lookup
                </Button>
              </div>

              {/* DNAME — OUTPUT only — Distributor Name — PROTECTED (disabled) */}
              <TextInput
                id="distributorName"
                label="Distributor Name"
                value={data.distributorName}
                disabled={true}
                // PROTECTED: always read-only; defaultColor = GREEN → use text-gray-700
                className="text-gray-700"
                onChange={() => { /* read-only */ }}
              />
            </div>
          </div>

          {/* ZMSAGE — Validation message area — COLOR_RED + HIGH_INTENSITY when IN99 (validationMessage non-empty) */}
          {validationMessage && (
            <div className="mt-4">
              <p className="text-red-600 font-bold" role="alert">{validationMessage}</p>
            </div>
          )}

          {/* ================================================================
              DIALOG PLACEHOLDERS
              These dialog slots will be wired when the respective programs
              are integrated in the multi-program phase.
              ================================================================ */}

          {/* Salesperson Lookup Dialog — SLMENSEL inquiry dialog */}
          <DialogPanel
            isOpen={isSlmenselDialogOpen}
            onClose={handleSalespersonLookupClose}
            size="xl"
          >
            <SalespersonSelectionList
              onComplete={(result: SalespersonDto) => handleSalespersonSelected(result.personId, result.fullName)}
              onCancel={handleSalespersonLookupClose}
            />
          </DialogPanel>

          {/* Customer Group Lookup Dialog — CUSGRSEL inquiry dialog */}
          <DialogPanel
            isOpen={isCusgrselDialogOpen}
            onClose={handleCustomerGroupLookupClose}
            size="xl"
          >
            <CustomerGroupSelectionList
              onComplete={(result: CustomerGroupDto) => handleCustomerGroupSelected(result.customerGroupCode, result.description)}
              onCancel={handleCustomerGroupLookupClose}
            />
          </DialogPanel>

          {/* Distributor Lookup Dialog — DISTSSEL inquiry dialog */}
          <DialogPanel
            isOpen={isDistsselDialogOpen}
            onClose={handleDistributorLookupClose}
            size="xl"
          >
            <ZzctlZzsflDistributorSelectionSubfileScreen
              onComplete={(result: DistributorDto) => handleDistributorSelected(result.distributionCode, result.description)}
              onCancel={handleDistributorLookupClose}
            />
          </DialogPanel>
        </>
      )}
    </PageLayout>
  );
};

export default Screen1CustomerIdentification;
