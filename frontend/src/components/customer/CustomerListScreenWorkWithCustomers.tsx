/**
 * Legacy program: WWCUSTS
 * Display File: WCUSTSD
 */
import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  PencilSquareIcon,
  TrashIcon,
  EyeIcon,
  UserIcon,
  ClipboardDocumentListIcon,
  PlusIcon,
} from '@heroicons/react/24/outline';
import { customerApiService } from '../../api/customer/customer-api';
import type { CustomerListItemDto, CustomerPagedListDto } from '../../types/customer';
import DataGrid from '../common/DataGrid/DataGrid';
import type { DataGridAction, DataGridColumn } from '../common/DataGrid/DataGrid';
import DataPagination from '../common/DataPagination/DataPagination';
import { SearchControl } from '../common/SearchControl/SearchControl';
import { PageLayout } from '../common/PageLayout/PageLayout';
import type { PageMessage } from '../common/PageLayout/PageLayout';
import { ROUTES } from '../../routes';
import useNavigation from '../../hooks/useNavigation';

interface CustomerListScreenWorkWithCustomersProps {
  onComplete?: (result: CustomerListItemDto) => void; // dialog mode: pass selected customer back
  onCancel?: () => void;                               // dialog mode: close without selection
}

export const CustomerListScreenWorkWithCustomers: React.FC<CustomerListScreenWorkWithCustomersProps> = ({
  onComplete,
  onCancel,
}) => {
  const { navigateWithHistory } = useNavigation();
  const [searchParams, setSearchParams] = useSearchParams();

  // URL-driven search and pagination state (NEVER useState for these — must be useSearchParams)
  // page is 0-based page index (API is 0-based)
  const page = parseInt(searchParams.get('page') ?? '0', 10);
  const pageSize = parseInt(searchParams.get('pageSize') ?? '20', 10);
  // RPG field: LOCATE (ALPHANUMERIC 11, BOTH usage) — customer code prefix filter
  const searchFilter = searchParams.get('searchFilter') ?? '';

  const [data, setData] = useState<CustomerPagedListDto | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(false);
  // ZMSAGE (ALPHANUMERIC 78, OUTPUT, HIGH_INTENSITY) — status/error message shown at bottom of screen
  // HIGH_INTENSITY → displayed as bold/prominent text; use PageLayout message prop
  const [message, setMessage] = useState<PageMessage | undefined>(undefined);

  // --- data loading ---
  useEffect(() => {
    const loadCustomers = async () => {
      setIsLoading(true);
      setMessage(undefined);
      try {
        // API: customerApiService.listCustomers(page, size, sort, searchFilter)
        // page is 0-based; searchFilter mirrors LOCATE field prefix-matching behaviour
        const result = await customerApiService.listCustomers(
          page,
          pageSize,
          undefined,
          searchFilter || undefined
        );
        setData(result);
      } catch {
        setMessage({ text: 'Failed to load customer list.', type: 'error' });
      } finally {
        setIsLoading(false);
      }
    };
    loadCustomers();
  }, [page, pageSize, searchFilter]);

  // --- handlers ---

  // Triggered only on Enter or Search button click — NOT on every keystroke (SearchControl contract)
  // Mirrors legacy behaviour: LOCATE typed → SFLRRN reset → SFLWRT filters from matched position
  const handleSearch = (value: string) => {
    setSearchParams(prev => {
      const next = new URLSearchParams(prev);
      next.set('searchFilter', value);
      next.set('page', '0'); // reset to first page on new search
      return next;
    });
  };

  const handlePageChange = (newPage: number) => {
    // newPage is 0-based (DataPagination contract)
    setSearchParams(prev => {
      const next = new URLSearchParams(prev);
      next.set('page', String(newPage));
      return next;
    });
  };

  const handlePageSizeChange = (newSize: number) => {
    setSearchParams(prev => {
      const next = new URLSearchParams(prev);
      next.set('pageSize', String(newSize));
      next.set('page', '0');
      return next;
    });
  };

  const handleEdit = (row: CustomerListItemDto) => {
    // Navigates to Customer Maintenance Screen in edit mode (legacy CHGREC)
    // Route: /customer/customer-maintenance-screen-add-change-delete-display/:customerCode/:mode
    navigateWithHistory(
      ROUTES.CUSTOMER_CUSTOMER_MAINTENANCE_SCREEN_ADD_CHANGE_DELETE_DISPLAY(row.customerCode, 'edit')
    );
  };

  const handleDelete = (row: CustomerListItemDto) => {
    // Navigates to Customer Maintenance Screen in delete mode (legacy DELREC)
    navigateWithHistory(
      ROUTES.CUSTOMER_CUSTOMER_MAINTENANCE_SCREEN_ADD_CHANGE_DELETE_DISPLAY(row.customerCode, 'delete')
    );
  };

  const handleView = (row: CustomerListItemDto) => {
    // Navigates to Customer Maintenance Screen in view/display mode (legacy DSPREC)
    navigateWithHistory(
      ROUTES.CUSTOMER_CUSTOMER_MAINTENANCE_SCREEN_ADD_CHANGE_DELETE_DISPLAY(row.customerCode, 'view')
    );
  };

  const handleCustomerDetail = (row: CustomerListItemDto) => {
    // Program call - CUSTMNT1 - Calls the external Customer Detail Maintenance program passing the customer code (XWBCCD)
    navigateWithHistory(
      ROUTES.CUSTOMER_DETAIL_SCREEN_1_CUSTOMER_IDENTIFICATION(row.customerCode)
    );
  };

  const handleWorkWithOrders = (row: CustomerListItemDto) => {
    // Program call - WWCONHDR - Calls the Work with Orders program for the selected customer (XWBCCD)
    navigateWithHistory(
      ROUTES.CONTRACT_ORDER_CONTRACT_LIST(row.customerCode)
    );
  };

  const handleAdd = () => {
    if (onComplete) {
      return; // no-op in dialog/selection mode — Add is a page-mode-only action
    }
    // Navigates to Customer Maintenance Screen in add mode (legacy ADDREC via EXSR ADDREC)
    navigateWithHistory(
      ROUTES.CUSTOMER_CUSTOMER_MAINTENANCE_SCREEN_ADD_CHANGE_DELETE_DISPLAY('new', 'add')
    );
  };

  const handleBack = () => {
    if (onCancel) {
      // dialog mode: close dialog
      onCancel();
      return;
    }
    // Program call - CUSTMENU - not_applicable_placeholder: CUSTMENU is not generated in this session; no route to navigate to
  };

  // --- columns ---
  // Maps subfile record format ZZSF01 fields
  const columns: DataGridColumn<CustomerListItemDto>[] = [
    {
      // RPG field: XWBCCD (ALPHANUMERIC 11, OUTPUT) — Customer code (unique key)
      key: 'customerCode',
      label: 'Customer Code',
      className: 'font-mono text-gray-700',   // WHITE/DEFAULT: use text-gray-700 for default display text
    },
    {
      // RPG field: XWG4TX (ALPHANUMERIC 40, OUTPUT) — Customer reference/name
      key: 'name',
      label: 'Customer Reference',
      className: 'text-gray-700',             // WHITE/DEFAULT: use text-gray-700
    },
    {
      // RPG field: YWGIVA (ZONED 9, 2 decimals, OUTPUT) — Credit limit display column
      // Derived from XWGIVA (15P 2 on CUSTS.PF). Values >7 integer digits may be truncated in display.
      // Edit code 1: comma-formatted with 2 decimal places. No red/warning colour rule for this field.
      key: 'creditLimit',
      label: 'Credit Limit',
      className: 'text-right text-gray-700',  // WHITE/DEFAULT: right-aligned numeric, text-gray-700
      formatter: (value: CustomerListItemDto['creditLimit']) => {
        if (value === undefined || value === null) return '';
        return value.toLocaleString('en', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
      },
    },
    {
      // RPG field: YWARDT (NUMERIC 8/0, OUTPUT) — Last sale date
      // Stored as YYYYMMDD numeric (8-digit). API surfaces this as ISO date string (lastSaleDate: string?).
      // Edit word: '    /  /  ' → format as YYYY/MM/DD in modern UI.
      // No colour rule specified for this field; use default text-gray-700.
      key: 'lastSaleDate',
      label: 'Last Sale Date',
      className: 'text-gray-700',
      formatter: (value: CustomerListItemDto['lastSaleDate']) => {
        if (!value) return '';
        // Value from API is ISO date string yyyy-MM-dd; format for display as yyyy/MM/dd
        // Mirrors legacy EDTWRD('    /  /  ')
        const parts = value.split('-'); // ['yyyy', 'MM', 'dd']
        if (parts.length === 3) return `${parts[0]}/${parts[1]}/${parts[2]}`;
        return value;
      },
    },
  ];

  // --- row actions ---
  // Replaces DSSEL option column (options 2, 4, 5, 6, 8)
  const rowActions: DataGridAction<CustomerListItemDto>[] = [
    {
      // Legacy option 2: Change → EXSR CHGREC
      key: 'edit',
      icon: PencilSquareIcon,
      label: 'Edit',
      variant: 'edit',
      onClick: (row: CustomerListItemDto) => handleEdit(row),
    },
    {
      // Legacy option 4: Delete → EXSR DELREC
      key: 'delete',
      icon: TrashIcon,
      label: 'Delete',
      variant: 'delete',
      onClick: (row: CustomerListItemDto) => handleDelete(row),
    },
    {
      // Legacy option 5: View → EXSR DSPREC
      key: 'view',
      icon: EyeIcon,
      label: 'View',
      variant: 'view',
      onClick: (row: CustomerListItemDto) => handleView(row),
    },
    {
      // Legacy option 6: Customer Detail Maintenance → CALL 'CUSTMNT1'
      key: 'customerDetail',
      icon: UserIcon,
      label: 'Customer Detail',
      variant: 'info',
      onClick: (row: CustomerListItemDto) => handleCustomerDetail(row),
    },
    {
      // Legacy option 8: Work with Orders → EXSR ZORDER → CALL 'WWCONHDR'
      key: 'workWithOrders',
      icon: ClipboardDocumentListIcon,
      label: 'Work with Orders',
      variant: 'info',
      onClick: (row: CustomerListItemDto) => handleWorkWithOrders(row),
    },
    // Note: Legacy option 9 (Transaction History) was disabled/commented out in source.
    // It is NOT exposed in the modern UI per the screen representation.
  ];

  // --- header buttons ---
  const headerButtons = [
    {
      // F6 in legacy: Add — opens Customer Maintenance Screen in add mode
      key: 'add',
      label: 'Add',
      icon: PlusIcon,
      onClick: handleAdd,
      variant: 'primary' as const,
      actionType: 'success' as const,
    },
    {
      // F3/F12 in legacy: Back/Cancel — exits to calling menu (CUSTMENU)
      key: 'back',
      label: 'Back',
      onClick: handleBack,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
  ];

  return (
    <PageLayout
      pageTitle="Work with Customers"
      pageDetails="Lists all customers from the Purchases/Customers master file."
      headerButtons={headerButtons}
      isLoading={isLoading}
      message={message}
    >
      {/* Search/filter bar — replaces LOCATE field (RPG: LOCATE ALPHANUMERIC 11 BOTH) */}
      {/* Filters list using customer-code prefix match; cleared at start of each cycle in legacy */}
      <div className="card mb-4">
        <div className="card-body">
          <SearchControl
            label="Search by Customer Code"
            placeholder="Enter customer code prefix..."
            onSearch={handleSearch}
            initialValue={searchFilter}
            disabled={isLoading}
          />
        </div>
      </div>

      {/* Customer list — replaces subfile ZZSF01 / ZZCT01 */}
      <div className="card">
        <div className="card-body">
          <DataGrid
            data={data?.items ?? []}
            columns={columns}
            actions={rowActions}
            loading={isLoading}
            emptyMessage="No customers found."
            keyExtractor={(row: CustomerListItemDto) => row.customerCode}
          />
        </div>
      </div>

      {/* Pagination — replaces PAGEDOWN(26) / SFLEND(*MORE) paging */}
      {data && (
        <DataPagination
          currentPage={data.page}
          totalPages={data.totalPages}
          totalElements={data.totalElements}
          pageSize={data.size}
          onPageChange={handlePageChange}
          onPageSizeChange={handlePageSizeChange}
          pageSizeOptions={[10, 20, 50, 100]}
          disabled={isLoading}
          recordLabel="customers"
        />
      )}
    </PageLayout>
  );
};

export default CustomerListScreenWorkWithCustomers;
