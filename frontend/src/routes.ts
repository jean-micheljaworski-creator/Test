// Auto-generated — do not edit manually.
// Regenerated on every code-generation run; changes made here will be lost.

export type RoutePath = string & { readonly __routePathBrand: unique symbol };

const asRoute = (path: string): RoutePath => path as RoutePath;

export const ROUTES = {
  CONTRACT_ORDER_CONTRACT_ENTRY: (customerId: string, contractId: string, mode: string) => asRoute(`/contract-order/contract-entry/${encodeURIComponent(customerId)}/${encodeURIComponent(contractId)}/${encodeURIComponent(mode)}`),
  CONTRACT_ORDER_CONTRACT_LIST: (customerId: string) => asRoute(`/contract-order/contract-list/${encodeURIComponent(customerId)}`),
  CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS: asRoute('/customer/customer-list-screen-work-with-customers'),
  CUSTOMER_CUSTOMER_MAINTENANCE_SCREEN_ADD_CHANGE_DELETE_DISPLAY: (customerCode: string, mode: string) => asRoute(`/customer/customer-maintenance-screen-add-change-delete-display/${encodeURIComponent(customerCode)}/${encodeURIComponent(mode)}`),
  CUSTOMER_DETAIL_SCREEN_1_CUSTOMER_IDENTIFICATION: (customerCode: string) => asRoute(`/customer-detail/screen-1-customer-identification/${encodeURIComponent(customerCode)}`),
  CUSTOMER_DETAIL_SCREEN_2_BALANCE_SALES: (customerCode: string) => asRoute(`/customer-detail/screen-2-balance-sales/${encodeURIComponent(customerCode)}`),
  CUSTOMER_GROUP_CUSTOMER_GROUP_SELECTION_LIST: asRoute('/customer-group/customer-group-selection-list'),
  DISTRIBUTOR_ZZCTL_ZZSFL_DISTRIBUTOR_SELECTION_SUBFILE_SCREEN: asRoute('/distributor/zzctl-zzsfl-distributor-selection-subfile-screen'),
  MENU: asRoute('/menu'),
  SALESPERSON_SALESPERSON_SELECTION_LIST: asRoute('/salesperson/salesperson-selection-list'),
  SALESPERSON_SELECTION_LIST: asRoute('/salesperson/salesperson-selection-list'),
} as const;
