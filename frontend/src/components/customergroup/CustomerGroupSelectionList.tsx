/**
 * Legacy program: CUSGRSEL
 * Display File: CUSGRSLD
 */
import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CheckIcon } from '@heroicons/react/24/outline';
import { CustomerGroupPagedListDto } from '../../types/customergroup/customer-group-paged-list-dto';
import { CustomerGroupDto } from '../../types/customergroup/customer-group-dto';
import { customerGroupApiService } from '../../api/customergroup/customer-group-api';
import PageLayout from '../common/PageLayout/PageLayout';
import DataGrid from '../common/DataGrid/DataGrid';
import DataPagination from '../common/DataPagination/DataPagination';
import useNavigation from '../../hooks/useNavigation';
import { ROUTES } from '../../routes';

interface CustomerGroupSelectionListProps {
  // If provided → dialog mode: call with the selected CustomerGroupDto on row selection.
  // If absent → page mode: navigateWithHistory on success (placeholder — callers are other programs).
  onComplete?: (result: CustomerGroupDto) => void;
  // If provided → dialog mode: call when Back or Cancel is clicked without a selection.
  // If absent → page mode: navigateWithHistory on cancel (placeholder — callers are other programs).
  onCancel?: () => void;
}

const CustomerGroupSelectionList: React.FC<CustomerGroupSelectionListProps> = ({
  onComplete,
  onCancel,
}) => {
  const [searchParams, setSearchParams] = useSearchParams();

  // Derived from URL search params:
  // page is 1-based for display; converted to 0-based when calling the API
  const page = parseInt(searchParams.get('page') ?? '1', 10);       // 1-based display page
  const pageSize = parseInt(searchParams.get('pageSize') ?? '20', 10); // items per page

  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [data, setData] = useState<CustomerGroupPagedListDto | null>(null);

  // Only destructure navigateWithHistory if it is used in at least one else-branch.
  // It IS used in the else-branches of handleBack and handleCancel below.
  const { navigateWithHistory } = useNavigation();

  useEffect(() => {
    setIsLoading(true);
    // API page is 0-based; display page is 1-based → subtract 1
    customerGroupApiService
      .listCustomerGroups(page - 1, pageSize, 'customerGroupCode,asc')
      .then((result) => {
        setData(result);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [page, pageSize]);

  const handleSelect = (row: CustomerGroupDto) => {
    if (onComplete) {
      // Dialog mode: pass the selected group back to the parent component
      onComplete(row);
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onComplete callback above, which hands the selection back when this screen is opened as a dialog by CUSTMNT1
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onComplete callback above, which hands the selection back when this screen is opened as a dialog by WWCUSTS
      // Hand the selection back to the calling program (CUSTMNT1 or WWCUSTS).
    }
  };

  const handleBack = () => {
    if (onCancel) {
      // Dialog mode: notify parent to close dialog without a selection
      onCancel();
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onCancel callback above, which closes the dialog when this screen is opened as a dialog by CUSTMNT1
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onCancel callback above, which closes the dialog when this screen is opened as a dialog by WWCUSTS
      // Returns to calling program without setting output parameters (F3 behavior).
      navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS);
    }
  };

  const handleCancel = () => {
    if (onCancel) {
      // Dialog mode: notify parent to close dialog without a selection
      onCancel();
    } else {
      // Program call - CUSTMNT1 - not_applicable_placeholder: superseded by the onCancel callback above, which closes the dialog when this screen is opened as a dialog by CUSTMNT1
      // Program call - WWCUSTS - not_applicable_placeholder: superseded by the onCancel callback above, which closes the dialog when this screen is opened as a dialog by WWCUSTS
      // Returns to calling program without setting output parameters (F12 behavior).
      navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS);
    }
  };

  const handlePageChange = (newZeroBasedPage: number) => {
    // Convert from DataPagination's 0-based to URL's 1-based
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      next.set('page', String(newZeroBasedPage + 1));
      return next;
    });
  };

  const handlePageSizeChange = (newSize: number) => {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      next.set('pageSize', String(newSize));
      next.set('page', '1'); // Reset to first page when size changes
      return next;
    });
  };

  // DataGrid columns — all visible subfile fields from ZZSFL record format
  // Color: WHITE/DEFAULT for all fields → text-gray-700 (dark text on white background for visibility)
  const columns = [
    {
      key: 'customerGroupCode' as keyof CustomerGroupDto,
      // RPG field: XWBNCD (2-char alphanumeric, unique key)
      label: 'Code',
      className: 'text-gray-700 font-mono w-20',
      headerClassName: 'w-20',
    },
    {
      key: 'description' as keyof CustomerGroupDto,
      // RPG field: XWKHTX (40-char alphanumeric description)
      label: 'Description',
      className: 'text-gray-700',
    },
  ];

  // DataGrid actions — replaces legacy ZZSFL_SELECTION (rowSelectionOption) INPUT field
  const actions = [
    {
      key: 'select',
      icon: CheckIcon,
      label: 'Select',
      variant: 'success' as const,
      onClick: (row: CustomerGroupDto) => handleSelect(row),
    },
  ];

  // Each row has a unique customerGroupCode (UNIQUE constraint on CUSGRP physical file)
  const keyExtractor = (row: CustomerGroupDto) => row.customerGroupCode;

  const headerButtons = [
    {
      key: 'cancel',
      label: 'Cancel',          // canonical label from F12 functionKey in screen JSON
      onClick: handleCancel,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
    {
      key: 'back',
      label: 'Back',            // canonical label from F3 functionKey in screen JSON
      onClick: handleBack,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
  ];

  return (
    <PageLayout
      pageTitle="Customer Group Selection List"
      pageDetails="Select a customer group to return its code and description to the calling program."
      headerButtons={headerButtons}
      isLoading={isLoading}
    >
      <div className="card">
        <DataGrid
          data={data?.items ?? []}
          columns={columns}
          actions={actions}
          loading={isLoading}
          emptyMessage="No customer groups found."
          loadingMessage="Loading customer groups..."
          keyExtractor={keyExtractor}
        />
        {data && (
          <DataPagination
            currentPage={page - 1}            // DataPagination is 0-based; URL page is 1-based
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            pageSize={pageSize}
            onPageChange={handlePageChange}
            onPageSizeChange={handlePageSizeChange}
            pageSizeOptions={[10, 20, 50, 100]}
            recordLabel="customer groups"
          />
        )}
      </div>
    </PageLayout>
  );
};

export { CustomerGroupSelectionList };
export default CustomerGroupSelectionList;
