# Unsupported CL Features Report

## Supported and Unsupported Features

### List of supported CL features
These features are supported:
- Environment variables
- Database operations
- Program calls
- File handling (create, read, write, delete)
- Date conversions
- Data manipulations and calculations
- Conditional logic (conditions, loops, etc.)
- Error handling
- Network calls (HTTP requests)
- Subroutines
- Data area operations (CRTDTAARA, CHGDTAARA, RTVDTAARA, DLTDTAARA, ALCOBJ, DLCOBJ)
- GUI operations

### List of unsupported CL features
These features are NOT supported:
- Library management operations
- IBM i Jobs concept
- IBM i Journal concept
- Message files and message related features
- Printer files/reports
- Email sending (SMTP)
- Network file transfer (FTP, SFTP, ...)

## Findings

The following lines contain the unsupported feature keyword for `messagequeue`:
- // unsupported_cl_feature: MessageQueueServiceImpl (message files and message related features)

The following lines contain the unsupported feature keyword for `messagetext`:
- // unsupported_cl_feature: MessageTextServiceImpl (message files and message related features)

