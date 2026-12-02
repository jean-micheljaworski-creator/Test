/**
 * Legacy program: WWCUSTS
 * Display File: WCUSTSD
 */
import React from 'react';
import DialogPanel from '../common/Dialog/BaseDialog/DialogPanel';
import DialogHeader from '../common/Dialog/BaseDialog/DialogHeader';
import DialogContent from '../common/Dialog/BaseDialog/DialogContent';
import DialogFooter from '../common/Dialog/BaseDialog/DialogFooter';
import GlobalActionsToolbar, { ActionButton } from '../common/GlobalActionsToolbar/GlobalActionsToolbar';
import { CustomerDto } from '../../types/customer/customer-dto';

interface ConfirmationDialogProps {
  /** Controls dialog visibility */
  isOpen: boolean;
  /** Called when Cancel is clicked — no database change is made */
  onClose: () => void;
  /** Called when Confirm is clicked — parent executes the actual API call */
  onConfirm: () => void;
  /** Customer data to display read-only in the recap. May be null before data is ready. */
  data: CustomerDto | null;
  /** The operation being confirmed — drives the dialog subtitle */
  mode: 'add' | 'change' | 'delete';
}

const ConfirmationDialog: React.FC<ConfirmationDialogProps> = ({
  isOpen,
  onClose,
  onConfirm,
  data,
  mode,
}) => {
  // MANDATORY null safety guard — MUST appear before any data.* property access
  if (!isOpen || !data) {
    return null;
  }

  // Derive human-readable mode label for dialog header
  const modeLabel =
    mode === 'add' ? 'Addition' :
    mode === 'change' ? 'Change' :
    'Delete';

  // Format creditLimit (RPG: ZWGIVA, PACKED 15P 2) as decimal string for display
  const creditLimitDisplay =
    data.creditLimit != null ? data.creditLimit.toFixed(2) : '';

  // Format bankNumber (RPG: ZWE0NB, PACKED 9P 0) as integer string
  const bankNumberDisplay =
    data.bankNumber != null ? String(data.bankNumber) : '';

  // Format bankAccountNumber (RPG: ZWJUN0, PACKED 15P 0) as integer string
  const bankAccountNumberDisplay =
    data.bankAccountNumber != null ? String(data.bankAccountNumber) : '';

  // Button order: [Cancel] [Confirm] — Cancel always left, primary action always right
  const footerActions: ActionButton[] = [
    {
      key: 'cancel',
      label: 'Cancel',
      onClick: onClose,      // F3/F12: cancel entire action in one step, no DB change
      variant: 'secondary',
      actionType: 'regular',
    },
    {
      key: 'confirm',
      label: 'Confirm',
      onClick: onConfirm,    // Enter: proceed with Add/Change/Delete to database
      variant: 'primary',
      actionType: 'success',
    },
  ];

  return (
    <DialogPanel isOpen={isOpen} onClose={onClose} size="lg">
      <DialogHeader
        title={`Confirmation — ${modeLabel}`}
        onClose={onClose}
      />
      <DialogContent>
        {/*
          All fields are output-only — ZZCNF1 is a read-only recap format.
          No input fields exist on this dialog. Rendering as labelled text rows.
          Two-column grid layout using .details-grid / .details-row / .details-label / .details-value framework classes.
        */}
        <div className="details-grid grid grid-cols-2 gap-x-6 gap-y-2 py-2">
          {/* Customer code — RPG: ZWBCCD, ALPHANUMERIC 11A → CustomerDto.customerCode */}
          <div className="col-span-2 details-row">
            <span className="details-label">Customer Code</span>
            <span className="details-value" data-testid="conf-customerCode">{data.customerCode}</span>
          </div>

          {/* Customer name — RPG: ZWG4TX, ALPHANUMERIC 40A → CustomerDto.name */}
          <div className="col-span-2 details-row">
            <span className="details-label">Name</span>
            <span className="details-value" data-testid="conf-name">{data.name}</span>
          </div>

          {/* Statement account — RPG: ZWB2CD, ALPHANUMERIC 11A → CustomerDto.statementAccountCode */}
          <div className="col-span-2 details-row">
            <span className="details-label">Statement Account</span>
            <span className="details-value" data-testid="conf-statementAccountCode">{data.statementAccountCode ?? ''}</span>
          </div>

          {/* Related account — RPG: ZWB3CD, ALPHANUMERIC 11A → CustomerDto.relatedAccountCode */}
          <div className="col-span-2 details-row">
            <span className="details-label">Related Account</span>
            <span className="details-value" data-testid="conf-relatedAccountCode">{data.relatedAccountCode ?? ''}</span>
          </div>

          {/* Tax registration — RPG: ZWHITX, ALPHANUMERIC 15A → CustomerDto.taxRegistration */}
          <div className="col-span-2 details-row">
            <span className="details-label">Tax Reg</span>
            <span className="details-value" data-testid="conf-taxRegistration">{data.taxRegistration ?? ''}</span>
          </div>

          {/* Bank number — RPG: ZWE0NB, PACKED 9P 0 → CustomerDto.bankNumber */}
          <div className="details-row">
            <span className="details-label">Bank</span>
            <span className="details-value" data-testid="conf-bankNumber">{bankNumberDisplay}</span>
          </div>

          {/* Placeholder to complete bank row (bank A/C is on its own row below) */}
          <div />

          {/* Bank account number — RPG: ZWJUN0, PACKED 15P 0 → CustomerDto.bankAccountNumber */}
          <div className="details-row">
            <span className="details-label">Bank A/C</span>
            <span className="details-value" data-testid="conf-bankAccountNumber">{bankAccountNumberDisplay}</span>
          </div>

          {/* Forex code — RPG: ZWDVCD, ALPHANUMERIC 3A → CustomerDto.forexCode (same row as Bank A/C in legacy) */}
          <div className="details-row">
            <span className="details-label">Forex</span>
            <span className="details-value" data-testid="conf-forexCode">{data.forexCode ?? ''}</span>
          </div>

          {/* Customer group code — RPG: ZWBNCD, ALPHANUMERIC 2A → CustomerDto.customerGroupCode */}
          <div className="col-span-2 details-row">
            <span className="details-label">Customer Group</span>
            <span className="details-value" data-testid="conf-customerGroupCode">{data.customerGroupCode ?? ''}</span>
          </div>

          {/*
            Rep code + Salesperson name on same row:
            RPG: ZPERSON (3A) → CustomerDto.repCode
            RPG: PNAME (34A) → CustomerDto.salespersonName
          */}
          <div className="col-span-2 details-row">
            <span className="details-label">Rep</span>
            <span className="details-value" data-testid="conf-repCode">{data.repCode ?? ''}</span>
            <span className="details-value ml-4 text-gray-600" data-testid="conf-salespersonName">
              {data.salespersonName ?? ''}
            </span>
          </div>

          {/* Distributor code — RPG: ZDSDCDE, ALPHANUMERIC 2A → CustomerDto.distributorCode */}
          <div className="col-span-2 details-row">
            <span className="details-label">Distributor</span>
            <span className="details-value" data-testid="conf-distributorCode">{data.distributorCode ?? ''}</span>
          </div>

          {/* Credit limit — RPG: ZWGIVA, PACKED 15P 2 → CustomerDto.creditLimit */}
          <div className="details-row">
            <span className="details-label">Credit Limit</span>
            <span className="details-value" data-testid="conf-creditLimit">{creditLimitDisplay}</span>
          </div>

          {/* Terms code — RPG: ZWBTCD, ALPHANUMERIC 3A → CustomerDto.termsCode (same row as credit limit in legacy) */}
          <div className="details-row">
            <span className="details-label">Terms</span>
            <span className="details-value" data-testid="conf-termsCode">{data.termsCode ?? ''}</span>
          </div>

          {/* Settlement discount code — RPG: ZWAOCD, ALPHANUMERIC 3A → CustomerDto.settlementDiscountCode */}
          <div className="details-row">
            <span className="details-label">Settlement Discount</span>
            <span className="details-value" data-testid="conf-settlementDiscountCode">{data.settlementDiscountCode ?? ''}</span>
          </div>

          {/* Interest code — RPG: ZWBBCD, ALPHANUMERIC 3A → CustomerDto.interestCode (same row as settlement discount in legacy) */}
          <div className="details-row">
            <span className="details-label">Interest</span>
            <span className="details-value" data-testid="conf-interestCode">{data.interestCode ?? ''}</span>
          </div>

          {/* Credit guarantee — RPG: ZWG4T0, ALPHANUMERIC 10A → CustomerDto.creditGuarantee */}
          <div className="col-span-2 details-row">
            <span className="details-label">Credit Guarantee</span>
            <span className="details-value" data-testid="conf-creditGuarantee">{data.creditGuarantee ?? ''}</span>
          </div>

          {/* Back-order flag — RPG: ZWC7ST, ALPHANUMERIC 1A → CustomerDto.backOrderStatus */}
          <div className="details-row">
            <span className="details-label">Back-Order</span>
            <span className="details-value" data-testid="conf-backOrderStatus">{data.backOrderStatus ?? ''}</span>
          </div>

          {/* Language code — RPG: ZWDAST, ALPHANUMERIC 1A → CustomerDto.languageCode (same row as back-order in legacy) */}
          <div className="details-row">
            <span className="details-label">Language</span>
            <span className="details-value" data-testid="conf-languageCode">{data.languageCode ?? ''}</span>
          </div>

          {/* Date loaded — RPG: ZWBPD0, DATE L → CustomerDto.dateLoaded (string, yyyy-MM-dd format from API) */}
          <div className="details-row">
            <span className="details-label">Date Loaded</span>
            <span className="details-value" data-testid="conf-dateLoaded">{data.dateLoaded ?? ''}</span>
          </div>

          {/*
            Change date — RPG: ZWBAD0, DATE L → CustomerDto.modifiedDate (string, yyyy-MM-dd from API)
            IMPORTANT: For Change operations, the backend always overwrites modifiedDate with today's date
            at the moment of saving, regardless of what the user entered. The value shown here comes from the
            maintenance screen and may differ from the value ultimately stored. Per legacy business rules —
            do NOT attempt to show "today" here pre-emptively.
            Same row as Date Loaded in legacy layout.
          */}
          <div className="details-row">
            <span className="details-label">Chg-Date</span>
            <span className="details-value" data-testid="conf-modifiedDate">{data.modifiedDate ?? ''}</span>
          </div>

          {/* Last sale date — RPG: ZWARDT, DATE L → CustomerDto.lastSaleDate (string, yyyy-MM-dd from API) */}
          <div className="col-span-2 details-row">
            <span className="details-label">Last Sale</span>
            <span className="details-value" data-testid="conf-lastSaleDate">{data.lastSaleDate ?? ''}</span>
          </div>

        </div>
      </DialogContent>
      <DialogFooter>
        {/* ALL action buttons MUST use GlobalActionsToolbar — never raw button containers */}
        <GlobalActionsToolbar primaryActions={footerActions} />
      </DialogFooter>
    </DialogPanel>
  );
};

export default ConfirmationDialog;
