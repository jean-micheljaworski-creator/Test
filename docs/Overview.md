# Fresche Solutions App - Documentation Overview

This document is your starting point for reviewing the generated Fresche Solutions App application.

## Where to Start

The primary document for your review is **[ItemsForReview.md](reports/ItemsForReview.md)**.
It consolidates findings from all analysis reports and highlights items requiring attention
before the application meets acceptance criteria.

## Application Reports

The following reports provide analysis of the generated application:

- [BackendCompilationReport.md](reports/BackendCompilationReport.md)
- [BackendRuntimeReport.md](reports/BackendRuntimeReport.md)
- [BackendTestCompilationReport.md](reports/BackendTestCompilationReport.md)
- [CallPlaceholderValidationReport.md](reports/CallPlaceholderValidationReport.md)
- [FrontendCompilationReport.md](reports/FrontendCompilationReport.md)
- [FrontendRuntimeReport.md](reports/FrontendRuntimeReport.md)
- [ImplementationCheck.md](reports/ImplementationCheck.md)
- [ItemsForReview.md](reports/ItemsForReview.md)
- [unsupported_cl_features.md](reports/unsupported_cl_features.md)


> Each program directory under `programs/` also contains dedicated validation reports covering
> business rules verification and implementation plan validation.

## Complete File Structure

- [Readme](../readme.md)

- **api/**
  - [common-components.yaml](api/common-components.yaml)
- **files/**
  - [CONHDR.pf](files/CONHDR.pf)
  - [CONHDRL1.lf](files/CONHDRL1.lf)
  - [CUSF.pf](files/CUSF.pf)
  - [CUSFL3.lf](files/CUSFL3.lf)
  - [CUSGRP.pf](files/CUSGRP.pf)
  - [CUSTS.pf](files/CUSTS.pf)
  - [DISTS.pf](files/DISTS.pf)
  - [ORDSTS.pf](files/ORDSTS.pf)
  - [SLMEN.pf](files/SLMEN.pf)
  - [TRNHST.pf](files/TRNHST.pf)
  - [TRNHSTL3.lf](files/TRNHSTL3.lf)
  - [WCUSTSD.dspf](files/WCUSTSD.dspf)
- **metadata/**
  - **db/**
    - [dbfield-name-mappings.json](metadata/db/dbfield-name-mappings.json)
    - [dbkey-field-mappings.json](metadata/db/dbkey-field-mappings.json)
    - [dblf-to-pf-mappings.json](metadata/db/dblf-to-pf-mappings.json)
    - [processed-files-registry.json](metadata/db/processed-files-registry.json)
    - [unresolved-program-calls-registry.json](metadata/db/unresolved-program-calls-registry.json)
  - [2b4493cb-3b7e-4bec-a8e2-238b91deae9c-metadata.json](metadata/2b4493cb-3b7e-4bec-a8e2-238b91deae9c-metadata.json)
  - [code-structure.json](metadata/code-structure.json)
  - [frontendMenu.json](metadata/frontendMenu.json)
  - [serviceOperationEntries.json](metadata/serviceOperationEntries.json)
  - [used-names.json](metadata/used-names.json)
- **programs/**
  - **CUSGRSEL/**
    - **api/**
      - [openapi.yaml](programs/CUSGRSEL/api/openapi.yaml)
    - **metadata/**
      - [CUSGRSEL Business Rules.md](programs/CUSGRSEL/metadata/CUSGRSEL%20Business%20Rules.md)
      - [CUSGRSEL Call Hierarchy.json](programs/CUSGRSEL/metadata/CUSGRSEL%20Call%20Hierarchy.json)
      - [frontendRoutes.json](programs/CUSGRSEL/metadata/frontendRoutes.json)
    - **plans/**
      - [gitFrontEndImpactedFilesCUSGRSEL.json](programs/CUSGRSEL/plans/gitFrontEndImpactedFilesCUSGRSEL.json)
      - [planFrontendScreen_customer-group-selection-list_CUSGRSEL.md](programs/CUSGRSEL/plans/planFrontendScreen_customer-group-selection-list_CUSGRSEL.md)
      - [planServiceLayerCUSGRSEL.md](programs/CUSGRSEL/plans/planServiceLayerCUSGRSEL.md)
    - **program/**
      - [CUSGRSEL.rpgle](programs/CUSGRSEL/program/CUSGRSEL.rpgle)
    - **reports/**
      - [business_rules_validation_CUSGRSEL.md](programs/CUSGRSEL/reports/business_rules_validation_CUSGRSEL.md)
      - [validation_CUSGRSEL_planFrontendScreen_customer-group-selection-list_CUSGRSEL.md](programs/CUSGRSEL/reports/validation_CUSGRSEL_planFrontendScreen_customer-group-selection-list_CUSGRSEL.md)
      - [validation_CUSGRSEL_planServiceLayerCUSGRSEL.md](programs/CUSGRSEL/reports/validation_CUSGRSEL_planServiceLayerCUSGRSEL.md)
    - **screens/**
      - [CUSGRSEL_Customer_Group_Selection_List.json](programs/CUSGRSEL/screens/CUSGRSEL_Customer_Group_Selection_List.json)
  - **CUSTMNT1/**
    - **api/**
      - [openapi.yaml](programs/CUSTMNT1/api/openapi.yaml)
    - **metadata/**
      - [CUSTMNT1 Business Rules.md](programs/CUSTMNT1/metadata/CUSTMNT1%20Business%20Rules.md)
      - [CUSTMNT1 Call Hierarchy.json](programs/CUSTMNT1/metadata/CUSTMNT1%20Call%20Hierarchy.json)
      - [frontendRoutes.json](programs/CUSTMNT1/metadata/frontendRoutes.json)
    - **plans/**
      - [gitFrontEndImpactedFilesCUSTMNT1.json](programs/CUSTMNT1/plans/gitFrontEndImpactedFilesCUSTMNT1.json)
      - [planFrontendScreen_screen-1-customer-identification_CUSTMNT1.md](programs/CUSTMNT1/plans/planFrontendScreen_screen-1-customer-identification_CUSTMNT1.md)
      - [planFrontendScreen_screen-2-balance-sales_CUSTMNT1.md](programs/CUSTMNT1/plans/planFrontendScreen_screen-2-balance-sales_CUSTMNT1.md)
      - [planServiceLayerCUSTMNT1.md](programs/CUSTMNT1/plans/planServiceLayerCUSTMNT1.md)
    - **program/**
      - [CUSTMNT1.rpgle](programs/CUSTMNT1/program/CUSTMNT1.rpgle)
    - **reports/**
      - [business_rules_validation_CUSTMNT1.md](programs/CUSTMNT1/reports/business_rules_validation_CUSTMNT1.md)
      - [validation_CUSTMNT1_planFrontendScreen_screen-1-customer-identification_CUSTMNT1.md](programs/CUSTMNT1/reports/validation_CUSTMNT1_planFrontendScreen_screen-1-customer-identification_CUSTMNT1.md)
      - [validation_CUSTMNT1_planFrontendScreen_screen-2-balance-sales_CUSTMNT1.md](programs/CUSTMNT1/reports/validation_CUSTMNT1_planFrontendScreen_screen-2-balance-sales_CUSTMNT1.md)
      - [validation_CUSTMNT1_planServiceLayerCUSTMNT1.md](programs/CUSTMNT1/reports/validation_CUSTMNT1_planServiceLayerCUSTMNT1.md)
    - **screens/**
      - [CUSTMNT1_Screen_1_Customer_Identification.json](programs/CUSTMNT1/screens/CUSTMNT1_Screen_1_Customer_Identification.json)
      - [CUSTMNT1_Screen_2_Balance_Sales.json](programs/CUSTMNT1/screens/CUSTMNT1_Screen_2_Balance_Sales.json)
  - **DISTSSEL/**
    - **api/**
      - [openapi.yaml](programs/DISTSSEL/api/openapi.yaml)
    - **metadata/**
      - [DISTSSEL Business Rules.md](programs/DISTSSEL/metadata/DISTSSEL%20Business%20Rules.md)
      - [DISTSSEL Call Hierarchy.json](programs/DISTSSEL/metadata/DISTSSEL%20Call%20Hierarchy.json)
      - [frontendRoutes.json](programs/DISTSSEL/metadata/frontendRoutes.json)
    - **plans/**
      - [gitFrontEndImpactedFilesDISTSSEL.json](programs/DISTSSEL/plans/gitFrontEndImpactedFilesDISTSSEL.json)
      - [planFrontendScreen_zzctl-zzsfl-distributor-selection-subfile-screen_DISTSSEL.md](programs/DISTSSEL/plans/planFrontendScreen_zzctl-zzsfl-distributor-selection-subfile-screen_DISTSSEL.md)
      - [planServiceLayerDISTSSEL.md](programs/DISTSSEL/plans/planServiceLayerDISTSSEL.md)
    - **program/**
      - [DISTSSEL.rpgle](programs/DISTSSEL/program/DISTSSEL.rpgle)
    - **reports/**
      - [business_rules_validation_DISTSSEL.md](programs/DISTSSEL/reports/business_rules_validation_DISTSSEL.md)
      - [validation_DISTSSEL_planFrontendScreen_zzctl-zzsfl-distributor-selection-subfile-screen_DISTSSEL.md](programs/DISTSSEL/reports/validation_DISTSSEL_planFrontendScreen_zzctl-zzsfl-distributor-selection-subfile-screen_DISTSSEL.md)
      - [validation_DISTSSEL_planServiceLayerDISTSSEL.md](programs/DISTSSEL/reports/validation_DISTSSEL_planServiceLayerDISTSSEL.md)
    - **screens/**
      - [DISTSSEL_ZZCTL_ZZSFL_Distributor_Selection_Subfile_Screen_.json](programs/DISTSSEL/screens/DISTSSEL_ZZCTL_ZZSFL_Distributor_Selection_Subfile_Screen_.json)
  - **RTNMSGTEXT/**
    - **metadata/**
      - [RTNMSGTEXT Call Hierarchy.json](programs/RTNMSGTEXT/metadata/RTNMSGTEXT%20Call%20Hierarchy.json)
      - [RTNMSGTEXT Cl Business Rules.md](programs/RTNMSGTEXT/metadata/RTNMSGTEXT%20Cl%20Business%20Rules.md)
    - **plans/**
      - [planServiceLayerRTNMSGTEXT.md](programs/RTNMSGTEXT/plans/planServiceLayerRTNMSGTEXT.md)
    - **program/**
      - [RTNMSGTEXT.clle](programs/RTNMSGTEXT/program/RTNMSGTEXT.clle)
    - **reports/**
      - [validation_RTNMSGTEXT_planServiceLayerRTNMSGTEXT.md](programs/RTNMSGTEXT/reports/validation_RTNMSGTEXT_planServiceLayerRTNMSGTEXT.md)
  - **SLMENSEL/**
    - **api/**
      - [openapi.yaml](programs/SLMENSEL/api/openapi.yaml)
    - **metadata/**
      - [SLMENSEL Business Rules.md](programs/SLMENSEL/metadata/SLMENSEL%20Business%20Rules.md)
      - [SLMENSEL Call Hierarchy.json](programs/SLMENSEL/metadata/SLMENSEL%20Call%20Hierarchy.json)
      - [frontendRoutes.json](programs/SLMENSEL/metadata/frontendRoutes.json)
    - **plans/**
      - [gitFrontEndImpactedFilesSLMENSEL.json](programs/SLMENSEL/plans/gitFrontEndImpactedFilesSLMENSEL.json)
      - [planFrontendScreen_salesperson-selection-list_SLMENSEL.md](programs/SLMENSEL/plans/planFrontendScreen_salesperson-selection-list_SLMENSEL.md)
      - [planServiceLayerSLMENSEL.md](programs/SLMENSEL/plans/planServiceLayerSLMENSEL.md)
    - **program/**
      - [SLMENSEL.rpgle](programs/SLMENSEL/program/SLMENSEL.rpgle)
    - **reports/**
      - [business_rules_validation_SLMENSEL.md](programs/SLMENSEL/reports/business_rules_validation_SLMENSEL.md)
      - [validation_SLMENSEL_planFrontendScreen_salesperson-selection-list_SLMENSEL.md](programs/SLMENSEL/reports/validation_SLMENSEL_planFrontendScreen_salesperson-selection-list_SLMENSEL.md)
      - [validation_SLMENSEL_planServiceLayerSLMENSEL.md](programs/SLMENSEL/reports/validation_SLMENSEL_planServiceLayerSLMENSEL.md)
    - **screens/**
      - [SLMENSEL_Salesperson_Selection_List.json](programs/SLMENSEL/screens/SLMENSEL_Salesperson_Selection_List.json)
  - **WWCONHDR/**
    - **api/**
      - [openapi.yaml](programs/WWCONHDR/api/openapi.yaml)
    - **metadata/**
      - [WWCONHDR Business Rules.md](programs/WWCONHDR/metadata/WWCONHDR%20Business%20Rules.md)
      - [WWCONHDR Call Hierarchy.json](programs/WWCONHDR/metadata/WWCONHDR%20Call%20Hierarchy.json)
      - [frontendRoutes.json](programs/WWCONHDR/metadata/frontendRoutes.json)
    - **plans/**
      - [gitFrontEndImpactedFilesWWCONHDR.json](programs/WWCONHDR/plans/gitFrontEndImpactedFilesWWCONHDR.json)
      - [planFrontendDialog_confirmation_WWCONHDR.md](programs/WWCONHDR/plans/planFrontendDialog_confirmation_WWCONHDR.md)
      - [planFrontendScreen_contract-entry_WWCONHDR.md](programs/WWCONHDR/plans/planFrontendScreen_contract-entry_WWCONHDR.md)
      - [planFrontendScreen_contract-list_WWCONHDR.md](programs/WWCONHDR/plans/planFrontendScreen_contract-list_WWCONHDR.md)
      - [planServiceLayerWWCONHDR.md](programs/WWCONHDR/plans/planServiceLayerWWCONHDR.md)
    - **program/**
      - [WWCONHDR.rpgle](programs/WWCONHDR/program/WWCONHDR.rpgle)
    - **reports/**
      - [business_rules_validation_WWCONHDR.md](programs/WWCONHDR/reports/business_rules_validation_WWCONHDR.md)
      - [validation_WWCONHDR_planFrontendDialog_confirmation_WWCONHDR.md](programs/WWCONHDR/reports/validation_WWCONHDR_planFrontendDialog_confirmation_WWCONHDR.md)
      - [validation_WWCONHDR_planFrontendScreen_contract-entry_WWCONHDR.md](programs/WWCONHDR/reports/validation_WWCONHDR_planFrontendScreen_contract-entry_WWCONHDR.md)
      - [validation_WWCONHDR_planFrontendScreen_contract-list_WWCONHDR.md](programs/WWCONHDR/reports/validation_WWCONHDR_planFrontendScreen_contract-list_WWCONHDR.md)
      - [validation_WWCONHDR_planServiceLayerWWCONHDR.md](programs/WWCONHDR/reports/validation_WWCONHDR_planServiceLayerWWCONHDR.md)
    - **screens/**
      - [WWCONHDR_Confirmation.json](programs/WWCONHDR/screens/WWCONHDR_Confirmation.json)
      - [WWCONHDR_Contract_Entry.json](programs/WWCONHDR/screens/WWCONHDR_Contract_Entry.json)
      - [WWCONHDR_Contract_List.json](programs/WWCONHDR/screens/WWCONHDR_Contract_List.json)
  - **WWCUSTS/**
    - **api/**
      - [openapi.yaml](programs/WWCUSTS/api/openapi.yaml)
    - **metadata/**
      - [WWCUSTS Business Rules.md](programs/WWCUSTS/metadata/WWCUSTS%20Business%20Rules.md)
      - [WWCUSTS Call Hierarchy.json](programs/WWCUSTS/metadata/WWCUSTS%20Call%20Hierarchy.json)
      - [frontendRoutes.json](programs/WWCUSTS/metadata/frontendRoutes.json)
    - **plans/**
      - [gitFrontEndImpactedFilesWWCUSTS.json](programs/WWCUSTS/plans/gitFrontEndImpactedFilesWWCUSTS.json)
      - [planFrontendDialog_confirmation-dialog_WWCUSTS.md](programs/WWCUSTS/plans/planFrontendDialog_confirmation-dialog_WWCUSTS.md)
      - [planFrontendScreen_customer-list-screen-work-with-customers_WWCUSTS.md](programs/WWCUSTS/plans/planFrontendScreen_customer-list-screen-work-with-customers_WWCUSTS.md)
      - [planFrontendScreen_customer-maintenance-screen-add-change-delete-display_WWCUSTS.md](programs/WWCUSTS/plans/planFrontendScreen_customer-maintenance-screen-add-change-delete-display_WWCUSTS.md)
      - [planServiceLayerWWCUSTS.md](programs/WWCUSTS/plans/planServiceLayerWWCUSTS.md)
    - **program/**
      - [WWCUSTS.rpgle](programs/WWCUSTS/program/WWCUSTS.rpgle)
    - **reports/**
      - [business_rules_validation_WWCUSTS.md](programs/WWCUSTS/reports/business_rules_validation_WWCUSTS.md)
      - [validation_WWCUSTS_planFrontendDialog_confirmation-dialog_WWCUSTS.md](programs/WWCUSTS/reports/validation_WWCUSTS_planFrontendDialog_confirmation-dialog_WWCUSTS.md)
      - [validation_WWCUSTS_planFrontendScreen_customer-list-screen-work-with-customers_WWCUSTS.md](programs/WWCUSTS/reports/validation_WWCUSTS_planFrontendScreen_customer-list-screen-work-with-customers_WWCUSTS.md)
      - [validation_WWCUSTS_planFrontendScreen_customer-maintenance-screen-add-change-delete-display_WWCUSTS.md](programs/WWCUSTS/reports/validation_WWCUSTS_planFrontendScreen_customer-maintenance-screen-add-change-delete-display_WWCUSTS.md)
      - [validation_WWCUSTS_planServiceLayerWWCUSTS.md](programs/WWCUSTS/reports/validation_WWCUSTS_planServiceLayerWWCUSTS.md)
    - **screens/**
      - [WWCUSTS_Confirmation_Dialog.json](programs/WWCUSTS/screens/WWCUSTS_Confirmation_Dialog.json)
      - [WWCUSTS_Customer_List_Screen_Work_with_Customers_.json](programs/WWCUSTS/screens/WWCUSTS_Customer_List_Screen_Work_with_Customers_.json)
      - [WWCUSTS_Customer_Maintenance_Screen_Add_Change_Delete_Display_.json](programs/WWCUSTS/screens/WWCUSTS_Customer_Maintenance_Screen_Add_Change_Delete_Display_.json)
  - **XBCCLMSG/**
    - **metadata/**
      - [XBCCLMSG Call Hierarchy.json](programs/XBCCLMSG/metadata/XBCCLMSG%20Call%20Hierarchy.json)
      - [XBCCLMSG Cl Business Rules.md](programs/XBCCLMSG/metadata/XBCCLMSG%20Cl%20Business%20Rules.md)
    - **plans/**
      - [planServiceLayerXBCCLMSG.md](programs/XBCCLMSG/plans/planServiceLayerXBCCLMSG.md)
    - **program/**
      - [XBCCLMSG.clp](programs/XBCCLMSG/program/XBCCLMSG.clp)
    - **reports/**
      - [validation_XBCCLMSG_planServiceLayerXBCCLMSG.md](programs/XBCCLMSG/reports/validation_XBCCLMSG_planServiceLayerXBCCLMSG.md)
- **reports/**
  - [BackendCompilationReport.md](reports/BackendCompilationReport.md)
  - [BackendRuntimeReport.md](reports/BackendRuntimeReport.md)
  - [BackendTestCompilationReport.md](reports/BackendTestCompilationReport.md)
  - [CallPlaceholderValidationReport.md](reports/CallPlaceholderValidationReport.md)
  - [FrontendCompilationReport.md](reports/FrontendCompilationReport.md)
  - [FrontendRuntimeReport.md](reports/FrontendRuntimeReport.md)
  - [ImplementationCheck.md](reports/ImplementationCheck.md)
  - [ItemsForReview.md](reports/ItemsForReview.md)
  - [unsupported_cl_features.md](reports/unsupported_cl_features.md)

