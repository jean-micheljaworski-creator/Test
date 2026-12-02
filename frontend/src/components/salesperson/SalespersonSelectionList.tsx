/**
 * Legacy program: SLMENSEL
 * Display File: SLMNSELD
 */
// frontend/src/components/salesperson/SalespersonSelectionList.tsx
import React, { useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CheckIcon } from '@heroicons/react/24/outline';
import { SalespersonDto } from '../../types/salesperson/salesperson-dto';
import { SalespersonPagedListDto } from '../../types/salesperson/salesperson-paged-list-dto';
import { salespersonApiService } from '../../api/salesperson/salesperson-api';
import { PageLayout } from '../common/PageLayout/PageLayout';
import { DataGrid } from '../common/DataGrid/DataGrid';
import { DataPagination } from '../common/DataPagination/DataPagination';
import { useNavigation } from '../../hooks/useNavigation';
import { ROUTES } from '../../routes';

interface SalespersonSelectionListProps {
  onComplete?: (result: SalespersonDto) => void;
  onCancel?: () => void;
}

export const SalespersonSelectionList: React.FC<SalespersonSelectionListProps> = ({
  onComplete,
  onCancel,
}) => {
  // CRITICAL: Listing page — pagination state MUST live in URL query params (not useState)
  const [searchParams, setSearchParams] = useSearchParams();
  const page = parseInt(searchParams.get('page') ?? '1', 10);       // 1-based in URL
  const pageSize = parseInt(searchParams.get('pageSize') ?? '20', 10);

  // Data and loading state
  const [data, setData] = React.useState<SalespersonPagedListDto | null>(null);
  const [isLoading, setIsLoading] = React.useState<boolean>(false);

  // Navigation hook — used in else-branches of cancel/back handlers (page mode)
  const { navigateWithHistory } = useNavigation();

  // Load salesperson list — mirrors ZBUILD subroutine (full list, ascending personId)
  useEffect(() => {
    setIsLoading(true);
    salespersonApiService
      .listSalespersons(
        page - 1,        // API is 0-based; URL page is 1-based
        pageSize,
        'personId,asc'   // Always ascending salesperson code order (mirrors SLMEN key)
      )
      .then((result) => {
        setData(result);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [page, pageSize]);

  // --- Handlers ---

  // Row selection: modernizes legacy READC ZZSFL (*IN30='0') → field copy to PER/PARNAM
  const handleSelect = (selected: SalespersonDto) => {
    if (onComplete) {
      onComplete(selected);
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onComplete callback above, which hands the selection back when this screen is opened as a dialog
      // Program call - WWCONHDR - not_applicable_placeholder: superseded by the onComplete callback above, which hands the selection back when this screen is opened as a dialog
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onComplete callback above, which hands the selection back when this screen is opened as a dialog
      // Hand the selected salesperson code and name back to the calling program
    }
  };

  // F3 "Back": modernizes *IN03='1' path — PER/PARNAM returned unchanged (not cleared)
  const handleBack = () => {
    if (onCancel) {
      onCancel();
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onCancel callback above, which returns control when this screen is opened as a dialog
      // Program call - WWCONHDR - not_applicable_placeholder: superseded by the onCancel callback above, which returns control when this screen is opened as a dialog
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onCancel callback above, which returns control when this screen is opened as a dialog
      // Returns to the calling program without selecting a salesperson
      navigateWithHistory(ROUTES.SALESPERSON_SELECTION_LIST);
    }
  };

  // F12 "Cancel": modernizes *IN12='1' path — functionally identical to Back (no clear of params)
  const handleCancel = () => {
    if (onCancel) {
      onCancel();
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onCancel callback above, which returns control when this screen is opened as a dialog
      // Program call - WWCONHDR - not_applicable_placeholder: superseded by the onCancel callback above, which returns control when this screen is opened as a dialog
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onCancel callback above, which returns control when this screen is opened as a dialog
      // Cancels the salesperson selection and returns to the calling program
      navigateWithHistory(ROUTES.SALESPERSON_SELECTION_LIST);
    }
  };

  // Pagination: DataPagination passes 0-based page; store as 1-based in URL
  const handlePageChange = (newPage: number) => {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      next.set('page', String(newPage + 1));
      return next;
    });
  };

  const handlePageSizeChange = (newSize: number) => {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      next.set('pageSize', String(newSize));
      next.set('page', '1');
      return next;
    });
  };

  // --- DataGrid column definitions (from ZZSFL subfile fields) ---
  // RPG field PERSON (3A OUTPUT) → DTO personId → "Salesperson Code"
  // RPG field PNAME (34A OUTPUT) → DTO fullName → "Full Name"
  // Default color WHITE/DEFAULT → text-gray-700 (dark text on white background)
  const columns = [
    {
      key: 'personId' as keyof SalespersonDto,
      label: 'Salesperson Code',
      className: 'text-gray-700',
      headerClassName: 'text-gray-700',
    },
    {
      key: 'fullName' as keyof SalespersonDto,
      label: 'Full Name',
      className: 'text-gray-700',
      headerClassName: 'text-gray-700',
    },
  ];

  // Per-row "Select" action: modernizes legacy userOption "select" (flag-and-Enter → explicit button)
  const actions = [
    {
      key: 'select',
      icon: CheckIcon,
      label: 'Select',
      variant: 'success' as const,
      onClick: (row: SalespersonDto) => handleSelect(row),
    },
  ];

  // Header buttons: F3=Back (last/rightmost), F12=Cancel (before Back)
  // Labels exactly match functionKeys[].description short form from screen JSON
  const headerButtons = [
    {
      key: 'cancel',
      label: 'Cancel',
      onClick: handleCancel,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
    {
      key: 'back',
      label: 'Back',
      onClick: handleBack,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
  ];

  return (
    <PageLayout
      pageTitle="Salesperson Selection List"
      pageDetails="Browse the complete list of salespersons on file and select one."
      headerButtons={headerButtons}
      isLoading={isLoading}
    >
      {/* DataGrid: modernized from ZZSFL subfile — all salespersons, ascending personId */}
      <div className="card">
        <div className="card-body">
          <DataGrid
            data={data?.items ?? []}
            columns={columns}
            actions={actions}
            loading={isLoading}
            emptyMessage="No salespersons found."
            loadingMessage="Loading salespersons..."
            keyExtractor={(row: SalespersonDto) => row.personId}
          />

          {/* DataPagination: modernizes legacy Page Up/Down subfile paging */}
          {data && (
            <DataPagination
              currentPage={data.page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              pageSize={data.size}
              onPageChange={handlePageChange}
              onPageSizeChange={handlePageSizeChange}
              pageSizeOptions={[10, 20, 50, 100]}
              recordLabel="salespersons"
            />
          )}
        </div>
      </div>
    </PageLayout>
  );
};

export default SalespersonSelectionList;
