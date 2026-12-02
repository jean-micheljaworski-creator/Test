# Items for Review

## Incorrect Behaviour

### ContractList — Cancel Handler Performs No Navigation

|  |  |
|---|---|
| Severity | Critical |
| Scope | line-level |
| Location | `frontend/src/components/contractorder/ContractList.tsx:172` |
| What's Missing | `handleCancel` contains only a comment stub. No `navigateWithHistory` call is present, so pressing Cancel or F3 on the contract list screen performs no navigation and leaves the user trapped on the screen. `ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS` is already registered in `App.tsx` and the `navigateWithHistory` pattern is used correctly in peer components. |
| What To Do | Replace the comment stub in `handleCancel` with `navigateWithHistory(ROUTES.CUSTOMER_CUSTOMER_LIST_SCREEN_WORK_WITH_CUSTOMERS)`. |

### CustomerListScreenWorkWithCustomers — CUSTMENU Placeholder Carries Invalid Retire-Reason

|  |  |
|---|---|
| Severity | Medium |
| Scope | line-level |
| Location | `frontend/src/components/customer/CustomerListScreenWorkWithCustomers.tsx:158` |
| What's Missing | The `not_applicable_placeholder` for CUSTMENU records the reason "not generated in this session", which describes the called program's absence from the workspace rather than why the call itself is not needed in the modernized application. The `CallPlaceholderValidationReport` flags this as permanently retiring the marker on an invalid basis, which may silently hide a real gap. |
| What To Do | Replace the retire-reason with a statement describing why the CUSTMENU call is unnecessary from the call's own purpose (e.g., whether the navigation it performed is handled by the frontend router). If no valid not-applicable reason can be established, restore the marker to `multi_program_placeholder`. |

### CustomerMaintenanceScreenAddChangeDeleteDisplay — Three CALENDAR Placeholders Carry Invalid Retire-Reasons

|  |  |
|---|---|
| Severity | Medium |
| Scope | line-level |
| Location | `frontend/src/components/customer/CustomerMaintenanceScreenAddChangeDeleteDisplay.tsx:316,321,328` |
| What's Missing | Three `not_applicable_placeholder` entries for CALENDAR record the reason "not generated in this session". This describes the program's absence, not why the call itself is unnecessary. The `CallPlaceholderValidationReport` flags all three as permanently retired on an invalid basis. |
| What To Do | Update each of the three retire-reasons to reflect the actual basis for non-applicability (e.g., "date selection is handled by the frontend `DateInput` component; the CALENDAR program call has no equivalent in a stateless REST context"). All three entries share the same correct underlying reason, so the fix is uniform across lines 316, 321, and 328. |

### ZzctlZzsflDistributorSelectionSubfileScreen — Two Malformed Placeholder Markers

|  |  |
|---|---|
| Severity | Low |
| Scope | line-level |
| Location | `frontend/src/components/distributor/ZzctlZzsflDistributorSelectionSubfileScreen.tsx:15,40` |
| What's Missing | Two placeholder markers are embedded inside block comment sentences rather than following the required `// Program call - <name> - multi_program_placeholder` shape. The gap-fill validator cannot extract or process them, meaning any program calls they represent are invisible to automated tooling. |
| What To Do | Reformat both markers at lines 15 and 40 to the single-line `// Program call - <ProgramName> - multi_program_placeholder` shape. Identify the program name each marker refers to from the surrounding block comment text before reformatting. |

## Incomplete Behaviour

### CustomerDetailServiceImpl — resolveErrorMessage Returns Bare Error-Code Strings

|  |  |
|---|---|
| Severity | Medium |
| Scope | method-level |
| Location | `backend/src/main/java/com/freschesolutions/custordmng/service/customerdetail/CustomerDetailServiceImpl.java:330` |
| What's Missing | `resolveErrorMessage()` returns `"Validation error: " + msgId` for all message identifiers. Validation error messages displayed to users are bare error-code strings rather than human-readable text. The known error codes used by CUSTMNT1 are OES0374, OEM0023, OEM0018, OES0373, and CNP0002. |
| What To Do | Embed human-readable message text for each of the five known error codes inside `resolveErrorMessage()`, returning the appropriate descriptive string for each match and falling back to the current generic format for any unrecognised code. |

## Excluded as Out of Scope

### ContractOrderServiceImpl — Dead-Code Stubs for WWCONDET, CUSTSSEL, ORDSTSEL

|  |  |
|---|---|
| Severity | Low |
| Scope | method-level |
| Location | `backend/src/main/java/com/freschesolutions/custordmng/service/contractorder/ContractOrderServiceImpl.java:335–359` |
| What's Missing | `callWwcondet`, `callCustssel`, and `callOrdstsel` are private methods that are never called from any service method. They represent integration points for the WWCONDET (Work with Order Details), CUSTSSEL (customer lookup), and ORDSTSEL (status lookup) programs. No service logic invokes them, leaving the Lines, customer-prompt, and status-prompt integration points unwired in the backend. |
| What To Do | Once WWCONDET, CUSTSSEL, and ORDSTSEL are generated into the workspace, connect each stub to the appropriate service path; until then, annotate each stub with a `// TODO: wire when <PROGRAM> is available` comment to prevent them from misleading future maintainers. |
| Exclusion Reason | `multi_program_placeholder` — WWCONDET, CUSTSSEL, and ORDSTSEL are not present in this session's source set. The WWCONHDR call hierarchy confirms they are called programs, but no RPG source for any of the three was provided as input for this session. |

### ContractList — handleLines Action Has No Navigation (WWCONDET)

|  |  |
|---|---|
| Severity | Low |
| Scope | line-level |
| Location | `frontend/src/components/contractorder/ContractList.tsx:158` |
| What's Missing | The `handleLines` action in the contract row handler is a stub comment with no navigation call. The user cannot navigate to Work with Order Details from the contract list. |
| What To Do | Wire `handleLines` to the WWCONDET route once WWCONDET is generated and its frontend route is registered. Until then, keep the stub and add a `// TODO: navigate to WWCONDET when available` comment. |
| Exclusion Reason | `multi_program_placeholder` calling WWCONDET — WWCONDET was not provided as input source for this session. The WWCONHDR call hierarchy confirms the program exists but it is out of this session's scope. |

### ContractEntry — handleLines Action Has No Navigation (WWCONDET)

|  |  |
|---|---|
| Severity | Low |
| Scope | line-level |
| Location | `frontend/src/components/contractorder/ContractEntry.tsx:366` |
| What's Missing | The `handleLines` stub in the contract entry screen performs no navigation to Work with Order Details, mirroring the same gap in `ContractList.tsx`. |
| What To Do | Wire `handleLines` to the WWCONDET route once WWCONDET is generated and its frontend route is registered. Until then, retain the stub with a `// TODO: navigate to WWCONDET when available` comment. |
| Exclusion Reason | `multi_program_placeholder` calling WWCONDET — WWCONDET was not provided as input source for this session. The WWCONHDR call hierarchy confirms the program exists but it is out of this session's scope. |

### ContractEntry — CUSTSSEL Customer-Prompt Handler and JSX Placeholder Render No Dialog

|  |  |
|---|---|
| Severity | Low |
| Scope | feature-level |
| Location | `frontend/src/components/contractorder/ContractEntry.tsx:319,880` |
| What's Missing | `handleCustomerPromptComplete` (line 319) and the JSX placeholder block (line 880) for the CUSTSSEL customer-selection dialog contain no dialog component. The customer field F4/prompt action is a no-op. |
| What To Do | Wire the CUSTSSEL dialog and its result handler once CUSTSSEL is generated. The JSX placeholder at line 880 and the handler at line 319 are the connection points. |
| Exclusion Reason | `multi_program_placeholder` calling CUSTSSEL — CUSTSSEL was not provided as input source for this session and is not present in the workspace programs list. |

### ContractEntry — ORDSTSEL Status-Prompt Handler and JSX Placeholder Render No Dialog

|  |  |
|---|---|
| Severity | Low |
| Scope | feature-level |
| Location | `frontend/src/components/contractorder/ContractEntry.tsx:337,891` |
| What's Missing | `handleStatusPromptComplete` (line 337) and the JSX placeholder block (line 891) for the ORDSTSEL status-selection dialog contain no dialog component. The status field F4/prompt action is a no-op. |
| What To Do | Wire the ORDSTSEL dialog and its result handler once ORDSTSEL is generated. The JSX placeholder at line 891 and the handler at line 337 are the connection points. |
| Exclusion Reason | `multi_program_placeholder` calling ORDSTSEL — ORDSTSEL was not provided as input source for this session and is not present in the workspace programs list. |

### CustomerDetailServiceImpl — Dead-Code Stubs for CUSFSEL and CALENDAR

|  |  |
|---|---|
| Severity | Low |
| Scope | method-level |
| Location | `backend/src/main/java/com/freschesolutions/custordmng/service/customerdetail/CustomerDetailServiceImpl.java:346–367` |
| What's Missing | `callCusfsel()` and `callCalendar()` are private methods that are never called from any service method. They represent integration points for the CUSFSEL prospect/customer selection program and the CALENDAR date-picker program. Neither is invoked from service logic. |
| What To Do | For `callCusfsel`: wire once CUSFSEL is generated. For `callCalendar`: the CALENDAR call is superseded by the frontend `DateInput` component in a stateless REST context — annotate the stub accordingly or remove it. |
| Exclusion Reason | `multi_program_placeholder` for CUSFSEL — CUSFSEL is listed in the CUSTMNT1 call hierarchy under library `*LIBL` and was not provided as source input for this session. `callCalendar` is a `not_applicable_placeholder` — the CALENDAR program call is superseded by the frontend `DateInput` component; date selection has no backend equivalent in a stateless REST context. |

### CustomerServiceImpl — Dead-Code Stub for CALENDAR

|  |  |
|---|---|
| Severity | Low |
| Scope | method-level |
| Location | `backend/src/main/java/com/freschesolutions/custordmng/service/customer/CustomerServiceImpl.java:324` |
| What's Missing | `callCalendar()` is a private method that is never called from any service method. It represents an integration point for the CALENDAR date-picker program that has no backend equivalent in a stateless REST context. |
| What To Do | Remove the stub or annotate it with a comment stating that CALENDAR is superseded by the frontend `DateInput` component and will never be wired on the backend. |
| Exclusion Reason | `not_applicable_placeholder` — the CALENDAR program call is superseded by the frontend `DateInput` component; date selection has no meaningful equivalent in a stateless REST backend. |

### Screen2BalanceSales — CUSFSEL Prospect Lookup Placeholder Renders No UI Control

|  |  |
|---|---|
| Severity | Low |
| Scope | feature-level |
| Location | `frontend/src/components/customer/Screen2BalanceSales.tsx:381,726` |
| What's Missing | `handleProspectPromptComplete` (line 381) and the JSX placeholder block (line 726) for the CUSFSEL prospect/customer selection dialog contain no dialog component. The prospect field prompt action renders nothing. The backend `listProspectCustomers` endpoint is fully implemented via `customer-detail-api.ts` and could support an interim local lookup if priority requires it. |
| What To Do | Wire the CUSFSEL dialog and result handler once CUSFSEL is generated. If an interim lookup is needed before CUSFSEL is available, a local search dialog backed by `listProspectCustomers` can be built at lines 381 and 726 without waiting for CUSFSEL. |
| Exclusion Reason | `multi_program_placeholder` calling CUSFSEL — CUSFSEL is listed in the CUSTMNT1 call hierarchy under library `*LIBL` and was not provided as source input for this session. |

### Screen2BalanceSales — Five CALENDAR Date-Picker Placeholders (NOT APPLICABLE)

|  |  |
|---|---|
| Severity | Low |
| Scope | line-level |
| Location | `frontend/src/components/customer/Screen2BalanceSales.tsx:400,409,418,427,436,734` |
| What's Missing | Five prompt-complete handlers and one JSX placeholder block for CALENDAR date-picker calls carry `multi_program_placeholder` comments with no rendered UI element at those locations. |
| What To Do | Reclassify each of the five handler stubs (lines 400, 409, 418, 427, 436) and the JSX block (line 734) as `not_applicable_placeholder` with the reason "date selection is handled by the frontend `DateInput` component; the CALENDAR program call has no equivalent in a stateless REST context." Remove or retire the stub handler bodies accordingly. |
| Exclusion Reason | `not_applicable_placeholder` — the CALENDAR program call is superseded by the frontend `DateInput` component already used elsewhere in `Screen2BalanceSales.tsx`; date-picker integration has no backend equivalent in a stateless REST context. |
