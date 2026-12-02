/**
 * Legacy program: WWCONHDR
 * Display File: WCONHDRD
 */
import React, { useState } from 'react';
import type {
  ContractOrderCreateRequestDto,
  ContractOrderUpdateRequestDto,
} from '../../types/contractorder';
import { contractOrderApiService } from '../../api/contractorder/contract-order-api';
import DialogPanel from '../common/Dialog/BaseDialog/DialogPanel';
import DialogHeader from '../common/Dialog/BaseDialog/DialogHeader';
import DialogContent from '../common/Dialog/BaseDialog/DialogContent';
import DialogFooter from '../common/Dialog/BaseDialog/DialogFooter';
import GlobalActionsToolbar, { ActionButton } from '../common/GlobalActionsToolbar/GlobalActionsToolbar';

/** Action mode matching the ACTDSP RPG field valid values */
type ConfirmationMode = 'add' | 'change' | 'delete';

interface ConfirmationData {
  /** RPG: ACTDSP (8A OUTPUT) — valid values: 'ADDITION' | ' UPDATE ' | ' DELETE ' */
  actionModeDisplay: string;
  /** RPG: XWORDN (6N 0d OUTPUT) — contract number being confirmed */
  contractNumber: number;
  /** RPG: XWBCCD (11A OUTPUT) — customer number */
  customerNumber: string;
  /** Derived action mode for API dispatch; matches actionModeDisplay */
  mode: ConfirmationMode;
  /** Full create request DTO — populated by ContractEntry for Add mode */
  createRequest?: ContractOrderCreateRequestDto;
  /** Full update request DTO — populated by ContractEntry for Change mode */
  updateRequest?: ContractOrderUpdateRequestDto;
}

interface ConfirmationProps {
  /** Controls dialog visibility */
  isOpen: boolean;
  /** Called when the dialog should close (Cancel, Back, or after API success) */
  onClose: () => void;
  /** Called after a successful API operation; parent uses this to navigate to ContractList */
  onSuccess: () => void;
  /** All display data and request payloads needed for confirmation and API dispatch */
  data: ConfirmationData | null;
}

const Confirmation: React.FC<ConfirmationProps> = ({ isOpen, onClose, onSuccess, data }) => {
  const [isLoading, setIsLoading] = useState<boolean>(false);
  // RPG: ZMSAGE (132A OUTPUT, HIGH_INTENSITY COLOR_RED when IN99=ON)
  const [errorMessage, setErrorMessage] = useState<string>('');

  // Null safety guard — MUST be before any data.field access
  if (!isOpen || !data) {
    return null;
  }

  // Maps the RPG ACTDSP literal to a display label
  // Valid values per business rules: 'ADDITION', ' UPDATE ', ' DELETE '
  const actionLabel = (() => {
    const trimmed = data.actionModeDisplay.trim();
    if (trimmed === 'ADDITION') return 'Add';
    if (trimmed === 'UPDATE') return 'Change';
    if (trimmed === 'DELETE') return 'Delete';
    return trimmed;
  })();

  const handleConfirm = async (): Promise<void> => {
    setIsLoading(true);
    setErrorMessage('');
    try {
      if (data.mode === 'add') {
        // API: POST /api/v1/contractorder/contract-orders
        // On failure: message Y2U0004 shown in ZMSAGE (RPG: WRITE CONHDRR failure)
        await contractOrderApiService.createContractOrder(data.createRequest!);
      } else if (data.mode === 'change') {
        // API: PUT /api/v1/contractorder/contract-orders/{contractNumber}
        // On failure: message Y2U0007 shown in ZMSAGE (RPG: UPDATE CONHDRR failure)
        await contractOrderApiService.updateContractOrder(data.contractNumber, data.updateRequest!);
      } else if (data.mode === 'delete') {
        // API: DELETE /api/v1/contractorder/contract-orders/{contractNumber}
        // No error handling for delete failure in legacy (silent gap); modern API surfaces 422
        await contractOrderApiService.deleteContractOrder(data.contractNumber);
      }
      onSuccess();
    } catch (err: unknown) {
      if (
        err &&
        typeof err === 'object' &&
        'message' in err &&
        typeof (err as { message: unknown }).message === 'string'
      ) {
        setErrorMessage((err as { message: string }).message);
      } else {
        setErrorMessage('Operation failed. Please try again.');
      }
    } finally {
      setIsLoading(false);
    }
  };

  const handleCancel = (): void => {
    setErrorMessage('');
    onClose();
  };

  // Button order rule: [Cancel] [Confirm] — Cancel always on the left, primary action on the right
  const actions: ActionButton[] = [
    {
      key: 'cancel',
      label: 'Cancel',
      onClick: handleCancel,
      variant: 'primary',  // maps to 'regular' neutral styling in GlobalActionsToolbar
      disabled: isLoading,
    },
    {
      key: 'confirm',
      label: 'Confirm',
      onClick: handleConfirm,
      // 'danger' styling for Delete mode; 'success' for Add/Change
      variant: data.mode === 'delete' ? 'danger' : 'success',
      disabled: isLoading,
    },
  ];

  return (
    <DialogPanel isOpen={isOpen} onClose={handleCancel} size="md">
      <DialogHeader title={`Confirm ${actionLabel}`} onClose={handleCancel} />
      <DialogContent>
        {/* RPG: ZMSAGE (132A OUTPUT) — HIGH_INTENSITY + COLOR_RED when IN99=ON */}
        {errorMessage && (
          <div className="alert alert-error">
            {errorMessage}
          </div>
        )}
        <p className="confirmation-message">
          {data.mode === 'delete'
            ? `Are you sure you want to delete this contract?`
            : `Are you sure you want to ${actionLabel.toLowerCase()} this contract?`}
        </p>
        {/* RPG: ACTDSP (8A OUTPUT) */}
        <div className="details-grid">
          <div className="details-row">
            <span className="details-label">Action:</span>
            <span className="details-value">{actionLabel}</span>
          </div>
          {/* RPG: XWORDN (6N 0d OUTPUT) */}
          <div className="details-row">
            <span className="details-label">Contract Number:</span>
            <span className="details-value">{data.contractNumber}</span>
          </div>
          {/* RPG: XWBCCD (11A OUTPUT) */}
          <div className="details-row">
            <span className="details-label">Customer Number:</span>
            <span className="details-value">{data.customerNumber}</span>
          </div>
        </div>
      </DialogContent>
      <DialogFooter>
        <GlobalActionsToolbar primaryActions={actions} />
      </DialogFooter>
    </DialogPanel>
  );
};

export default Confirmation;
