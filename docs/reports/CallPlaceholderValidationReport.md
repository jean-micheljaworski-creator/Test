# Call Placeholder Validation Report

## Frontend gap-filling validation

### Malformed placeholder markers

These lines carry a `multi_program_placeholder`/`cl_program_placeholder` marker but weren't written in the required `Program call - <name> -` comment shape (e.g. the program reference is embedded inline in an expression or wrapped in a block comment), so the referenced program couldn't be extracted or checked against the call hierarchy. Excluded from gap-filling pending manual reformatting:

- **DISTSSEL** at frontend/src/components/distributor/ZzctlZzsflDistributorSelectionSubfileScreen.tsx:15 — `// All page-mode else-branches are multi_program_placeholder comments; navigateWithHistory`
- **DISTSSEL** at frontend/src/components/distributor/ZzctlZzsflDistributorSelectionSubfileScreen.tsx:40 — `// All page-mode else-branches use multi_program_placeholder comments only.`
- **DISTSSEL** at frontend/src/components/distributor/ZzctlZzsflDistributorSelectionSubfileScreen.tsx:15 — `// All page-mode else-branches are multi_program_placeholder comments; navigateWithHistory`
- **DISTSSEL** at frontend/src/components/distributor/ZzctlZzsflDistributorSelectionSubfileScreen.tsx:40 — `// All page-mode else-branches use multi_program_placeholder comments only.`

## Placeholders retired without a usable reason

These lines were marked `not_applicable_placeholder`, which permanently removes them from gap-filling — no later pass, in this session or a future one, will revisit them. The reason recorded does not justify that: a placeholder may only be retired for what makes the CALL unnecessary, never for the called program being absent, since a later session may generate it. Review each one and restore the original marker if the gap is still real.

- frontend/src/components/customer/CustomerListScreenWorkWithCustomers.tsx:158 — reason rests on 'not generated', which describes the called program, not the call — `// Program call - CUSTMENU - not_applicable_placeholder: CUSTMENU is not generated in this session; no route to navigate to`
- frontend/src/components/customer/CustomerMaintenanceScreenAddChangeDeleteDisplay.tsx:316 — reason rests on 'not generated', which describes the called program, not the call — `// Program call - CALENDAR - not_applicable_placeholder: CALENDAR is not generated in this session; no route to navigate to`
- frontend/src/components/customer/CustomerMaintenanceScreenAddChangeDeleteDisplay.tsx:321 — reason rests on 'not generated', which describes the called program, not the call — `// Program call - CALENDAR - not_applicable_placeholder: CALENDAR is not generated in this session; no route to navigate to`
- frontend/src/components/customer/CustomerMaintenanceScreenAddChangeDeleteDisplay.tsx:328 — reason rests on 'not generated', which describes the called program, not the call — `// Program call - CALENDAR - not_applicable_placeholder: CALENDAR is not generated in this session; no route to navigate to`

