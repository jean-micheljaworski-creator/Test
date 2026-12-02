/**
 * Legacy program: DISTSSEL
 * Display File: DISTSSLD
 */
import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import { distributorApiService } from '../../api/distributor/distributor-api';
import type { DistributorDto, DistributorPagedListDto } from '../../types/distributor';
import { DataGrid } from '../common/DataGrid/DataGrid';
import { DataPagination } from '../common/DataPagination/DataPagination';
import { PageLayout } from '../common/PageLayout/PageLayout';
import { CheckIcon } from '@heroicons/react/24/outline';


interface ZzctlZzsflDistributorSelectionSubfileScreenProps {
  // If provided → dialog mode: call this when user selects a distributor row.
  // If absent → page mode: use placeholder navigation back to caller program.
  onComplete?: (result: DistributorDto) => void;
  // If provided → dialog mode: call this when user clicks Back or Cancel.
  // If absent → page mode: use placeholder navigation back to caller program.
  onCancel?: () => void;
}

export const ZzctlZzsflDistributorSelectionSubfileScreen: React.FC<
  ZzctlZzsflDistributorSelectionSubfileScreenProps
> = ({ onComplete, onCancel }) => {
  const [searchParams, setSearchParams] = useSearchParams();

  // Pagination from URL — 0-based page index matches API contract.
  const page = parseInt(searchParams.get('page') ?? '0', 10);
  const pageSize = parseInt(searchParams.get('pageSize') ?? '20', 10);

  const [data, setData] = useState<DistributorPagedListDto | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(false);

  // NOTE: useNavigation / navigateWithHistory is NOT declared here.
  // All page-mode else-branches use multi_program_placeholder comments only.
  // Declaring navigateWithHistory without calling it in executable code causes
  // a TypeScript "declared but never read" compilation error.

  useEffect(() => {
    setIsLoading(true);
    // API: page is 0-based (matches DataPagination's 0-based currentPage).
    // sort: ascending by distributionCode to preserve legacy SETLL *LOVAL / READ(N) ascending order.
    distributorApiService
      .listDistributors(page, pageSize, 'distributionCode,asc')
      .then((result: DistributorPagedListDto) => {
        setData(result);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [page, pageSize]);
  // Re-fetch whenever page or pageSize changes (driven by URL search params).

  // RPG: READC ZZSFL → indicator 30 off → MOVEL DSDCDE PCODE / MOVEL DNAME PARNAM → LEAVE
  const handleSelect = (distributor: DistributorDto) => {
    if (onComplete) {
      // Dialog mode: pass selected distributor back to calling component.
      onComplete(distributor);
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onComplete callback above, which hands the selection back when this screen is opened as a dialog
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onComplete callback above, which hands the selection back when this screen is opened as a dialog
    }
  };

  // RPG: F3 → indicator 03 on → LEAVE without setting PCODE/PARNAM
  const handleBack = () => {
    if (onCancel) {
      // Dialog mode: notify parent to close without a selection.
      onCancel();
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onCancel callback above, which notifies the caller when this screen is opened as a dialog
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onCancel callback above, which notifies the caller when this screen is opened as a dialog
    }
  };

  // RPG: F12 → indicator 12 on → LEAVE without setting PCODE/PARNAM
  const handleCancel = () => {
    if (onCancel) {
      // Dialog mode: notify parent to close without a selection.
      onCancel();
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onCancel callback above, which notifies the caller when this screen is opened as a dialog
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onCancel callback above, which notifies the caller when this screen is opened as a dialog
    }
  };

  const handlePageChange = (newPage: number) => {
    // Update URL search param; keeps pagination bookmarkable.
    setSearchParams(prev => {
      const next = new URLSearchParams(prev);
      next.set('page', String(newPage));
      return next;
    });
  };

  const handlePageSizeChange = (newSize: number) => {
    // Reset to page 0 whenever page size changes.
    setSearchParams(prev => {
      const next = new URLSearchParams(prev);
      next.set('pageSize', String(newSize));
      next.set('page', '0');
      return next;
    });
  };

  // Subfile ZZSFL columns: DSDCDE (distributionCode) and DNAME (description).
  // Both are OUTPUT (display-only) — no user input on these fields.
  // Color: WHITE/DEFAULT applies → use text-gray-700 (dark visible text on white background).
  const columns = [
    {
      // RPG field: DSDCDE — 2A alphanumeric, key field of DISTS.PF
      key: 'distributionCode' as keyof DistributorDto,
      label: 'Code',
      className: 'text-gray-700 font-mono',
      headerClassName: 'w-28',
    },
    {
      // RPG field: DNAME — 34A alphanumeric, distributor name/description
      key: 'description' as keyof DistributorDto,
      label: 'Description',
      className: 'text-gray-700',
      headerClassName: 'w-96',
    },
  ];

  // Per-row "Select" action — replaces legacy option-code selection input (userOptions: select).
  // Canonical label from screen JSON userOptions.description: "Select".
  const actions = [
    {
      key: 'select',
      label: 'Select',
      icon: CheckIcon,
      variant: 'success' as const,
      onClick: (distributor: DistributorDto) => handleSelect(distributor),
      // Always enabled — business rules define no conditional enabling for select action.
    },
  ];

  // Header action buttons from functionKeys:
  //   F3  → "Back"   (functionKeys[0].description)
  //   F12 → "Cancel" (functionKeys[1].description)
  // Both leave PCODE/PARNAM unchanged — identical behavior, different canonical labels preserved.
  const headerButtons = [
    {
      key: 'cancel',
      label: 'Cancel',  // Canonical label: F12 functionKeys[1].description
      onClick: handleCancel,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
    {
      key: 'back',
      label: 'Back',    // Canonical label: F3 functionKeys[0].description
      onClick: handleBack,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
  ];

  return (
    <PageLayout
      pageTitle="Distributor Selection"
      pageDetails="Browse and select a distributor from the complete list."
      headerButtons={headerButtons}
      isLoading={isLoading}
    >
      {/* ZZSFL subfile → DataGrid with DataPagination replacing legacy Page Up/Down */}
      <div className="card">
        <div className="card-body">
          <DataGrid
            data={data?.items ?? []}
            columns={columns}
            actions={actions}
            loading={isLoading}
            emptyMessage="No distributors found."
            loadingMessage="Loading distributors..."
            keyExtractor={(distributor: DistributorDto) => distributor.distributionCode}
          />
        </div>

        {/* DataPagination MUST always accompany DataGrid — replaces PAGEUP/PAGEDOWN */}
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
            recordLabel="distributors"
          />
        )}
      </div>
    </PageLayout>
  );
};

export default ZzctlZzsflDistributorSelectionSubfileScreen;
