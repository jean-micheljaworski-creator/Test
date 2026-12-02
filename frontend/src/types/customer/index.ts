export * from './customer-create-request-dto';
export * from './customer-dto';
export * from './customer-list-item-dto';
export * from './customer-paged-list-dto';
export * from './customer-update-request-dto';
export * from './customer-validation-result-dto';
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
