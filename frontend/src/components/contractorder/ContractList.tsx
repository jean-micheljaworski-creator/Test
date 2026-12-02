/**
 * Legacy program: WWCONHDR
 * Display File: WCONHDRD
 */
import React, { useEffect, useCallback } from 'react';
import { useParams, useSearchParams } from 'react-router-dom';
import { PlusIcon, PencilIcon, TrashIcon, EyeIcon, ListBulletIcon } from '@heroicons/react/24/outline';
import { contractOrderApiService } from '../../api/contractorder/contract-order-api';
import type { ContractOrderPagedListDto, ContractOrderListItemDto } from '../../types/contractorder';
import { PageLayout } from '../common/PageLayout/PageLayout';
import DataGrid from '../common/DataGrid/DataGrid';
import type { DataGridColumn, DataGridAction } from '../common/DataGrid/DataGrid';
import DataPagination from '../common/DataPagination/DataPagination';
import FilterControls from '../common/FilterControls/FilterControls';
import type { ActionButton } from '../common/GlobalActionsToolbar/GlobalActionsToolbar';
import { ROUTES } from '../../routes';
import { useNavigation } from '../../hooks/useNavigation';
import { formatDate, formatAmount, formatDefault } from '../../utils/formatters';

// ContractList — standalone listing component (no dialog callback props).
// Canonical componentName from docs/programs/WWCONHDR/metadata/frontendRoutes.json.
export const ContractList: React.FC = () => {
  // --- Route params ---
  const params = useParams<{ customerId: string }>();
  // CRITICAL: Decode immediately — params from URL are percent-encoded.
  // RPG: XWBCCD / SWBCCD — customer/debtor number, 11 chars (entry parameter)
  const customerId = params.customerId ? decodeURIComponent(params.customerId) : '';

  // --- URL search params (pagination + search state — NOT useState) ---
  const [searchParams, setSearchParams] = useSearchParams();
  // RPG: LOCATE field — numeric 6-digit contract-number search / prefix filter
  const contractNumberSearchRaw = searchParams.get('search') ?? '';
  // API uses 0-based page index
  const page = parseInt(searchParams.get('page') ?? '0', 10);
  const pageSize = parseInt(searchParams.get('pageSize') ?? '20', 10);

  // --- Component state ---
  // RPG: subfile rows (ZZSF01) + header rep name (SNAME from ContractOrderPagedListDto)
  const [pagedList, setPagedList] = React.useState<ContractOrderPagedListDto | null>(null);
  const [isLoading, setIsLoading] = React.useState<boolean>(false);
  // RPG: ZMSAGE (132 chars) — message area shown with HIGH_INTENSITY when *IN99 active
  // HIGH_INTENSITY → type='error' for prominent display
  const [message, setMessage] = React.useState<
    { text: string; type: 'success' | 'error' | 'warning' | 'info' } | undefined
  >(undefined);

  const { navigateWithHistory } = useNavigation();

  // --- Data loading (RPG: EXSR SFLWRT) ---
  const loadContracts = useCallback(async () => {
    if (!customerId) return;
    setIsLoading(true);
    setMessage(undefined);
    try {
      const contractNumberSearch =
        contractNumberSearchRaw !== '' && !isNaN(Number(contractNumberSearchRaw))
          ? Number(contractNumberSearchRaw)
          : undefined;
      const result = await contractOrderApiService.listContractOrders(
        customerId,
        page,
        pageSize,
        undefined,
        contractNumberSearch
      );
      setPagedList(result);
    } catch (err: unknown) {
      const errorMessage =
        err instanceof Error ? err.message : 'Failed to load contracts.';
      // RPG: ZMSAGE with HIGH_INTENSITY (*IN99 active) → type='error'
      setMessage({ text: errorMessage, type: 'error' });
    } finally {
      setIsLoading(false);
    }
  }, [customerId, page, pageSize, contractNumberSearchRaw]);

  useEffect(() => {
    loadContracts();
  }, [loadContracts]);

  // --- Search handler (RPG: LOCATE field — prefix-match filter) ---
  const handleSearch = (key: string, value: string) => {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      if (value) {
        next.set(key, value);
      } else {
        next.delete(key);
      }
      next.set('page', '0');
      return next;
    });
  };

  const handleApplyFilter = (filters: Record<string, string>) => {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      if (filters.search) {
        next.set('search', filters.search);
      } else {
        next.delete('search');
      }
      next.set('page', '0');
      return next;
    });
  };

  const handleClearFilter = () => {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      next.delete('search');
      next.set('page', '0');
      return next;
    });
  };

  // --- Pagination handlers (RPG: SHWREC / SFLRRN replaced by DataPagination) ---
  const handlePageChange = (newPage: number) => {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      next.set('page', String(newPage));
      return next;
    });
  };

  const handlePageSizeChange = (newSize: number) => {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      next.set('pageSize', String(newSize));
      next.set('page', '0');
      return next;
    });
  };

  // --- Row action handlers ---
  // RPG: DSSEL='2' → CHGREC — Change selected contract header
  const handleChange = (item: ContractOrderListItemDto) => {
    navigateWithHistory(
      ROUTES.CONTRACT_ORDER_CONTRACT_ENTRY(customerId, String(item.contractNumber), 'edit')
    );
  };

  // RPG: DSSEL='4' → DELREC — Delete selected contract header
  const handleDelete = (item: ContractOrderListItemDto) => {
    navigateWithHistory(
      ROUTES.CONTRACT_ORDER_CONTRACT_ENTRY(customerId, String(item.contractNumber), 'delete')
    );
  };

  // RPG: DSSEL='5' → DSPREC — Display selected contract header read-only
  const handleDisplay = (item: ContractOrderListItemDto) => {
    navigateWithHistory(
      ROUTES.CONTRACT_ORDER_CONTRACT_ENTRY(customerId, String(item.contractNumber), 'view')
    );
  };

  // RPG: DSSEL='7' → ZLINES — Work with Order Lines via WWCONDET
  const handleLines = (_item: ContractOrderListItemDto) => {
    // Program call - WWCONDET - multi_program_placeholder
    // Navigate to Work with Order Details for the selected contract.
  };

  // --- Global action handlers ---
  // RPG: *IN06 / F6 — Add Contract → ADDREC
  const handleAddContract = () => {
    navigateWithHistory(
      ROUTES.CONTRACT_ORDER_CONTRACT_ENTRY(customerId, 'new', 'add')
    );
  };

  // RPG: *IN12 / F12 — Cancel — return to Work with Customers (WWCUSTS)
  const handleCancel = () => {
    // Program call - WWCUSTS - multi_program_placeholder
    // Cancel and return to the Work with Customers screen.
  };

  // --- PageLayout headerButtons ---
  // RPG: F3 Back is added automatically by PageLayout (DO NOT include here).
  // F6 Add Contract, F12 Cancel are explicit buttons.
  // handleBack is provided by PageLayout automatically — the auto-Back button
  // navigates using useNavigation's goBack; if Back should return to WWCUSTS
  // specifically, override via the PageLayout back mechanism (see placeholder below).
  const headerButtons: ActionButton[] = [
    {
      key: 'add-contract',
      label: 'Add Contract',   // canonical F6 label from functionKeys
      icon: PlusIcon,
      onClick: handleAddContract,
      variant: 'primary',
      actionType: 'success',
    },
    {
      key: 'cancel',
      label: 'Cancel',         // canonical F12 label from functionKeys
      onClick: handleCancel,
      variant: 'secondary',
      actionType: 'regular',
    },
  ];

  // --- DataGrid columns ---
  // All ZZSF01 subfile fields → DataGrid columns (single-row subfile, no multi-line rows)
  const columns: DataGridColumn<ContractOrderListItemDto>[] = [
    {
      // RPG: XWORDN — contract/order number; 6 digits; key field
      key: 'contractNumber',
      label: 'Contract No.',
      className: 'text-gray-700',
    },
    {
      // RPG: XWBCCD — customer/debtor number; 11 chars
      key: 'debtorCode',
      label: 'Customer No.',
      className: 'text-gray-700',
    },
    {
      // RPG: XWCREF — customer reference text; 20 chars; free-form
      key: 'customerReference',
      label: 'Reference',
      className: 'text-gray-700',
      // formatDefault returns '' for null/undefined, otherwise the string as-is.
      formatter: (value) => formatDefault(value as string | undefined, ''),
    },
    {
      // RPG: XWDLDT — contract date; YYYY-MM-DD format (DATEDIT(*YMD) with '-' separator)
      key: 'contractDate',
      label: 'Contract Date',
      className: 'text-gray-700',
      // formatDate renders ISO date string as YYYY-MM-DD (default format). Returns '' for empty.
      formatter: (value) => formatDate(value as string | undefined),
    },
    {
      // RPG: XWSTAT — status code; 2 chars
      key: 'status',
      label: 'Status',
      className: 'text-gray-700',
    },
    {
      // RPG: XWSDSC — status description from ORDSTS; dashes when orphaned
      key: 'statusDescription',
      label: 'Status Description',
      className: 'text-gray-700',
      // formatDefault returns '' for null/undefined; backend returns dashes when orphaned.
      formatter: (value) => formatDefault(value as string | undefined, ''),
    },
    {
      // RPG: XWTAMT — contract value; 13 digits 2 dec; edit code M (commas, 2 dec).
      // MANDATORY: formatAmount from utils/formatters — NEVER inline toLocaleString/Math.abs.
      key: 'contractValue',
      label: 'Contract Value',
      className: 'text-right text-gray-700',
      headerClassName: 'text-right',
      formatter: (value) => formatAmount(value as number | string | undefined),
    },
  ];

  // --- DataGrid per-row action buttons (replaces DSSEL option codes) ---
  const actions: DataGridAction<ContractOrderListItemDto>[] = [
    {
      // RPG: DSSEL='2' → CHGREC
      key: 'change',
      icon: PencilIcon,
      label: 'Change',
      variant: 'edit',
      onClick: handleChange,
    },
    {
      // RPG: DSSEL='4' → DELREC
      key: 'delete',
      icon: TrashIcon,
      label: 'Delete',
      variant: 'delete',
      onClick: handleDelete,
    },
    {
      // RPG: DSSEL='5' → DSPREC
      key: 'display',
      icon: EyeIcon,
      label: 'Display',
      variant: 'view',
      onClick: handleDisplay,
    },
    {
      // RPG: DSSEL='7' → ZLINES / WWCONDET
      key: 'lines',
      icon: ListBulletIcon,
      label: 'Lines',
      variant: 'info',
      onClick: handleLines,
    },
  ];

  // --- FilterControls configuration (RPG: LOCATE field — numeric 6-digit prefix search) ---
  const filterFields = [
    {
      key: 'search',
      label: 'Contract Number Search',
      type: 'number' as const,
      placeholder: 'Enter contract number...',
      maxLength: 6,
    },
  ];
  const filterValues = { search: contractNumberSearchRaw };

  // --- Header display fields (RPG: ZZTR01 / ZZCT01 header) ---
  // XWBCCD: customer number (from URL param, fixed for life of session)
  // SNAME: rep name (from ContractOrderPagedListDto.customerRepresentativeName)
  const pageDetails = [
    `Customer: ${customerId}`,
    pagedList?.customerRepresentativeName
      ? `Representative: ${pagedList.customerRepresentativeName}`
      : '',
  ]
    .filter(Boolean)
    .join(' | ');

  // --- Render ---
  return (
    <PageLayout
      pageTitle="Contract List"
      pageDetails={pageDetails}
      headerButtons={headerButtons}
      isLoading={isLoading}
      message={message}
    >
      {/* RPG: LOCATE field — search/filter bar (prefix-match against XWORDN) */}
      <FilterControls
        fields={filterFields}
        values={filterValues}
        onValueChange={handleSearch}
        onApplyFilter={handleApplyFilter}
        onClearFilter={handleClearFilter}
        disabled={isLoading}
      />

      {/* RPG: ZZSF01 subfile — one row per contract header.
          *IN71 (SFLDSP) is ON only when SFLRRN > 0 — emptyMessage replicates *IN71 OFF. */}
      <DataGrid<ContractOrderListItemDto>
        data={pagedList?.items ?? []}
        columns={columns}
        actions={actions}
        loading={isLoading}
        emptyMessage="No contracts found for this customer."
        keyExtractor={(item) => String(item.contractNumber)}
      />

      {/* RPG: Page Up/Down replaced by DataPagination.
          *IN72 (SFLDSPCTL) is always ON — DataPagination is always rendered.
          page is 0-based (matches API and DataPagination). */}
      <DataPagination
        currentPage={page}
        totalPages={pagedList?.totalPages ?? 0}
        totalElements={pagedList?.totalElements ?? 0}
        pageSize={pageSize}
        onPageChange={handlePageChange}
        onPageSizeChange={handlePageSizeChange}
        pageSizeOptions={[10, 20, 50, 100]}
        disabled={isLoading}
        recordLabel="contracts"
      />
    </PageLayout>
  );
};

export default ContractList;
