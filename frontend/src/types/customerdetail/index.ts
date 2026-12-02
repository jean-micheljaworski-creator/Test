export * from './customer-detail-balance-sales-validate-request-dto';
export * from './customer-detail-balance-sales-validate-result-dto';
export * from './customer-detail-customer-group-dto';
export * from './customer-detail-customer-group-paged-list-dto';
export * from './customer-detail-distributor-dto';
export * from './customer-detail-distributor-paged-list-dto';
export * from './customer-detail-dto';
export * from './customer-detail-identification-validate-request-dto';
export * from './customer-detail-identification-validate-result-dto';
export * from './customer-detail-prospect-customer-dto';
export * from './customer-detail-prospect-customer-paged-list-dto';
export * from './customer-detail-salesperson-dto';
export * from './customer-detail-salesperson-paged-list-dto';
export * from './customer-detail-update-request-dto';
// Framework-owned error shapes shared by every program contract (docs/api/common-components.yaml).
// They are never generated per program: the contract's ValidationErrorResponse, ValidationErrorDto
// and ErrorMessageDto schemas map onto the skeleton's types/common definitions — the same ones the
// apiService interceptor is coded against — and are re-exported here (under the contract's schema
// names) so the generated API clients import them like any other model of this program.
export type { ErrorMessageDto } from '../common/ErrorMessageDto';
export type { ValidationErrorDto } from '../common/ValidationErrorDto';
export type {
  ValidationErrorResponseDto,
  ValidationErrorResponseDto as ValidationErrorResponse,
} from '../common/ValidationErrorResponseDto';
