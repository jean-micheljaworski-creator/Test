## Program Overview

### Purpose and Business Context

`RTNMSGTEXT.CLLE` is a small, reusable utility CL program whose sole purpose is to **retrieve the formatted text of a message** from a specific message file and return that text to the calling program. It performs no business calculations of its own and maintains no state — it is a thin wrapper around the OS/400 `RTVMSG` (Retrieve Message) command.

Despite the narrative in the supplied description stating that "a principal function of this program is to make certain calculations then return the values to the calling program," the actual source code contains **no calculation logic whatsoever**. The only operation performed is a single `RTVMSG` call. This discrepancy should be noted: the description does not match the implementation, and the extraction below is based strictly on the source code as required.

### How It's Invoked

The program is called (not submitted/started) as a subroutine-style utility from other programs. Per the provided description, it is called by:
- Customer Detail Maintenance (`CUSTMNT1`)
- Work with Order Details (`WWCONDET`)
- Work with Orders (`WWCONHDR`)
- Work with Customers (`WWCUSTS`)
- Work with Items (`WWITEMS`)

None of these calling programs' source was provided, so the exact call sites, surrounding logic, or how the returned text is subsequently used by each caller **cannot be determined from provided code**.

### Parameters

The program is invoked with exactly two parameters, passed by reference (standard CL `PGM PARM` behavior — the caller's variables are updated in place):

| Parameter | Declared Type/Length | Direction | Purpose |
|---|---|---|---|
| `&MSGID` | `*CHAR LEN(7)` | Input | The 7-character message identifier (e.g. a message ID such as `CPFxxxx` or an application-specific message ID) whose text is to be retrieved. |
| `&MSGTEXT` | `*CHAR LEN(132)` | Output | Returns the retrieved, formatted message text (up to 132 characters) to the caller. |

A commented-out declaration (`DCL VAR(&TEXT) TYPE(*CHAR) LEN(132)`) exists in the source but is never used — this is dead/unused code left over from earlier development and has no effect on program behavior.

### Processing Steps (in order)

1. Program receives `&MSGID` (7 characters) and `&MSGTEXT` (132-character buffer, initially whatever the caller passed in) as parameters.
2. Executes `RTVMSG MSGID(&MSGID) MSGF(XM_AI_DEMO/OEMSGF) MSG(&MSGTEXT)` — this retrieves the message identified by `&MSGID` from the message file `OEMSGF` in library `XM_AI_DEMO`, formats its text (including substitution of any replacement/variable data embedded in the message definition, per standard `RTVMSG` behavior), and places the resulting text into `&MSGTEXT`.
3. Monitors for any escape/error message class via `MONMSG MSGID(CPF0000)`. `CPF0000` is a generic monitor that catches **any** CPF-class error (e.g., message ID not found in the message file, message file not found/not authorized, etc.). No recovery action, retry, or error message is coded after the `MONMSG` — the monitor simply suppresses the error and allows the program to fall through to `ENDPGM` without raising an escape message back to the caller. This means:
   - If `RTVMSG` fails for any reason, `&MSGTEXT` retains whatever value it held when passed in (typically unchanged/unset by this program), and the program ends normally with no indication of failure returned to the caller.
   - There is no business-rule-driven branching, conditional logic, looping, or calculation in this program — the entire logic is a single command attempt with a blanket error trap.
4. Program ends (`ENDPGM`), returning control and the (possibly updated) `&MSGTEXT` parameter to the caller.

### Files, Data Sources, and External Objects Accessed

| Name | Type | Access Mode | Key/Selection Fields | Notes |
|---|---|---|---|---|
| `XM_AI_DEMO/OEMSGF` | Message file (`*MSGF`) | Read (via `RTVMSG`) | Looked up by `&MSGID` (the 7-character message identifier) | This is the only external object the program accesses. No physical/logical database files, display files, or data areas are opened, read, or written anywhere in this program. |

No database files (physical or logical), no display files/screens, and no data areas are referenced anywhere in this source. There is therefore no screen navigation, no record-level I/O, and no persistent data updated by this program.

### Other Programs or Services Called

None. `RTNMSGTEXT.CLLE` does not call any other program, procedure, or service program. It only invokes the IBM i system command `RTVMSG`, which is an operating-system-supplied command (not a user program) used to retrieve message text from a message file object.

### Summary for Reimplementation

For a modern-language rewrite, this program's complete behavior is:
- Accept a 7-character message ID and a 132-character output buffer.
- Look up the message identified by that ID in the message file equivalent to `XM_AI_DEMO/OEMSGF` (this message file's individual message definitions — IDs, text, and any substitution/replacement variables — are external to this program and were not provided; they must be sourced separately, e.g., by exporting the message file content, since they are not part of this CLLE source).
- Return the formatted message text to the caller.
- On any failure to retrieve the message (bad ID, file not found, etc.), silently continue without raising an error and without guaranteeing any particular content in the output buffer (i.e., no explicit default/fallback text is set by this program — whatever the caller supplied in `&MSGTEXT` before the call is left untouched on failure).
- No calculations, no conditional business logic, no database or display file interaction, and no calls to other programs exist in this source despite the high-level description suggesting otherwise.


## How It Works

`RTNMSGTEXT.CLLE` is a non-interactive, batch-style utility program. It has no screens, no files, and no loops — it executes a single linear sequence of steps from entry to `ENDPGM`. It is organized below by that single processing stage, in execution order.

### Entry parameters

- **Parameter list:** The program is invoked with exactly two parameters, in this order: [`&MSGID`](RTNMSGTEXT.CLLE:4) and [`&MSGTEXT`](RTNMSGTEXT.CLLE:4). Both are passed by reference, so the calling program's own variables are updated directly when this program changes them — there is no explicit "return" mechanism beyond CL's standard parameter-passing semantics.
- **`&MSGID` declaration:** Declared as `TYPE(*CHAR) LEN(7)` ([`DCL VAR(&MSGID)`](RTNMSGTEXT.CLLE:9)). This is the input: a 7-character message identifier that tells the program which message to retrieve.
- **`&MSGTEXT` declaration:** Declared as `TYPE(*CHAR) LEN(132)` ([`DCL VAR(&MSGTEXT)`](RTNMSGTEXT.CLLE:11)). This is the output buffer: up to 132 characters of formatted message text are placed here for the caller to use.
- **Unused declaration (dead code):** A commented-out line, `DCL VAR(&TEXT) TYPE(*CHAR) LEN(132)` ([RTNMSGTEXT.CLLE:10](RTNMSGTEXT.CLLE:10)), is present but inactive (it is a comment, not executable). It declares no real variable and has no effect on behavior. It is vestigial, left over from earlier development, and should not be carried into a reimplementation.

### Message retrieval step

- **Retrieve message text:** The program executes [`RTVMSG MSGID(&MSGID) MSGF(XM_AI_DEMO/OEMSGF) MSG(&MSGTEXT)`](RTNMSGTEXT.CLLE:17). This is the one and only functional operation in the program. It looks up the message whose ID matches the 7-character value in `&MSGID` inside the message file `OEMSGF`, qualified to library `XM_AI_DEMO`. The command retrieves that message's defined text, performs standard `RTVMSG` formatting (including substitution of any replacement/variable values that are embedded in the message's own definition in the message file), and writes the resulting formatted text into `&MSGTEXT`, truncating or padding to the field's 132-character length as needed.
- **Source and destination of the data operation:** Source = the message definition identified by `&MSGID` inside message file `XM_AI_DEMO/OEMSGF`. Destination = the `&MSGTEXT` parameter (132 characters), which is passed back to the caller by reference. No intermediate fields or additional transformations are applied — the formatted text from `RTVMSG` is placed directly into `&MSGTEXT` with no further business-logic manipulation.
- **Message file contents not provided:** The actual message definitions (IDs, base text, and any substitution-variable layouts) that live inside `XM_AI_DEMO/OEMSGF` are external to this CL source and were not supplied. Their content **cannot be determined from provided code** and must be obtained separately (e.g., by exporting the message file) for a faithful reimplementation.

### Error handling

- **Blanket error trap:** Immediately after the `RTVMSG` call, [`MONMSG MSGID(CPF0000)`](RTNMSGTEXT.CLLE:18) monitors for any message in the `CPF0000` class — this is a generic catch-all covering essentially any IBM i system/escape error that `RTVMSG` could raise (e.g., the message ID does not exist in the message file, the message file itself is missing, or the caller is not authorized to it).
- **No recovery action coded:** There is no statement following `MONMSG` to handle the trapped error — no retry, no default text assignment, no error message sent back to the caller. When `RTVMSG` fails, the `MONMSG` simply absorbs the error and execution falls straight through to `ENDPGM`.
- **Surprising behavior for a developer relying on the happy path:** On failure, `&MSGTEXT` is NOT set to any explicit fallback or error string by this program. Because `&MSGTEXT` is passed by reference, it retains exactly whatever value the calling program had put into it before the call (commonly blanks, but this depends entirely on the caller). The program also does not signal failure in any way — it ends normally (no escape message, no non-zero indicator, no error return code) regardless of whether `RTVMSG` succeeded or failed. A caller that assumes `&MSGTEXT` always contains valid retrieved text after calling this program would be wrong if the message ID was invalid or the message file was inaccessible.

### Program end

- **Normal termination:** [`ENDPGM`](RTNMSGTEXT.CLLE:21) is reached unconditionally — whether `RTVMSG` succeeded or was trapped by `MONMSG`, there is exactly one exit path. Control returns to the caller with `&MSGID` unchanged and `&MSGTEXT` either holding the freshly retrieved/formatted message text (success case) or its original incoming value (failure case).

### Discrepancy between description and code

- The supplied program description states that "a principal function of this program is to make certain calculations then return the values to the calling program." No calculation logic of any kind exists in the source — no arithmetic, no conditional branching beyond the single error monitor, and no looping. The entire executable behavior is: retrieve one message's text via `RTVMSG`, trap any error silently, and end. This mismatch between the narrative description and the actual source should be carried forward as a note for the reimplementation team: implement only what the code does, not what the description implies.


# RTNMSGTEXT.CLLE — Business Logic Extraction

## Program Purpose

`RTNMSGTEXT.CLLE` is a shared utility program that looks up the text of a message by its message identifier and returns that text to the calling program. It is called by [`CUSTMNT1`](RTNMSGTEXT.CLLE:1), [`WWCONDET`](RTNMSGTEXT.CLLE:1), [`WWCONHDR`](RTNMSGTEXT.CLLE:1), [`WWCUSTS`](RTNMSGTEXT.CLLE:1), and [`WWITEMS`](RTNMSGTEXT.CLLE:1) to centralize retrieval of standard message text rather than having each caller duplicate the message-lookup logic.

## Processing Logic

1. The program receives two parameters from the caller: a message identifier (`&MSGID`) and a message text buffer (`&MSGTEXT`) — see [`PGM PARM(&MSGID &MSGTEXT)`](RTNMSGTEXT.CLLE:4).
2. It issues [`RTVMSG`](RTNMSGTEXT.CLLE:17) against the message file `XM_AI_DEMO/OEMSGF`, using the caller-supplied `&MSGID` as the key, and places the retrieved message text into `&MSGTEXT`.
3. A generic error monitor [`MONMSG MSGID(CPF0000)`](RTNMSGTEXT.CLLE:18) traps any CPF-class error raised by the `RTVMSG` command (for example, the message ID not existing in the message file) and takes no explicit recovery action — the program simply falls through to `ENDPGM`.
4. If the `RTVMSG` call fails and is trapped by the monitor, `&MSGTEXT` is left unchanged from whatever value it held on entry (since CL does not clear parameters automatically, the returned value in that case depends on what the caller passed in, which is typically blanks if the caller initialized the field before the call).
5. The program ends ([`ENDPGM`](RTNMSGTEXT.CLLE:21)) and control, along with the (possibly updated) `&MSGTEXT` value, returns to the caller.

## Data Value Mappings

### Field: `&MSGID`

- **(any valid message ID present in `XM_AI_DEMO/OEMSGF`)** — *Successful lookup key*

  When `&MSGID` matches an existing message identifier in the `XM_AI_DEMO/OEMSGF` message file, `RTVMSG` succeeds and populates `&MSGTEXT` with that message's text.

- **(message ID not found in `XM_AI_DEMO/OEMSGF`, or any other CPF error)** — *Failed lookup*

  If the message ID does not exist in the message file (or another CPF-class error occurs during retrieval), the `MONMSG MSGID(CPF0000)` handler intercepts the error and the program ends without raising an error back to the caller; `&MSGTEXT` is not populated by this call.

## Business Constants

- **Message file name/library** — `XM_AI_DEMO/OEMSGF` — *This is the single, hardcoded source message file that all callers' message text is retrieved from.*
  If this value changes, the program would look up message IDs in a different message file, and any message ID not present there would silently fail to return text (caught by the `CPF0000` monitor) even if it existed in the original file.

- **Error monitor scope** — `MSGID(CPF0000)` — *`CPF0000` is the generic/base message ID that monitors for any message in the CPF class (all standard IBM i system escape/diagnostic messages), used here to catch any failure from `RTVMSG` without distinguishing the specific error.*
  If this were narrowed to a specific message ID (e.g., only "message not found"), other unexpected CPF errors from `RTVMSG` would no longer be trapped and would instead propagate as an unhandled error to the caller.

## Field Constraints

### Field: `&MSGID`

- **length** — *Declared as `TYPE(*CHAR) LEN(7)` — see [`DCL VAR(&MSGID) TYPE(*CHAR) LEN(7)`](RTNMSGTEXT.CLLE:9).*
  The message identifier must be exactly 7 characters (the standard IBM i message ID format: a prefix plus a numeric suffix), since the field is fixed-length.

### Field: `&MSGTEXT`

- **length** — *Declared as `TYPE(*CHAR) LEN(132)` — see [`DCL VAR(&MSGTEXT) TYPE(*CHAR) LEN(132)`](RTNMSGTEXT.CLLE:11).*
  The returned message text is limited to 132 characters; any retrieved message text longer than this would be truncated by `RTVMSG` when placed into this variable.

- **initialization** — *No explicit initial value is assigned to `&MSGTEXT` in this program; its value is determined entirely by the outcome of the `RTVMSG` call.*
  If `RTVMSG` fails and is trapped by the `CPF0000` monitor, `&MSGTEXT` retains whatever value was passed in by the calling program rather than being reset or cleared, so the calling program's own initialization of this parameter before the call determines the fallback behavior.


# RTNMSGTEXT.CLLE — Business Logic Extraction

## Program Overview

RTNMSGTEXT is a utility CL program whose sole purpose is to retrieve the formatted text of a message identified by a message ID, from a specific message file, and return that text to the caller. It performs no screen interaction, no file I/O against application/business data, and no calculations beyond the single system-provided message retrieval operation.

The program is called by: Customer Detail Maintenance ([`CUSTMNT1`](RTNMSGTEXT.CLLE:1)), Work with Order Details ([`WWCONDET`](RTNMSGTEXT.CLLE:1)), Work with Orders ([`WWCONHDR`](RTNMSGTEXT.CLLE:1)), Work with Customers ([`WWCUSTS`](RTNMSGTEXT.CLLE:1)), and Work with Items ([`WWITEMS`](RTNMSGTEXT.CLLE:1)). These calling programs presumably use RTNMSGTEXT to translate an internal message ID into human-readable text for display to the user (e.g., for error or status messages), though that downstream usage is outside this program's own source and cannot be further detailed from the code provided here.

## Parameters

The program is invoked with two parameters, declared in [`PGM PARM(&MSGID &MSGTEXT)`](RTNMSGTEXT.CLLE:4):

- `&MSGID` — input parameter, declared `TYPE(*CHAR) LEN(7)` ([`DCL VAR(&MSGID)`](RTNMSGTEXT.CLLE:9)). This is the 7-character message identifier (e.g., an IBM i message ID such as `USR1234`) whose text is to be retrieved. The caller must supply this value; the program does not validate its format or content before use.
- `&MSGTEXT` — output parameter, declared `TYPE(*CHAR) LEN(132)` ([`DCL VAR(&MSGTEXT)`](RTNMSGTEXT.CLLE:11)). On return, this field holds the retrieved, formatted message text (up to 132 characters) corresponding to `&MSGID`. If retrieval fails, this field is left as whatever the RTVMSG operation set it to (see Error Handling below) — the program does not explicitly clear or default it on failure.

A commented-out, unused declaration ([`/* DCL VAR(&TEXT) TYPE(*CHAR) LEN(132) */`](RTNMSGTEXT.CLLE:10)) exists in the source but has no effect on program behavior; it is dead code and can be omitted from a reimplementation.

## Core Business Logic

1. The program retrieves the message text for the message identified by `&MSGID` from a hardcoded message file: `XM_AI_DEMO/OEMSGF` (library `XM_AI_DEMO`, message file `OEMSGF`). This is accomplished via a single `RTVMSG` (Retrieve Message) command: [`RTVMSG MSGID(&MSGID) MSGF(XM_AI_DEMO/OEMSGF) MSG(&MSGTEXT)`](RTNMSGTEXT.CLLE:17).
2. The message file name and library (`XM_AI_DEMO/OEMSGF`) are hardcoded business parameters — they are not passed in as parameters and are not derived from any data area, configuration file, or other lookup. Any reimplementation must treat this specific message file as the fixed source of all message text this program can return.
3. The retrieved message text is placed directly into the `&MSGTEXT` output parameter, which is then implicitly returned to the caller when the program ends (CL parameters are passed by reference, so the caller's variable is updated in place).
4. No other calculation, transformation, conditional logic, or branching exists in this program. There is no looping, no record-level database access, and no data area access.
5. The program ends unconditionally after the single retrieval attempt via [`ENDPGM`](RTNMSGTEXT.CLLE:21). There is no explicit `*INLR` or `RETURN` concept in CL — control simply returns to the caller once `ENDPGM` is reached.

## User Interface

This program has no user interface. It performs no display file operations (no EXFMT/WRITE/READ against any screen), presents no screens, and has no interactive component. It is a non-interactive utility program invoked by other programs to obtain message text.

## Error Handling

- `CPF0000` — *Generic/catch-all escape or status message monitor*
  This is a monitor for the entire class of CPF escape messages (`CPF0000` is the generic "monitor all CPF messages" pattern in CL), placed via [`MONMSG MSGID(CPF0000)`](RTNMSGTEXT.CLLE:18) immediately after the `RTVMSG` command. It is designed to trap any error that the `RTVMSG` command could raise — the most likely real-world case being that `&MSGID` does not exist in message file `XM_AI_DEMO/OEMSGF` (which would normally raise an escape message such as `CPF2451` or similar "message not found" condition from `RTVMSG`), or that the message file itself cannot be found/accessed.
  Because the `MONMSG` has no associated recovery action (no `EXEC` group, no `GOTO`, no command following it), the practical effect of this line is simply to **prevent the program from abending/escaping** when `RTVMSG` fails — the error is silently swallowed. Program execution then falls through to [`ENDPGM`](RTNMSGTEXT.CLLE:21) and the program ends normally (no error return code or failure indicator is set for the caller).
  Consequence for the caller: if `RTVMSG` fails, `&MSGTEXT` is **not updated** by this program (it retains whatever value the caller passed in, since CL parameters are passed by reference and the failed `RTVMSG` does not write to `&MSGTEXT`). A modern reimplementation must replicate this behavior: on lookup failure, return/leave the output message-text field unchanged (or explicitly decide what default empty/blank value to use, since the legacy behavior depends on whatever the caller initialized the field to before calling this program) rather than raising an exception back to the caller, since the legacy program never surfaces the failure as an error to its caller.
  Resolution: the calling program is responsible for noticing that `&MSGTEXT` was not populated as expected (e.g., it still contains blanks or its original pre-call value) and handling that condition itself; this program provides no error code, return status, or flag parameter indicating success or failure of the message retrieval.