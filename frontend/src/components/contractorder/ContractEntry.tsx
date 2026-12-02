/**
 * Legacy program: WWCONHDR
 * Display File: WCONHDRD
 */

// CL Program call - XBCCLMSG - not_applicable_placeholder: XBCCLMSG is a CL utility that clears the program message queue; it has no callable frontend endpoint and is handled entirely by the backend service layer.
// Clears the program message queue after every screen display. Handled by the backend service layer.

// CL Program call - RTNMSGTEXT - not_applicable_placeholder: RTNMSGTEXT is a CL utility that resolves message text; the backend absorbs this and returns resolved text in ContractOrderValidateResultDto.businessErrorMessage; no callable frontend endpoint exists.
// Retrieves message text by message ID. Backend returns resolved message text in ContractOrderValidateResultDto.businessErrorMessage.

import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { useNavigation } from '../../hooks/useNavigation';
import { ROUTES } from '../../routes';
import { contractOrderApiService } from '../../api/contractorder/contract-order-api';
import type {
  ContractOrderDto,
  ContractOrderCreateRequestDto,
  ContractOrderUpdateRequestDto,
  ContractOrderValidateRequestDto,
} from '../../types/contractorder';
import { PageLayout } from '../common/PageLayout/PageLayout';
import type { PageMessage } from '../common/PageLayout/PageLayout';
import { Form } from '../common/Form/Form';
import type { FormSection } from '../common/Form/Form';
import type { ActionButton } from '../common/GlobalActionsToolbar/GlobalActionsToolbar';
import Confirmation from './Confirmation';
import DialogPanel from '../common/Dialog/BaseDialog/DialogPanel';

interface ContractEntryProps {
  onComplete?: () => void;   // If provided → dialog mode: call after successful save/delete
  onCancel?: () => void;     // If provided → dialog mode: call on Back/Cancel
}

// Internal form state — maps to all editable contract header fields
interface ContractEntryFormValues {
  contractNumber: string;    // RPG: XWORDN — 6-digit numeric, stored as string for input control
  debtorCode: string;        // RPG: XWBCCD — 11 alphanumeric
  customerReference: string; // RPG: XWCREF — 20 alphanumeric
  contractDate: string;      // RPG: XWDLDT — date in YYYY-MM-DD format
  status: string;            // RPG: XWSTAT — 2 alphanumeric
  repCode: string;           // RPG: PERSON — 3 alphanumeric
  contractValue: string;     // RPG: XWTAMT — 13 digits 2 decimals, stored as string for input
  addressLine1: string;      // RPG: XWADD1 — 40 alphanumeric
  addressLine2: string;      // RPG: XWADD2 — 40 alphanumeric
  addressLine3: string;      // RPG: XWADD3 — 40 alphanumeric
  addressLine4: string;      // RPG: XWADD4 — 40 alphanumeric
  postCode: string;          // RPG: XWPCDE — 10 alphanumeric
  country: string;           // RPG: XWCNTR — 3 alphanumeric
}

const ContractEntry: React.FC<ContractEntryProps> = ({ onComplete, onCancel }) => {
  const { customerId, contractId, mode: urlMode } = useParams<{
    customerId: string;
    contractId: string;
    mode: string;
  }>();

  // CRITICAL: Decode URL params immediately — they are percent-encoded
  const decodedCustomerId = customerId ? decodeURIComponent(customerId) : '';
  const decodedContractId = contractId ? decodeURIComponent(contractId) : '';

  // Derive typed mode — accepts: 'add', 'edit', 'view', 'delete'
  type ContractEntryMode = 'view' | 'edit' | 'add' | 'delete';
  const initialMode: ContractEntryMode =
    urlMode === 'edit' || urlMode === 'add' || urlMode === 'view' || urlMode === 'delete'
      ? (urlMode as ContractEntryMode)
      : 'view';

  const [mode, setMode] = useState<ContractEntryMode>(initialMode);

  // Loaded record — null when adding (no record exists yet)
  const [data, setData] = useState<ContractOrderDto | null>(null);

  // Loading flag — true during getContractOrder, validate, create, update, delete API calls
  const [isLoading, setIsLoading] = useState<boolean>(false);

  // Submitting flag — true while validate/save/delete API calls are in flight
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);

  // Dirty flag — true once the user has changed any field value
  const [isDirty, setIsDirty] = useState<boolean>(false);

  // Confirmation dialog visibility — shown after validation passes (add/change) or "Confirm Delete" clicked (delete)
  const [showConfirmDialog, setShowConfirmDialog] = useState<boolean>(false);

  // Pending action type — determines what the confirmation dialog will execute
  const [_pendingAction, setPendingAction] = useState<'save' | 'delete' | null>(null);

  // Business-rule error message (from validateContractOrder or API 422 responses)
  // Displayed as an error alert at the top of the form. Maps to ZMSAGE field.
  const [businessErrorMessage, setBusinessErrorMessage] = useState<string | null>(null);

  // Field-level validation error flags — true when the corresponding field has a backend error
  // Maps to indicators IN40 (contractNumber), IN41 (debtorCode), IN42 (status), IN43 (repCode)
  const [contractNumberError, setContractNumberError] = useState<boolean>(false);
  const [customerNumberError, setCustomerNumberError] = useState<boolean>(false);
  const [statusCodeError, setStatusCodeError] = useState<boolean>(false);
  const [representativeCodeError, setRepresentativeCodeError] = useState<boolean>(false);

  // Display-only resolved fields (from loaded ContractOrderDto)
  // These are never sent to the API; they are shown read-only alongside their code fields
  const [customerName, setCustomerName] = useState<string>('');           // RPG: XWG4TX
  const [statusDescription, setStatusDescription] = useState<string>(''); // RPG: XWSDSC
  const [representativeName, setRepresentativeName] = useState<string>(''); // RPG: PNAME

  // Current form values — kept in local state and passed to Form component
  const [formValues, setFormValues] = useState<ContractEntryFormValues>({
    contractNumber: '',
    debtorCode: decodedCustomerId,   // Pre-seeded from URL param (SWBCCD)
    customerReference: '',
    contractDate: '',
    status: '01',                    // Default status code for Add mode (business constant)
    repCode: '',
    contractValue: '0',
    addressLine1: '',
    addressLine2: '',
    addressLine3: '',
    addressLine4: '',
    postCode: '',
    country: '',
  });

  // Prompt dialog states — for Customer, Status, and Representative lookups
  // These prepare dialog integration for the multi-program phase
  const [isCustomerPromptOpen, setIsCustomerPromptOpen] = useState<boolean>(false);
  const [isStatusPromptOpen, setIsStatusPromptOpen] = useState<boolean>(false);
  const [isRepresentativePromptOpen, setIsRepresentativePromptOpen] = useState<boolean>(false);

  const { navigateWithHistory } = useNavigation();

  useEffect(() => {
    if (mode === 'add') {
      // Add mode: no record to load. Apply today's date default for contractDate.
      const today = new Date();
      const yyyy = today.getFullYear();
      const mm = String(today.getMonth() + 1).padStart(2, '0');
      const dd = String(today.getDate()).padStart(2, '0');
      const todayStr = `${yyyy}-${mm}-${dd}`;
      setFormValues(prev => ({
        ...prev,
        contractDate: todayStr,       // RPG: ZDATE default
        contractNumber: '',           // User must enter — cleared on Add
        debtorCode: decodedCustomerId,
        customerReference: '',
        status: '01',                 // Default status code
        repCode: '',
        contractValue: '0',
        addressLine1: '',
        addressLine2: '',
        addressLine3: '',
        addressLine4: '',
        postCode: '',
        country: '',
      }));
      return;
    }

    // view/edit/delete: load existing record by contractId
    const contractNumber = parseInt(decodedContractId, 10);
    if (!contractNumber || isNaN(contractNumber)) {
      return;
    }

    setIsLoading(true);
    contractOrderApiService.getContractOrder(contractNumber)
      .then((dto: ContractOrderDto) => {
        setData(dto);
        setCustomerName(dto.customerName ?? '');
        setStatusDescription(dto.statusDescription ?? '');
        setRepresentativeName(dto.representativeName ?? '');
        setFormValues({
          contractNumber: String(dto.contractNumber),
          debtorCode: dto.debtorCode,
          customerReference: dto.customerReference ?? '',
          contractDate: dto.contractDate ?? '',
          status: dto.status,
          repCode: dto.repCode,
          contractValue: dto.contractValue != null ? String(dto.contractValue) : '0',
          addressLine1: dto.addressLine1 ?? '',
          addressLine2: dto.addressLine2 ?? '',
          addressLine3: dto.addressLine3 ?? '',
          addressLine4: dto.addressLine4 ?? '',
          postCode: dto.postCode ?? '',
          country: dto.country ?? '',
        });
      })
      .catch(() => {
        // API 422 errors (OES0115 — record not found, Y3U9999 — locked, OEM0004 — generic)
        // are handled globally by the apiService error handler.
        // No additional handling needed here.
      })
      .finally(() => setIsLoading(false));
  }, [mode, decodedContractId, decodedCustomerId]);

  // Called by Form's onValueChange for every field edit.
  // Sets isDirty = true and clears field-level errors for the changed field.
  const handleValueChange = (key: string, value: string | number | Date | null): void => {
    const stringValue = value instanceof Date
      ? value.toISOString().slice(0, 10)   // normalize Date to YYYY-MM-DD
      : value == null ? '' : String(value);

    setFormValues(prev => ({ ...prev, [key]: stringValue }));
    setIsDirty(true);

    // Clear field-level error when user starts editing that field
    // (mirrors the indicator reset: MOVEA '0000' *IN(40))
    if (key === 'contractNumber') setContractNumberError(false);
    if (key === 'debtorCode') setCustomerNumberError(false);
    if (key === 'status') setStatusCodeError(false);
    if (key === 'repCode') setRepresentativeCodeError(false);

    // Clear the business error banner on any change
    setBusinessErrorMessage(null);
  };

  const handleValidateAndConfirm = async (): Promise<void> => {
    // Clear all prior errors before each validation run
    setBusinessErrorMessage(null);
    setContractNumberError(false);
    setCustomerNumberError(false);
    setStatusCodeError(false);
    setRepresentativeCodeError(false);

    const contractNumberInt = parseInt(formValues.contractNumber, 10);

    const validateRequest: ContractOrderValidateRequestDto = {
      contractNumber: isNaN(contractNumberInt) ? 0 : contractNumberInt,
      isAddMode: mode === 'add',         // true → duplicate check is applied
      debtorCode: formValues.debtorCode,
      status: formValues.status,
      repCode: formValues.repCode,
    };

    setIsSubmitting(true);
    try {
      const result = await contractOrderApiService.validateContractOrder(
        isNaN(contractNumberInt) ? 0 : contractNumberInt,
        validateRequest
      );

      if (!result.valid) {
        // Map business error code to the correct field-level error indicator
        // OEM0010 → contractNumber (IN40), Y2U0003 → contractNumber (IN40)
        // OEM0002 → debtorCode (IN41), OEM0019 → status (IN42), OEM0023 → repCode (IN43)
        const errorCode = result.businessErrorCode ?? '';
        if (errorCode === 'OEM0010' || errorCode === 'Y2U0003') setContractNumberError(true);
        if (errorCode === 'OEM0002') setCustomerNumberError(true);
        if (errorCode === 'OEM0019') setStatusCodeError(true);
        if (errorCode === 'OEM0023') setRepresentativeCodeError(true);
        setBusinessErrorMessage(result.businessErrorMessage ?? 'Validation failed.');
      } else {
        // Validation passed — show the Confirmation dialog (maps to ZZCNF1)
        setPendingAction('save');
        setShowConfirmDialog(true);
      }
    } catch {
      // 422 or network errors handled globally; no local handling needed
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleConfirmDeleteClicked = (): void => {
    setPendingAction('delete');
    setShowConfirmDialog(true);
  };

  // Called when Confirmation dialog successfully completes the API call.
  // Navigates back to Contract List after successful Add/Change/Delete.
  const handleConfirmSuccess = (): void => {
    setShowConfirmDialog(false);
    setPendingAction(null);
    if (onComplete) {
      onComplete();
    } else {
      navigateWithHistory(ROUTES.CONTRACT_ORDER_CONTRACT_LIST(decodedCustomerId));
    }
  };

  const handleConfirmCancel = (): void => {
    setShowConfirmDialog(false);
    setPendingAction(null);
    // Return to the entry form — do NOT navigate away
    // (matches RPG behavior: cancel on ZZCNF1 returns to ZZFT01)
  };

  const handleBack = (): void => {
    // F3 — Back: abandon current action, return to Contract List
    if (onCancel) {
      onCancel();
    } else {
      navigateWithHistory(ROUTES.CONTRACT_ORDER_CONTRACT_LIST(decodedCustomerId));
    }
  };

  const handleCancel = (): void => {
    // F12 — Cancel: abandon current action, return to Contract List
    if (onCancel) {
      onCancel();
    } else {
      navigateWithHistory(ROUTES.CONTRACT_ORDER_CONTRACT_LIST(decodedCustomerId));
    }
  };

  const handleEdit = (): void => {
    // Transition from view to edit by navigating to the edit route
    navigateWithHistory(
      ROUTES.CONTRACT_ORDER_CONTRACT_ENTRY(decodedCustomerId, decodedContractId, 'edit')
    );
  };

  // Customer Number lookup (CUSTSSEL) — F4 when cursor is on XWBCCD field
  const handleOpenCustomerPrompt = (): void => {
    setIsCustomerPromptOpen(true);
  };

  const handleCustomerPromptComplete = (selectedCustomerId: string, selectedCustomerName: string): void => {
    // Program call - CUSTSSEL - multi_program_placeholder
    // Replace selectedCustomerId and selectedCustomerName with values from CUSTSSEL dialog
    setIsCustomerPromptOpen(false);
    setFormValues(prev => ({ ...prev, debtorCode: selectedCustomerId }));
    setCustomerName(selectedCustomerName);
    setIsDirty(true);
  };

  const handleCustomerPromptCancel = (): void => {
    setIsCustomerPromptOpen(false);
  };

  // Status Code lookup (ORDSTSEL) — F4 when cursor is on XWSTAT field
  const handleOpenStatusPrompt = (): void => {
    setIsStatusPromptOpen(true);
  };

  const handleStatusPromptComplete = (selectedStatus: string, selectedStatusDesc: string): void => {
    // Program call - ORDSTSEL - multi_program_placeholder
    // Replace selectedStatus and selectedStatusDesc with values from ORDSTSEL dialog
    setIsStatusPromptOpen(false);
    setFormValues(prev => ({ ...prev, status: selectedStatus }));
    setStatusDescription(selectedStatusDesc);
    setIsDirty(true);
  };

  const handleStatusPromptCancel = (): void => {
    setIsStatusPromptOpen(false);
  };

  // Representative Code lookup (SLMENSEL) — F4 when cursor is on PERSON field
  const handleOpenRepresentativePrompt = (): void => {
    setIsRepresentativePromptOpen(true);
  };

  const handleRepresentativePromptComplete = (selectedRepCode: string, selectedRepName: string): void => {
    setIsRepresentativePromptOpen(false);
    setFormValues(prev => ({ ...prev, repCode: selectedRepCode }));
    setRepresentativeName(selectedRepName);
    setIsDirty(true);
  };

  const handleRepresentativePromptCancel = (): void => {
    setIsRepresentativePromptOpen(false);
  };

  const handleLines = (): void => {
    // Program call - WWCONDET - multi_program_placeholder
    // Calls Work with Order Details for the current contract number and customer
    // Control returns to this screen after WWCONDET completes
  };

  // Determine if Save button should be enabled:
  // isDirty must be true AND isSubmitting must be false
  const isSaveEnabled = isDirty && !isSubmitting;

  const headerButtons: ActionButton[] = (() => {
    if (mode === 'view') {
      // View mode button order (right to left): [Back] [Edit]
      // PageLayout does NOT auto-add a Back button — it must be added explicitly here.
      return [
        {
          key: 'edit',
          label: 'Edit',
          onClick: handleEdit,
          variant: 'primary',
          actionType: 'regular',
          disabled: isLoading,
        },
        {
          key: 'back',
          label: 'Back',   // F3 canonical label — must be the last (rightmost) button
          onClick: handleBack,
          variant: 'secondary',
          actionType: 'regular',
          disabled: isLoading,
        },
      ];
    }

    if (mode === 'edit') {
      // Change mode button order: [Cancel] [Save] [Back]
      // PageLayout does NOT auto-add a Back button — it must be added explicitly here.
      return [
        {
          key: 'cancel',
          label: 'Cancel',   // F12 canonical label
          onClick: handleCancel,
          variant: 'secondary',
          actionType: 'regular',
          disabled: isSubmitting,
        },
        {
          key: 'save',
          label: 'Save',
          onClick: handleValidateAndConfirm,
          variant: 'primary',
          actionType: 'success',
          disabled: !isSaveEnabled,
        },
        {
          key: 'back',
          label: 'Back',   // F3 canonical label — must be the last (rightmost) button
          onClick: handleBack,
          variant: 'secondary',
          actionType: 'regular',
          disabled: isSubmitting,
        },
      ];
    }

    if (mode === 'add') {
      // Add mode button order: [Cancel] [Save] [Back]
      // PageLayout does NOT auto-add a Back button — it must be added explicitly here.
      return [
        {
          key: 'cancel',
          label: 'Cancel',   // F12 canonical label
          onClick: handleCancel,
          variant: 'secondary',
          actionType: 'regular',
          disabled: isSubmitting,
        },
        {
          key: 'save',
          label: 'Save',
          onClick: handleValidateAndConfirm,
          variant: 'primary',
          actionType: 'success',
          disabled: !isSaveEnabled,
        },
        {
          key: 'back',
          label: 'Back',   // F3 canonical label — must be the last (rightmost) button
          onClick: handleBack,
          variant: 'secondary',
          actionType: 'regular',
          disabled: isSubmitting,
        },
      ];
    }

    if (mode === 'delete') {
      // Delete mode button order: [Confirm Delete] [Cancel] [Back]
      // PageLayout does NOT auto-add a Back button — it must be added explicitly here.
      return [
        {
          key: 'cancel',
          label: 'Cancel',         // F12 canonical label
          onClick: handleCancel,
          variant: 'secondary',
          actionType: 'regular',
          disabled: isSubmitting,
        },
        {
          key: 'confirm-delete',
          label: 'Confirm Delete', // F23 canonical label
          onClick: handleConfirmDeleteClicked,
          variant: 'danger',
          actionType: 'delete',
          disabled: isLoading || isSubmitting,
        },
        {
          key: 'back',
          label: 'Back',   // F3 canonical label — must be the last (rightmost) button
          onClick: handleBack,
          variant: 'secondary',
          actionType: 'regular',
          disabled: isLoading || isSubmitting,
        },
      ];
    }

    return [];
  })();

  // Maps the URL mode to the RPG ACTDSP display string
  // Values: 'ADDITION', ' UPDATE ', ' DISPLAY', ' DELETE '
  const getActionModeLabel = (): string => {
    switch (mode) {
      case 'add':    return 'ADDITION';
      case 'edit':   return 'UPDATE';
      case 'view':   return 'DISPLAY';
      case 'delete': return 'DELETE';
      default:       return '';
    }
  };

  // These boolean flags control the `disabled` prop of each field. They map directly to the two RPG indicators that control field protection:
  // isAllFieldsProtected = mode === 'view' || mode === 'delete' (maps to IN34=ON)
  // isContractNumberProtected = mode !== 'add' (maps to IN36=OFF — contract number enterable ONLY in Add mode)
  const isAllFieldsProtected = mode === 'view' || mode === 'delete';
  const isContractNumberProtected = mode !== 'add';

  // The Form component's `disabled` prop is set to isAllFieldsProtected.
  // contractNumber has an additional override: always disabled unless mode === 'add'.
  const formSections: FormSection[] = [
    {
      key: 'header',
      title: 'Contract Header',
      fields: [
        {
          // RPG: XWORDN — 6 digits, 0 decimals
          // Enterable ONLY in Add mode (IN36); protected in all other modes
          // Red highlighting when contractNumberError === true (IN40)
          key: 'contractNumber',
          label: 'Contract Number',
          type: 'number',
          required: true,
          disabled: isContractNumberProtected,
          placeholder: '000000',
          // Error styling: className 'text-red-600 font-bold' when contractNumberError is true
          // (HIGH_INTENSITY + COLOR_RED when IN40 is active)
          // Applied via the `error` prop of TextInput or equivalent Form field error mechanism
        },
        {
          // RPG: XWBCCD — 11 alphanumeric
          // Protected when IN34 is ON (view/delete modes)
          // Red highlighting when customerNumberError === true (IN41)
          // Has a lookup button (Prompt/F4 → CUSTSSEL)
          key: 'debtorCode',
          label: 'Customer Number',
          type: 'text',
          required: true,
          disabled: isAllFieldsProtected,
          placeholder: 'Enter customer number',
          button: {
            key: 'prompt-customer',
            label: 'Prompt',
            onClick: handleOpenCustomerPrompt,
            disabled: isAllFieldsProtected,
          },
        },
        {
          // RPG: XWG4TX — 40 alphanumeric, OUTPUT only (read-only display)
          // Always read-only — populated from API response or CUSTSSEL lookup
          key: 'customerName',
          label: 'Customer Name',
          type: 'text',
          disabled: true,       // always read-only — display-only field
          placeholder: '',
        },
        {
          // RPG: XWCREF — 20 alphanumeric
          // Protected when IN34 is ON (view/delete modes)
          key: 'customerReference',
          label: 'Customer Reference',
          type: 'text',
          required: false,
          disabled: isAllFieldsProtected,
          placeholder: 'Enter reference',
        },
        {
          // RPG: XWDLDT — Date type, YYYY-MM-DD
          // Protected when IN34 is ON (view/delete modes)
          // Defaults to today's date in Add mode (set in useEffect)
          key: 'contractDate',
          label: 'Contract Date',
          type: 'date',
          required: false,
          disabled: isAllFieldsProtected,
        },
      ],
    },
    {
      key: 'status-rep',
      title: 'Status & Representative',
      fields: [
        {
          // RPG: XWSTAT — 2 alphanumeric
          // Protected when IN34 is ON (view/delete modes)
          // Red highlighting when statusCodeError === true (IN42)
          // Has a lookup button (Prompt/F4 → ORDSTSEL)
          // Defaults to '01' in Add mode
          key: 'status',
          label: 'Status Code',
          type: 'text',
          required: true,
          disabled: isAllFieldsProtected,
          placeholder: '01',
          button: {
            key: 'prompt-status',
            label: 'Prompt',
            onClick: handleOpenStatusPrompt,
            disabled: isAllFieldsProtected,
          },
        },
        {
          // RPG: XWSDSC — 20 alphanumeric, OUTPUT only from ORDSTS
          // Always read-only — shown as '--------------------' when code is orphaned
          key: 'statusDescription',
          label: 'Status Description',
          type: 'text',
          disabled: true,       // always read-only — display-only field
          placeholder: '',
        },
        {
          // RPG: PERSON — 3 alphanumeric
          // Protected when IN34 is ON (view/delete modes)
          // Red highlighting when representativeCodeError === true (IN43)
          // Has a lookup button (Prompt/F4 → SLMENSEL)
          key: 'repCode',
          label: 'Representative Code',
          type: 'text',
          required: true,
          disabled: isAllFieldsProtected,
          placeholder: 'Rep',
          button: {
            key: 'prompt-representative',
            label: 'Prompt',
            onClick: handleOpenRepresentativePrompt,
            disabled: isAllFieldsProtected,
          },
        },
        {
          // RPG: PNAME — 34 alphanumeric, OUTPUT only from SLMEN
          // Always read-only — shown as '----...' when rep code is orphaned
          key: 'representativeName',
          label: 'Representative Name',
          type: 'text',
          disabled: true,       // always read-only — display-only field
          placeholder: '',
        },
        {
          // RPG: XWTAMT — 13 digits 2 decimals, edit code M
          // Protected when IN34 is ON (view/delete modes)
          // Defaults to 0 in Add mode
          key: 'contractValue',
          label: 'Contract Value',
          type: 'number',
          required: false,
          disabled: isAllFieldsProtected,
          placeholder: '0.00',
        },
      ],
    },
    {
      key: 'address',
      title: 'Address',
      fields: [
        {
          // RPG: XWADD1 — 40 alphanumeric
          // Protected when IN34 is ON (view/delete modes)
          key: 'addressLine1',
          label: 'Address Line 1',
          type: 'text',
          required: false,
          disabled: isAllFieldsProtected,
          placeholder: '',
        },
        {
          // RPG: XWADD2 — 40 alphanumeric
          key: 'addressLine2',
          label: 'Address Line 2',
          type: 'text',
          required: false,
          disabled: isAllFieldsProtected,
          placeholder: '',
        },
        {
          // RPG: XWADD3 — 40 alphanumeric
          key: 'addressLine3',
          label: 'Address Line 3',
          type: 'text',
          required: false,
          disabled: isAllFieldsProtected,
          placeholder: '',
        },
        {
          // RPG: XWADD4 — 40 alphanumeric
          key: 'addressLine4',
          label: 'Address Line 4',
          type: 'text',
          required: false,
          disabled: isAllFieldsProtected,
          placeholder: '',
        },
        {
          // RPG: XWPCDE — 10 alphanumeric
          key: 'postCode',
          label: 'Postal Code',
          type: 'text',
          required: false,
          disabled: isAllFieldsProtected,
          placeholder: '',
        },
        {
          // RPG: XWCNTR — 3 alphanumeric
          key: 'country',
          label: 'Country',
          type: 'text',
          required: false,
          disabled: isAllFieldsProtected,
          placeholder: '',
        },
      ],
    },
  ];

  const formErrors: Record<string, string> = {};

  // contractNumberError → IN40 (OEM0010: contract number is zero; Y2U0003: duplicate on add)
  // Color: text-red-600 + font-bold (HIGH_INTENSITY + COLOR_RED when IN40 is active)
  if (contractNumberError) {
    formErrors['contractNumber'] = businessErrorMessage ?? 'Invalid contract number';
  }

  // customerNumberError → IN41 (OEM0002: invalid customer number)
  // Color: text-red-600 + font-bold (HIGH_INTENSITY + COLOR_RED when IN41 is active)
  if (customerNumberError) {
    formErrors['debtorCode'] = businessErrorMessage ?? 'Invalid customer number';
  }

  // statusCodeError → IN42 (OEM0019: invalid status code)
  // Color: text-red-600 + font-bold (HIGH_INTENSITY + COLOR_RED when IN42 is active)
  if (statusCodeError) {
    formErrors['status'] = businessErrorMessage ?? 'Invalid status code';
  }

  // representativeCodeError → IN43 (OEM0023: invalid representative code)
  // Color: text-red-600 + font-bold (HIGH_INTENSITY + COLOR_RED when IN43 is active)
  if (representativeCodeError) {
    formErrors['repCode'] = businessErrorMessage ?? 'Invalid representative code';
  }

  const allFormValues: Record<string, string | number | Date | null> = {
    ...formValues,
    customerName,          // RPG: XWG4TX — display-only, auto-populated
    statusDescription,     // RPG: XWSDSC — display-only, auto-populated
    representativeName,    // RPG: PNAME — display-only, auto-populated
  };

  // Error alert at top of form when a business rule error is active (ZMSAGE field)
  // Color: text-red-600 (HIGH_INTENSITY + COLOR_RED when IN99 is active for ZMSAGE)
  // PageMessage type imported at top of file (Section 1.1)
  const pageMessage: PageMessage | undefined = businessErrorMessage
    ? { text: businessErrorMessage, type: 'error' }
    : undefined;

  const pageTitle = `Contract Entry — ${getActionModeLabel()}`;

  // Build ConfirmationData for the Confirmation sibling dialog
  // Maps mode to Confirmation's expected ConfirmationMode: 'edit' → 'change'
  const contractNumberInt = parseInt(formValues.contractNumber, 10);
  const confirmationData = showConfirmDialog
    ? {
        actionModeDisplay: getActionModeLabel(),
        contractNumber: isNaN(contractNumberInt) ? 0 : contractNumberInt,
        customerNumber: formValues.debtorCode,
        mode: (mode === 'add' ? 'add' : mode === 'edit' ? 'change' : 'delete') as 'add' | 'change' | 'delete',
        createRequest: mode === 'add' ? ({
          contractNumber: isNaN(contractNumberInt) ? 0 : contractNumberInt,
          debtorCode: formValues.debtorCode,
          customerReference: formValues.customerReference || undefined,
          contractDate: formValues.contractDate || undefined,
          status: formValues.status,
          repCode: formValues.repCode,
          contractValue: formValues.contractValue ? parseFloat(formValues.contractValue) : undefined,
          addressLine1: formValues.addressLine1 || undefined,
          addressLine2: formValues.addressLine2 || undefined,
          addressLine3: formValues.addressLine3 || undefined,
          addressLine4: formValues.addressLine4 || undefined,
          postCode: formValues.postCode || undefined,
          country: formValues.country || undefined,
        } as ContractOrderCreateRequestDto) : undefined,
        updateRequest: mode === 'edit' ? ({
          debtorCode: formValues.debtorCode,
          customerReference: formValues.customerReference || undefined,
          contractDate: formValues.contractDate || undefined,
          status: formValues.status,
          repCode: formValues.repCode,
          contractValue: formValues.contractValue ? parseFloat(formValues.contractValue) : undefined,
          addressLine1: formValues.addressLine1 || undefined,
          addressLine2: formValues.addressLine2 || undefined,
          addressLine3: formValues.addressLine3 || undefined,
          addressLine4: formValues.addressLine4 || undefined,
          postCode: formValues.postCode || undefined,
          country: formValues.country || undefined,
        } as ContractOrderUpdateRequestDto) : undefined,
      }
    : null;

  // Suppress unused variable warnings for state variables used indirectly
  void data;
  void setMode;
  void handleCustomerPromptComplete;
  void handleCustomerPromptCancel;
  void handleStatusPromptComplete;
  void handleStatusPromptCancel;
  void handleRepresentativePromptComplete;
  void handleRepresentativePromptCancel;

  return (
    <>
      <PageLayout
        pageTitle={pageTitle}
        pageDetails={`Contract for customer: ${decodedCustomerId}`}
        headerButtons={headerButtons}
        isLoading={isLoading || isSubmitting}
        message={pageMessage}
      >
        {/* Lines action button — rendered above form (F7) */}
        <div className="card mb-4">
          <div className="card-body flex justify-end">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={handleLines}
              disabled={mode === 'add' || isLoading}
              title="Drill into contract detail lines (F7)"
            >
              Lines
            </button>
          </div>
        </div>

        {/* Main contract header form */}
        <div className="card">
          <div className="card-body">
            <Form
              sections={formSections}
              values={allFormValues}
              onValueChange={handleValueChange}
              disabled={isAllFieldsProtected}
              errors={formErrors}
            />
          </div>
        </div>
      </PageLayout>

      {/*
        Confirmation dialog — sibling from WWCONHDR (componentName: "Confirmation")
        Displayed after validation passes (Add/Change) or after user clicks Confirm Delete (Delete)
        Maps to legacy ZZCNF1 screen
      */}
      <Confirmation
        isOpen={showConfirmDialog}
        onClose={handleConfirmCancel}
        onSuccess={handleConfirmSuccess}
        data={confirmationData}
      />

      {/*
        Representative Lookup dialog (SLMENSEL — INQUIRY program)
        componentName: SalespersonSelectionList (from docs/programs/SLMENSEL/metadata/frontendRoutes.json)
        Displayed when Prompt is clicked on the Representative Code field (F4 → PERSON)
      */}
      {isRepresentativePromptOpen && (
        <DialogPanel isOpen={isRepresentativePromptOpen} onClose={handleRepresentativePromptCancel} size="lg">
          {/* Replace with: <SalespersonSelectionList onComplete={handleRepresentativePromptComplete} onCancel={handleRepresentativePromptCancel} /> */}
          {/* SalespersonSelectionList is an INQUIRY dialog — componentName from docs/programs/SLMENSEL/metadata/frontendRoutes.json */}
          <div />
        </DialogPanel>
      )}

      {/*
        Customer Lookup dialog — placeholder for CUSTSSEL
        Displayed when Prompt is clicked on the Customer Number field (F4 → XWBCCD)
      */}
      {isCustomerPromptOpen && (
        <>
          {/* Program call - CUSTSSEL - multi_program_placeholder */}
          {/* Replace with CUSTSSEL dialog component once implemented */}
        </>
      )}

      {/*
        Status Code Lookup dialog — placeholder for ORDSTSEL
        Displayed when Prompt is clicked on the Status Code field (F4 → XWSTAT)
      */}
      {isStatusPromptOpen && (
        <>
          {/* Program call - ORDSTSEL - multi_program_placeholder */}
          {/* Replace with ORDSTSEL dialog component once implemented */}
        </>
      )}
    </>
  );
};

export { ContractEntry };
export default ContractEntry;
