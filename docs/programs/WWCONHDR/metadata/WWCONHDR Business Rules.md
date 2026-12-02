## Program Overview

### Purpose and business context

`WWCONHDR` is the "Work with Orders" (Contract Header maintenance) program. It provides interactive, subfile-based maintenance of contract/order header records stored in `CONHDR`, for a single customer at a time. It is invoked from `WWCUSTS` ("Work with Customers") when a user drills into a specific customer's contracts/orders. From this screen the user can:

- Browse the list of contracts/orders belonging to the customer (a scrolling subfile).
- Search the list for a specific contract number (the `LOCATE` field, presented as a Search feature).
- Add a new contract header (`ADDREC`).
- Change an existing contract header (`CHGREC`).
- Display (view only) an existing contract header (`DSPREC`).
- Delete an existing contract header (`DELREC`).
- Drill into a contract's line/detail records by calling `WWCONDET` ("Work with Order Details"), either from a subfile-selection option or from the detail screen itself (`ZLINES`).
- Use field prompting (via a Prompt action) on the Customer, Status, and Representative fields to look up valid values via helper selection programs.

### Invocation

The program is called with a single parameter:

- `SWBCCD` (11A) — the customer/debtor number to work with. On entry this is copied into `XWBCCD`, which becomes the first part of the subfile positioning key and stays fixed as the "current customer" for the life of the program invocation; `XWORDN` (the contract number) is initialized to zero so the subfile is built starting from the customer's first contract.

There is no indication in the provided source of any other invocation path, data area usage, or batch/trigger invocation — the program is interactive only (workstation device file `WCONHDRD`, device type `WORKSTN`).

### Major processing steps (in order)

1. **Initialization (`*INZSR`)** — Receives `SWBCCD`, seeds `XWBCCD`/`XWORDN`, turns on indicator `*IN32` (message-subfile related), sets `ZZPGM` to `'WWCONHDR'` (used when retrieving message text / identifying the issuing program), and builds today's date as a `YYYY-MM-DD` string: `MOVE *DATE ZZDATE` combined with `*YEAR`→`ZYR`, literal `'-'`→`FILLR1`, `*MONTH`→`ZMTH`, literal `'-'`→`FILLR2`, `*DAY`→`ZDAY`, all overlaying a 10-byte field `ZDATE` (positions 1-10) inside an `INZ` data structure. This composed `ZDATE` value is later used to default the contract date (`XWDLDT`) when adding a new contract.
2. **Mainline lookups** — Three sequential keyed `CHAIN` operations, all sharing the same result indicator `*IN99` (a generic "not found" flag that is overwritten by whichever operation used it most recently):
   - `XWBCCD CHAIN CUSTS` — validates the incoming customer exists and loads its `CUSTS` record (including `CUSNO`, the prospect number, and `PERSON`, renamed via the I-spec to `PERCUS`, the customer's assigned representative code).
   - `CUSNO CHAIN CUSFL3` — using the prospect number just retrieved, loads the matching `CUSF` record (via the `CUSFL3` logical) for extended customer/prospect details.
   - `PERCUS CHAIN SLMEN` — loads the representative's name (`PNAME`) for the customer's assigned rep, then `MOVEL PNAME SNAME` copies it into a screen field `SNAME` (presumably a header display field; `SNAME` is not defined in any of the provided file descriptions).
   Because `*IN99` is shared, its value when the main loop is first entered reflects only the outcome of the last of these three chains (the `SLMEN` chain).
3. **Build the subfile** — `EXSR SFLWRT` populates the subfile with all `CONHDR` records for the current customer (see "Subroutine logic" below).
4. **Main display loop** (`DOWEQ`/`ANDEQ` on `*IN03` and `*IN12`, i.e. runs while neither the Exit action nor the Cancel action has been triggered):
   - Resets the `LOCATE` field (used for the Search feature) to zero, writes the title format `ZZTR01`, conditionally writes the message-subfile-control format `ZZMC01` (conditioned on `*IN99` as described above), then `EXFMT ZZCT01` to display the subfile control screen and read the user's response.
   - Calls `XBCCLMSG` to clear the program message queue after every screen display.
   - If the Exit action or the Cancel action was triggered, leaves the loop immediately (ends the program).
   - If the user entered a value into the `LOCATE` field (Search), that value is used as the search term moved into `XWORDN`, the subfile is rebuilt filtered to show matching contracts (`EXSR SFLWRT`), and processing iterates back to the top of the loop without further action.
   - Otherwise, if a command key flagged by indicator `*IN28` was pressed, `EXSR CMDKEY` is run; else `EXSR ZSELEC` processes any subfile row selections the user entered.
   - If any change was flagged (`SFLCHG = '1'`), the `LOCATE` field (Search) is reset to zero and the subfile is rebuilt again (`EXSR SFLWRT`) so the list reflects the change.
5. **Program end** — Sets `*INLR = '1'` and returns.

### Subroutine logic summary

- **`SFLWRT`** (build/refresh subfile for the current customer): Clears the subfile (turns on indicator `74`, turns off `71`/`72`/`31`, writes `ZZCT01`), then does a keyed `SETLL` on `CONHDRL1` using key list `KEY01` (`XWBCCD`, `XWORDN`) and reads forward with `XWBCCD READE CONHDRL1` (indicator `31` = no more matches for this customer). Because this is a keyed positioning read followed by `READE`, the record matching the exact key (if any) is consumed by the `SETLL`/first `READE` pair and the loop that follows processes only the records **after** that point — the initially-positioned record itself is not re-read inside the loop. For each record read, `SFLRRN` is incremented, the selection field `DSSEL` is cleared, and the row is written to subfile format `ZZSF01`. After the loop, if the subfile has at least one row and no change was already pending, the cursor/position field `SHWREC` is reset to 1; `SHWREC` is then clamped back into the valid range `[1, SFLRRN]` if it falls outside it. Indicator `*IN71` (subfile-display control) is turned on only when `SFLRRN > 0`, otherwise turned off — this means the subfile display is only shown when it is non-empty (replacing older logic, per an in-source comment dated 27/09/10, that unconditionally turned the indicator on). Indicator `*IN72` is always turned on at the end of this routine.
- **`ZSELEC`** (process subfile row selections): Reads changed subfile rows one at a time (`READC`, indicator `35` = no more). For each selected row, dispatches on the option code `DSSEL`: `'2'` = Change (`CHGREC`), `'4'` = Delete (`DELREC`), `'5'` = Display (`DSPREC`), `'7'` = Lines (clears `XWG4TX` then `ZLINES`). After handling, `DSSEL` is cleared and the row is rewritten (`UPDATE ZZSF01`) before reading the next changed row. `SFLCHG` is set to `'1'` as soon as any row is being processed. At the end, `*IN12` is reset to `'0'`.
- **`CMDKEY`** (command-key dispatch from the main screen): Only reacts to indicator `*IN06` (the Add action); when on, it runs `ADDREC`, repositions the subfile cursor to the top (`SHWREC = 1`), and flags `SFLCHG = '1'`. The mainline only calls `CMDKEY` when `*IN28` (a generic command-action indicator) is on; what other actions `*IN28` might represent cannot be determined from the provided source (the display file DDS was not supplied).
- **`ZLINES`** (drill into contract detail lines): Re-chains `CONHDR` by `XWORDN` without locking (`CHAIN(N)`, indicator `36`). If found (`*IN36 = '0'`), calls `WWCONDET`, passing `XWORDN` (contract number), `XWBCCD` (customer number), and `XWG4TX` (a text/title work field).
- **`ADDREC`** (add a new contract header): Sets mode indicators (`*IN34='0'`, `*IN36='1'`, `*IN37='0'`), sets the action-description field `ACTDSP` to `'ADDITION'`, clears `XWCREF`/`XWG4TX`, defaults the contract date `XWDLDT` from `ZDATE` (today, built at init), defaults status `XWSTAT` to `'01'` and looks it up in `ORDSTS` — if not found, shows the description as all dashes. Clears representative (`PERSON`/`PNAME`), amount (`XWTAMT`), addresses (`XWADD1`-`XWADD4`), postcode (`XWPCDE`), country (`XWCNTR`), and the contract number (`XWORDN`) itself, so the user must key the new contract number manually (there is no automatic number generation visible in the source). A line clearing `XWCUSN` is commented out in the source and therefore not executed (dead code). The routine then loops displaying the entry format `ZZFT01` until the user exits/cancels or validation passes: each pass clears the message queue, resets error indicators, handles the Prompt action (`SRPROM`) and the Lines action (`ZLINES`) requests, then calls `VALIDT`; if validation fails the error text is shown and the screen is redisplayed, otherwise the loop ends. If the user didn't exit/cancel, a confirmation screen `ZZCNF1` is shown; if still not exited/cancelled, the new record is written to `CONHDR` (`WRITE CONHDRR`); a write failure (indicator `99`) shows message `Y2U0004`.
- **`DSPREC`** (view a contract, no changes saved): Sets mode indicators (`*IN34='1'`, `*IN36='0'`, `*IN37='0'`), `ACTDSP = ' DISPLAY'`. Re-chains `CONHDR` by `XWORDN` without locking, with two result indicators: `99` = record not found, `66` = an I/O error occurred. If not found, message `OES0115` is shown. If an I/O error occurred, the file-status field `FILESTS` (from `INFDS(FILEDS)`, positions 11-15 of the file feedback area) is checked for value `1218`; if equal, message `Y3U9999` is shown (record in use by another job), otherwise a generic I/O error message `OEM0004` is shown. If the record was read successfully and no error occurred, the status description (`XWSDSC`, via `ORDSTS`) and representative name (`PNAME`, via `SLMEN`) are defaulted to all dashes if their respective codes are not found. The screen loop (`ZZFT01`) then runs until exit/cancel/not-found/IO-error, handling the Prompt and Lines actions as above, but with no `VALIDT` call and no write-back, since this is view-only. Finally `SHWREC` is set to the current `SFLRRN` value (repositioning the subfile cursor).
- **`CHGREC`** (change a contract): Same structure as `DSPREC` for the initial chain/lookup/error handling (`*IN34='0'`, `*IN36='0'`, `*IN37='0'`, `ACTDSP = ' UPDATE '`), but the entry loop also calls `VALIDT` and only proceeds past it when validation passes. If the user confirms (via `ZZCNF1`) without exiting/cancelling: current edited field values are preserved (`SAVEDATA` copies them to shadow `Z*` fields), `CONHDR` is re-chained by `XWORDN` *with* a lock to refresh/verify the record and establish the update lock, and if that re-chain succeeds without error, the preserved values are written back over the freshly-read record (`RESTOREDATA`) before `UPDATE CONHDRR` is issued. An update failure shows message `Y2U0007`. `SHWREC` is reset to `SFLRRN` at the end.
- **`DELREC`** (delete a contract): Sets `*IN34='1'`, `*IN36='0'`, `*IN37='1'`, `ACTDSP = ' DELETE '`. Same initial chain/lookup/error handling as `DSPREC`/`CHGREC`. The entry loop runs (showing `ZZFT01`, handling the Prompt and Lines actions) until the user exits/cancels or indicator `*IN23` is on, at which point the loop is explicitly left. Only when `*IN23` is on does the routine proceed to show the confirmation screen `ZZCNF1`; if the user did not exit/cancel there, `CONHDR` is re-chained by `XWORDN` (with lock) and, if still found with no error, `DELETE CONHDRR` is issued. Notably, unlike `ADDREC`/`CHGREC`, no message is retrieved or displayed if this `DELETE` operation itself fails — the source contains no error-handling block following the `DELETE` statement. `SHWREC` is reset to `SFLRRN` at the end. The exact action represented by `*IN23` cannot be determined without the display file source.
- **`VALIDT`** (field validation, used by `ADDREC` and `CHGREC`, structured as a single-pass loop used purely to short-circuit on the first error via `LEAVE`):
  1. Contract number `XWORDN` must not be zero (message `OEM0010`, sets `*IN40`).
  2. When adding (`*IN36 = '1'`), the contract number must not already exist in `CONHDR` (`SETLL` check; message `Y2U0003`, sets `*IN40`).
  3. Customer number `XWBCCD` must exist in `CUSTS` (message `OEM0002`, sets `*IN41`).
  4. Status code `XWSTAT` must exist in `ORDSTS` (message `OEM0019`, sets `*IN42`).
  5. Representative code `PERSON` must exist in `SLMEN` (message `OEM0023`, sets `*IN43`).
  Any failure sets `*IN99` on and retrieves the corresponding message text via `RTNMSGTEXT` into `ERRMSG`, then leaves the loop immediately (subsequent checks are skipped).
- **`SRPROM`** (Prompt-action field dispatch): Branches on a field-name field `SFIELD` (presumably set by the display file to indicate which field the cursor was on when the Prompt action was triggered): `'XWBCCD'` → calls `CUSTSSEL` (customer lookup, passing/returning `XWBCCD`/`XWG4TX`); `'XWSTAT'` → calls `ORDSTSEL` (status lookup, passing/returning `XWSTAT`/`XWSDSC`); `'PERSON'` → calls `SLMENSEL` (representative lookup, passing/returning `PERSON`/`PNAME`).
- **`SAVEDATA`/`RESTOREDATA`**: Copy the 13 contract header working fields (`XWORDN`, `XWBCCD`, `XWCREF`, `XWDLDT`, `XWSTAT`, `PERSON`, `XWTAMT`, `XWADD1`, `XWADD2`, `XWADD3`, `XWADD4`, `XWPCDE`, `XWCNTR`) to/from shadow fields `ZWORDN`, `ZWBCCD`, `ZWCREF`, `ZWDLDT`, `ZWSTAT`, `ZPERSON`, `ZWTAMT`, `ZWADD1`-`ZWADD4`, `ZWPCDE`, `ZWCNTR` (declared via `*LIKE DEFINE`). This exists solely so that `CHGREC` can re-chain `CONHDR` under lock (which overwrites the in-memory record with the on-disk image) without losing the user's edits — the edits are saved before the re-chain and restored immediately after.
- **`DSPSCN`**: A subroutine is defined (writes `ZZMC01`, does `EXFMT ZZFT01`, clears messages, and dispatches the Prompt and Lines actions) but is never invoked anywhere in the provided source (no `EXSR DSPSCN` call exists). This is dead code.

### Files, databases, and data sources

| Name | Type | Access mode | Key fields | Notes |
|---|---|---|---|---|
| `WCONHDRD` | Display file (workstation device, `CF E`) | Read/Write (interactive) | n/a | DDS source was not provided among the workspace files, so exact field lists, record-level keywords, and indicator wiring for record formats `ZZTR01`, `ZZMC01`, `ZZCT01`, `ZZSF01`, `ZZFT01`, `ZZCNF1` cannot be determined from provided code beyond what is inferable from the RPG logic. Known formats: `ZZTR01` (title, write-only), `ZZMC01` (message subfile control, write-only), `ZZCT01` (subfile control record; contains the subfile via `SFILE(ZZSF01:SFLRRN)`; read/write via `EXFMT`), `ZZSF01` (subfile detail row; written during `SFLWRT`, read via `READC` in `ZSELEC`; known field `DSSEL`, the row selection/option code), `ZZFT01` (header add/change/display/delete entry format; read/write via `EXFMT`), `ZZCNF1` (confirmation format; read/write via `EXFMT`). |
| `CONHDR` | Physical file (Contract Header) | Update/Add, keyed (`UF A E`) | `XWORDN` (contract number) | Record format `CONHDRR`. Direct keyed `CHAIN` (with and without lock) for lookup/display/change/delete; `WRITE` to add; `UPDATE` to save changes; `DELETE` to remove. File feedback captured via `INFDS(FILEDS)`, with the file-status subfield `FILESTS` at positions 11-15, used to detect status `1218` (record locked by another job). |
| `CONHDRL1` | Logical file over `CONHDR` | Input only, keyed (`IF E K DISK`) | `XWBCCD`, `XWORDN` (composite) | Record format renamed from `CONHDRR` to `CONHDR2` in this program (`RENAME` keyword), though the program only operates on it via the file name `CONHDRL1` (no reference to the renamed format name appears in the C-specs). Used exclusively to drive the subfile build in `SFLWRT`: positioned via `SETLL` on the composite key, then read forward with `READE` to return all contracts for the current customer. |
| `CUSTS` | Physical file (Customer) | Input only, keyed (`IF E K DISK`) | `XWBCCD` (customer number) | Validates the customer passed into the program and supplies `CUSNO` (prospect number) and the customer's rep code (field `PERSON`, renamed via I-spec to `PERCUS`) at startup; also used in `VALIDT` to confirm the customer number entered on the header screen is valid. |
| `CUSFL3` | Logical file over `CUSF` | Input only, keyed, unique (`IF E K DISK`) | `CUSNO` (prospect number) | Chained once at program start using the `CUSNO` obtained from the `CUSTS` lookup, to retrieve the matching `CUSF` record for extended customer/prospect details. |
| `SLMEN` | Physical file (Salesperson/Representative) | Input only, keyed (`IF E K DISK`) | `PERSON` (representative code) | Used to retrieve/validate representative names (`PNAME`): for the customer's default rep at startup, for the contract's assigned rep in `DSPREC`/`CHGREC`/`DELREC` and `VALIDT`, and as the target of the `SLMENSEL` prompt program. |
| `ORDSTS` | Physical file (Order/Contract Status) | Input only, keyed (`IF E K DISK`) | `XWSTAT` (status code) | Used to retrieve/validate the status description (`XWSDSC`): defaulting in `ADDREC`, validating in `VALIDT`, defaulting descriptions in `DSPREC`/`CHGREC`/`DELREC`, and as the target of the `ORDSTSEL` prompt program. |
| `CUSF` | Physical file (Prospect/Customer detail) | Not opened directly | n/a | Underlying file for the `CUSFL3` logical; this program accesses it only through `CUSFL3`. Provided for field/structure reference. |

No data areas are referenced anywhere in the provided source (the initialization subroutine builds its date fields purely from the RPG `*DATE`/`*YEAR`/`*MONTH`/`*DAY` special words, not from a data area).

### Other programs called

| Program | How called | Parameters passed | Purpose |
|---|---|---|---|
| `XBCCLMSG` | `CALL 'XBCCLMSG'` | none | Clears the program's message queue; called after every screen display (`EXFMT`) throughout the mainline and the `ADDREC`/`DSPREC`/`CHGREC`/`DELREC` entry loops. |
| `RTNMSGTEXT` (invoked via constant `RTNMTX`) | `CALL RTNMTX` | `MSGID` (7A, in), `ERRMSG` (132A, out) | Given a message identifier, returns formatted message text; used throughout for building the error/status message (`ZMSAGE`) shown to the user — e.g. record not found, record locked, validation errors, write/update failures. |
| `CUSTSSEL` | `CALL 'CUSTSSEL'` | `XWBCCD` (11A, in/out), `XWG4TX` (40A, in/out) | Customer selection/lookup window, invoked from `SRPROM` when the Prompt action is triggered with the cursor on the customer field; returns the chosen customer number and name. |
| `ORDSTSEL` | `CALL 'ORDSTSEL'` | `XWSTAT` (2A, in/out), `XWSDSC` (20A, in/out) | Status-code selection/lookup window, invoked from `SRPROM` when the Prompt action is triggered with the cursor on the status field; returns the chosen status code and description. |
| `SLMENSEL` | `CALL 'SLMENSEL'` | `PERSON` (3A, in/out), `PNAME` (34A, in/out) | Salesperson/representative selection/lookup window, invoked from `SRPROM` when the Prompt action is triggered with the cursor on the representative field; returns the chosen rep code and name. |
| `WWCONDET` | `CALL 'WWCONDET'` | `XWORDN` (contract number, in), `XWBCCD` (customer number, in), `XWG4TX` (40A, in/out) | "Work with Order Details" — drills into the line/detail records for the given contract; invoked from `ZLINES`, which is itself triggered either by subfile option `'7'` (`ZSELEC`) or by a Lines action (indicator `*IN07`) from any of the header entry screens. |

The program itself is invoked by `WWCUSTS` ("Work with Customers"), per the supplied description, passing the customer/debtor number as the sole entry parameter.

### Notable gaps / things that cannot be fully determined from provided code

- The display file `WCONHDRD` DDS source was not included in the provided files. All screen-field lists, attribute/indicator conditioning, and exact record-format layouts referenced here (`ZZTR01`, `ZZMC01`, `ZZCT01`, `ZZSF01`, `ZZFT01`, `ZZCNF1`) are inferred only from how the RPG program writes/reads them; anything not evidenced in the RPG (e.g., full field lists, protect/edit attributes, action-to-indicator mapping) cannot be determined from provided code.
- The exact action(s) represented by indicators `*IN04` (Prompt), `*IN06`/`*IN28` (Add/command-action dispatch), `*IN07` (Lines), `*IN23` (delete-confirm trigger in `DELREC`), and `*IN40`-`*IN43` (field-level validation flags) cannot be confirmed beyond their structural role in the RPG, since the DDS source that would define their key/action assignments was not provided.
- `DELREC` contains no message retrieval or error display if the `DELETE CONHDRR` operation itself fails — this is as found in the source, not an omission in this summary.
- The commented-out `CLEAR XWCUSN` line in `ADDREC` is dead code and has no runtime effect.
- The `DSPSCN` subroutine is defined but never called anywhere in the provided source; it is dead code.
- The description provided lists subsidiary-function labels for the called programs (e.g. "Return message text(CUSTSSEL)" and "Work with Items(ORDSTSEL)") that do not match the behavior observed in the source code (`CUSTSSEL` performs customer selection/lookup, not message-text return; `ORDSTSEL` performs status-code selection/lookup, not item maintenance). The program-call purposes documented above follow the behavior evidenced in the source code, which is treated as authoritative over the mismatched labels in the description.
- Field `SNAME` (target of `MOVEL PNAME SNAME` in the mainline) and field `SFIELD` (tested in `SRPROM`) are referenced in the RPG but not defined in any of the provided file descriptions; their declared sizes/origins cannot be determined from provided code (they are presumably display-file-only fields).


## How It Works

### Indicator reuse — a note that applies throughout

Indicator `*IN99` is used as a generic result/exception indicator by a very large number of unrelated operations in this program: every `CHAIN` against `CUSTS`, `ORDSTS`, `SLMEN`, and `CONHDR`; the `SETLL` duplicate-check in [`VALIDT`](WWCONHDR.RPGLE:567); the subfile-clear `WRITE ZZCT01` in [`SFLWRT`](WWCONHDR.RPGLE:97); the per-row `WRITE ZZSF01` in the same subroutine; and the `WRITE`/`UPDATE`/`DELETE` exception checks in [`ADDREC`](WWCONHDR.RPGLE:231), [`CHGREC`](WWCONHDR.RPGLE:371), and [`DELREC`](WWCONHDR.RPGLE:469). Because the same indicator is reused, its value at any later test reflects only whichever of these operations most recently set it — not a dedicated "has error" flag. This matters specifically for the main-loop conditional write of `ZZMC01` described below: it is **not** a simple "show error" check tied to one specific condition, but is on whenever the last *IN99-setting operation left it on. Each place `*IN99` (or any other reused indicator) is tested below is described based on what last set it in that code path; the same indicator is not re-explained as "unused" elsewhere, since it is in continuous, multi-purpose use.

Indicator `*IN36` is similarly dual-purpose: in [`ADDREC`](WWCONHDR.RPGLE:231)/[`DSPREC`](WWCONHDR.RPGLE:304)/[`CHGREC`](WWCONHDR.RPGLE:371)/[`DELREC`](WWCONHDR.RPGLE:469) it is set explicitly as an "adding a new contract" mode flag (`'1'` only in `ADDREC`), and is tested as that mode flag inside [`VALIDT`](WWCONHDR.RPGLE:586). But inside [`ZLINES`](WWCONHDR.RPGLE:216) it is reused as the not-found result indicator of `XWORDN CHAIN(N) CONHDR`. If the user triggers the Lines action (tested as `*IN07`) while still inside the `ADDREC` or `CHGREC` entry loop, `ZLINES` runs before `VALIDT` in that same pass and overwrites `*IN36` with the chain's found/not-found result — clobbering the mode flag `VALIDT` is about to test. In practice this happens to still work correctly, because during an add the new contract number normally does not yet exist in `CONHDR` (so the chain sets `*IN36` on, coincidentally matching "adding" `='1'`), and during a change the contract does exist (so the chain sets `*IN36` off, coincidentally matching "not adding" `='0'`) — but this is a coincidence of the data, not a guarantee, and a modern re-implementation should use two separate flags rather than relying on this overlap.

### Program start (before any screen is shown)

- **Entry parameter:** The program receives one parameter, `SWBCCD` (11A), the customer/debtor number. It is copied into `XWBCCD`, which is used as the fixed "current customer" key for the whole invocation. `XWORDN` (contract number) is initialized to `*ZEROS` so the subfile build starts from the beginning of this customer's contracts.
- **Today's date build:** An `INZ` data structure overlays a 10-byte field `ZDATE` with `ZYR` (positions 1-4), a literal `-` in `FILLR1` (position 5), `ZMTH` (positions 6-7), a literal `-` in `FILLR2` (position 8), and `ZDAY` (positions 9-10). At init, `*YEAR`→`ZYR`, `*MONTH`→`ZMTH`, `*DAY`→`ZDAY` are moved in, producing `ZDATE` = today's date as `YYYY-MM-DD` (10 characters). This value is later used only to default `XWDLDT` when adding a new contract.
- **Customer data lookups (mainline, before the subfile is built):**
  - `XWBCCD CHAIN CUSTS` (indicator `99`): loads the `CUSTSR` record for the current customer. Because `CUSTS` is externally described, this chain populates **all** `CUSTSR` subfields under their original names, including `CUSNO` (prospect number) and `XWG4TX` (customer name, 40A) — `XWG4TX` is not a program-local work field, it is literally the `CUSTS` file's "Name" field, and this chain is one of several places that assigns it (others are `SRPROM`'s call to `CUSTSSEL`, and explicit `CLEAR`s in `ADDREC`). The I/O spec renames this record's `PERSON` subfield to `PERCUS` for this program.
  - `CUNSO CHAIN CUSFL3`: using the `CUSNO` just loaded, chains into the `CUSFL3` logical (over `CUSF`) to load the matching `RCUSF` record. None of `CUSF`'s fields (e.g. `CNAME`, `ADD1`-`ADD4`, `TELNO`, etc.) are referenced anywhere else in the RPG source after this chain. Whether any of them feed display-only screen fields cannot be determined without the display file DDS; based on the RPG alone this chain's retrieved data is not used again.
  - `PERCUS CHAIN SLMEN` (indicator `99`): loads the representative's name `PNAME` for the customer's default rep code. `MOVEL PNAME SNAME` then copies it into `SNAME` — `SNAME` is not defined in any provided file, so its declared size and screen role cannot be determined from provided code (presumably a display-file-only header field).
  - Because `*IN99` is reused across all three chains, its value after this block simply reflects the outcome of the last of the three (`SLMEN` chain) **only until** `SFLWRT` runs next, which immediately overwrites it again (see below).
- **Build the subfile:** `EXSR SFLWRT` runs once before the main loop (see "Subfile build" below) to populate the list with the customer's contracts.

### Subfile build/refresh (`SFLWRT`)

Triggered: once at program start, whenever the user enters a search term into the `LOCATE` field (presented as the Search feature), and whenever any subfile-row action or Add sets `SFLCHG = '1'`.

- **Clear the subfile:** Indicator `74` is turned on (subfile-clear condition) and indicators `71`, `72`, `31` are turned off, then `WRITE ZZCT01` (exception indicator `99`) is issued to perform the clear. Indicator `74` is turned back off immediately afterward so later displays of `ZZCT01` in this same pass don't re-clear it.
- **Search and load rows:** The subfile is loaded with the contract records for the current customer that match the Search criteria: when the `LOCATE` field is blank, every contract record for the current customer is loaded; when `LOCATE` contains a value, only contract records whose number exactly matches or is prefixed by that value are loaded, with the exact match returned first followed by prefix matches. For each matching record, `SFLRRN` is incremented, `DSSEL` is cleared, and the row is written to subfile format `ZZSF01` (exception indicator `99`); loading continues until there are no more matching records for this customer (indicator `31`).
- **Row count and cursor defaulting:** After the loop, `SFLRRN` holds the number of rows written. If `SFLRRN > 0` **and** `SFLCHG = '0'` (both conditions must hold — these are nested `IF`s, equivalent to AND), `SHWREC` is set to `1`. Then, unconditionally, if `SHWREC > SFLRRN` **or** `SHWREC < 1`, `SHWREC` is reset to `1` — this is a pure clamp into the valid row range and runs regardless of `SFLCHG`.
- **Subfile-display indicator:** `*IN71` is turned on when `SFLRRN > 0` and off otherwise — the subfile display area is only shown when it is non-empty (an in-source comment dated 27/09/10 notes this replaced older logic that turned the indicator on unconditionally). `*IN72` is unconditionally turned on at the end of every call to this subroutine.
- **Downstream effect on cursor position:** Because this clamp logic always runs on every rebuild, and because the main loop always rebuilds the subfile (`SFLCHG` is forced to `'1'` for every subfile-row action processed in `ZSELEC`, see below), any `SHWREC` value set by `DSPREC`/`CHGREC`/`DELREC` before returning to the main loop is subject to being overridden by this clamp. Concretely: after `DSPREC` or `CHGREC` (which do not change the row count), `SHWREC` was set equal to the row count, and since the count is unchanged the clamp does not fire — so the list re-displays positioned at its **last** row. After `DELREC` (which removes a row, so the count has decreased by the time `SFLWRT` reruns), the same `SHWREC` value now exceeds the new, smaller `SFLRRN`, so the clamp fires and the list re-displays positioned at row **1** (the top), not near the deleted row. After `ADDREC` (via `CMDKEY`, which explicitly sets `SHWREC = 1` itself, not `ADDREC`), the list re-displays at row 1 as well. This difference in resulting cursor position between view/change versus add/delete is a direct consequence of the shared clamp logic, not a deliberately separate rule for each action.

### Main subfile-list screen (mainline loop)

- **Loop condition:** The loop runs `DOWEQ`/`ANDEQ`: *IN03 = '0' AND *IN12 = '0'* — i.e., continues only while neither the Exit action (`*IN03`) nor the Cancel action (`*IN12`) has been triggered.
- **Each pass:** resets the `LOCATE` field (Search) to `*ZEROS`, writes title format `ZZTR01` unconditionally, conditionally writes `ZZMC01` only when `*IN99` happens to be on at that moment (see the indicator-reuse note above — this reflects whatever operation last used `*IN99`, typically an unresolved not-found/exception condition from the previous row action), then `EXFMT ZZCT01` displays the subfile control screen (with the `ZZSF01` subfile) and waits for user input. `XBCCLMSG` is then called to clear the program message queue.
- **Exit check:** if the Exit action or the Cancel action was triggered, the loop is left immediately — the program proceeds straight to end-of-program (see "Program end" below).
- **Search (`LOCATE`) handling:** if the user keys a non-zero value into `LOCATE` (the Search field), it is used as the search term and moved into `XWORDN`; the subfile is rebuilt (`EXSR SFLWRT`) filtered to show the exact match (if any) first, followed by prefix matches, for the current customer, and the loop `ITER`ates back to the top without running command-key or selection processing this pass.
- **Command key vs. selection dispatch:** if indicator `*IN28` is on, `EXSR CMDKEY` runs; otherwise `EXSR ZSELEC` runs (subfile row selections are processed only when `*IN28` is off). The exact action(s) represented by `*IN28` cannot be determined without the display file DDS.
- **Rebuild on change:** if `SFLCHG = '1'` after the above, the `LOCATE` field (Search) is reset to `*ZEROS` and the subfile is rebuilt again (`EXSR SFLWRT`) so the list reflects whatever was added/changed/deleted.

### Subfile row selections (`ZSELEC`)

- **Read-ahead pattern:** `SFLCHG` is reset to `'0'`, then a first `READC ZZSF01` (indicator `35` = no more changed rows) primes the loop; the record it reads **is** processed by the loop's first pass (standard subfile read-changed-rows idiom — not a keyed-file read, so the exclusion rule for keyed reads does not apply here).
- **Per selected row:** `SFLCHG` is set to `'1'` as soon as any changed row is being processed (even before the option code is examined). The option code `DSSEL` is dispatched via `SELECT`:
  - **`'2'` = Change:** runs `CHGREC`.
  - **`'4'` = Delete:** runs `DELREC`.
  - **`'5'` = Display:** runs `DSPREC`.
  - **`'7'` = Lines:** clears `XWG4TX` to blanks, then runs `ZLINES`. (Note: when `ZLINES` is instead triggered by the Lines action from inside an entry screen loop — see below — `XWG4TX` is *not* cleared first, so it can carry over a previous value, e.g. a customer name set by `SRPROM`'s `CUSTSSEL` call. This is an inconsistency between the two call paths to `ZLINES`.)
  - After handling, `DSSEL` is blanked and the row is rewritten (`UPDATE ZZSF01`), then the next changed row is read.
- **End of routine:** `*IN12` is forced off (`'0'`) unconditionally at the end — this clears any Cancel indicator that may have been left on by an `EXFMT` inside one of the called subroutines (e.g. a cancel on a confirmation screen), so it doesn't also end the main subfile-list loop.

### Add a Record (`CMDKEY` → `ADDREC`)

- **Trigger:** `CMDKEY` only reacts to indicator `*IN06` (the Add action); when on, it runs `ADDREC`, then explicitly sets `SHWREC = 1` and `SFLCHG = '1'`. What other actions `*IN28` (which gates whether `CMDKEY` is even called) might cover cannot be determined from provided source.
- **Mode setup:** `*IN34 = '0'`, `*IN36 = '1'` (adding-mode flag — see the indicator-reuse note), `*IN37 = '0'`, `ACTDSP = 'ADDITION'`.
- **Field defaults:**
  - `XWCREF` is cleared.
  - `XWDLDT` (contract date) is cleared then defaulted to `ZDATE` (today's date, built at init as `YYYY-MM-DD`).
  - `XWG4TX` is cleared.
  - `XWSTAT` (status) defaults to `'01'`; `XWSTAT CHAIN ORDSTS` (indicator `99`) looks it up — if not found, `XWSDSC` (status description) is set to all dashes (`*ALL'-'`).
  - `PERSON`, `PNAME`, `XWTAMT`, `XWADD1`-`XWADD4`, `XWPCDE`, `XWCNTR`, and `XWORDN` itself are all cleared — the user must key the new contract number manually; there is no automatic number generation visible in the source.
  - A `CLEAR XWCUSN` line is present but commented out in the source — it never executes (dead code).
- **Entry loop (`ZZFT01`):** runs `DOWNE '1' ... ANDNE '1'` on `*IN03`/`*IN12` (i.e., continues while neither the Exit action nor the Cancel action is triggered; this is a pre-test loop). Each pass:
  1. `EXFMT ZZFT01` displays the entry screen and reads the response.
  2. `XBCCLMSG` clears messages; `*IN99` is reset off; indicators `40`-`43` (the four field-level validation-error flags) are reset off via `MOVEA '0000' *IN(40)`.
  3. `SELECT`/`WHEN` dispatches on `*IN04` (Prompt action → `SRPROM`) or `*IN07` (Lines action → `ZLINES`); only one branch can run per pass since it is a `SELECT`, not independent `IF`s.
  4. `VALIDT` is then called **unconditionally on every pass**, including passes where the user only triggered the Prompt or Lines action, and (notably) including the final pass where the user triggered the Exit or Cancel action — the loop's exit via its `DOWNE` condition happens on the *next* loop-condition check, not before `VALIDT` runs. This means validation chains (against `CUSTS`, `ORDSTS`, `SLMEN`, `CONHDR`) execute even when the user is attempting to cancel/exit; the loop still exits correctly afterward because the `DOWNE` condition becomes false, but any error message built during that final pass is simply discarded (never displayed, since the loop does not redisplay `ZZFT01` again).
  5. If `*IN99 = '0'` (validation passed), the loop is left (`LEAVE`); otherwise `ERRMSG` (from `VALIDT`) is copied into `ZMSAGE` and the loop continues (redisplaying `ZZFT01` with the error).
- **Confirmation and write:** After the loop, if neither the Exit action nor the Cancel action is on (`*IN03 IFNE '1' ANDNE '1'`... both must hold), `EXFMT ZZCNF1` displays a confirmation screen. If, after that screen, neither the Exit action nor the Cancel action is on, `WRITE CONHDRR` adds the new record (exception indicator `99`); on failure, message `Y2U0004` is retrieved via `RTNMTX` and shown in `ZMSAGE`.

### Display a Record (`DSPREC`)

- **Mode setup:** `*IN34 = '1'`, `*IN36 = '0'`, `*IN37 = '0'`, `ACTDSP = ' DISPLAY'`.
- **Initial lookup:** `XWORDN CHAIN(N) CONHDR` (no lock) with two result indicators: `99` = not found, `66` = I/O error/exception.
  - **Not found:** message `OES0115` is shown.
  - **I/O error (`*IN66` on):** `FILESTS` (the file-status subfield at positions 11-15 of `CONHDR`'s I/O feedback area, populated via `INFDS(FILEDS)`) is checked for value `1218` (record locked by another job); if equal, message `Y3U9999` is shown, otherwise a generic I/O error message `OEM0004` is shown.
  - **Success:** the status description `XWSDSC` is defaulted to all dashes if `XWSTAT CHAIN ORDSTS` doesn't find it; the representative name `PNAME` is defaulted to all dashes if `PERSON CHAIN SLMEN` doesn't find it.
- **Entry loop (`ZZFT01`):** `DOWNE *ON ... ANDNE *ON` on `*IN03`, `*IN12`, `*IN99`, `*IN66` — this is a pre-test loop, so **if the initial chain already left `*IN99` or `*IN66` on (not found / I/O error), the loop body never executes at all and `ZZFT01` is never displayed.** The error text that was placed in `ZMSAGE` is therefore only seen later, when control returns to the main subfile-list loop and `ZZMC01` happens to be written there because `*IN99` (or whatever last touched it) is still on — i.e. the error surfaces on the list screen's message area, not on a detail screen. This is a non-obvious consequence of the pre-test loop design; it is the same for `CHGREC` and `DELREC` below.
- When the loop does run, each pass behaves like step 1-3 of `ADDREC`'s entry loop (`EXFMT ZZFT01`, clear messages, reset `*IN99`/indicators 40-43, dispatch the Prompt/Lines actions) — but **no `VALIDT` call and no write-back**, since this is view-only.
- **On exit:** `SHWREC` is set to the current `SFLRRN` (see the cursor-position discussion under `SFLWRT` above for how this plays out after the subfile rebuild).

### Change a Record (`CHGREC`)

- **Mode setup:** `*IN34 = '0'`, `*IN36 = '0'`, `*IN37 = '0'`, `ACTDSP = ' UPDATE '`.
- **Initial lookup and error handling:** identical in structure to `DSPREC` (chain without lock, `9966` result indicators, same `OES0115`/`FILESTS=1218`→`Y3U9999`/`OEM0004` branching, same dash-defaulting for `XWSDSC`/`PNAME`). The same pre-test-loop consequence applies: if the initial chain fails, `ZZFT01` is never shown for this invocation.
- **Entry loop (`ZZFT01`):** same structure as `ADDREC`'s entry loop — `EXFMT`, clear messages/indicators, Prompt/Lines action dispatch, then `VALIDT` unconditionally every pass (with the same caveat that it still runs even on an Exit/Cancel action pass), `LEAVE` on success, otherwise show the error and redisplay.
- **Confirmation and save:** if neither the Exit action nor the Cancel action is on after the loop, `EXFMT ZZCNF1` shows the confirmation screen. If still neither the Exit action nor the Cancel action:
  1. **`SAVEDATA`** copies the 13 edited header fields into shadow `Z*` fields (see below) — necessary because the next step will overwrite the in-memory record.
  2. `XWORDN CHAIN CONHDR` **with lock** (`9966` result indicators) re-reads the record to establish the update lock.
  3. Only if that re-chain succeeds (`*IN99` off **and** `*IN66` off): **`RESTOREDATA`** copies the shadow `Z*` fields back over the freshly re-read record, then `UPDATE CONHDRR` is issued (exception indicator `99`); on failure, message `Y2U0007` is shown.
  4. **If the re-chain under lock fails** (record no longer found, or now locked by someone else between the initial read and confirmation), **no update happens and no error message is shown for this specific case** — the `IF` block is simply skipped with no `ELSE`. This is a silent no-op gap: a record that disappeared or got locked between display and confirmation produces no feedback to the user.
- **On exit:** `SHWREC` is set to the current `SFLRRN`, same as `DSPREC`.

### Delete a Record (`DELREC`)

- **Mode setup:** `*IN34 = '1'`, `*IN36 = '0'`, `*IN37 = '1'`, `ACTDSP = ' DELETE '`.
- **Initial lookup and error handling:** identical to `DSPREC`/`CHGREC` (chain without lock, `9966`, same message branching). Same pre-test-loop consequence: if the initial chain fails, the entry loop body (and therefore the rest of this routine) is skipped entirely.
- **Entry loop (`ZZFT01`):** `DOWNE` on `*IN03`/`*IN12`/`*IN99`/`*IN66` as above. Each pass: `EXFMT ZZFT01`, clear messages/indicators, Prompt/Lines action dispatch; then if `*IN23 = '1'`, the loop is left. There is no `VALIDT` call in this loop. The exact action represented by `*IN23` (apparently a "confirm delete" trigger) cannot be determined without the display file DDS.
- **Confirmation and delete:** only if `*IN23 = '1'` does the routine proceed: `EXFMT ZZCNF1` shows the confirmation screen; if neither the Exit action nor the Cancel action was triggered there, `XWORDN CHAIN CONHDR` **with lock** re-reads the record (`9966`); only if that succeeds (`*IN99` off and `*IN66` off) is `DELETE CONHDRR` issued (exception indicator `99`).
  - **No error handling exists for a failed `DELETE`** — there is no code following the `DELETE` statement to check indicator `99` or show a message. As found in the source, a delete failure is silent.
  - **Same silent gap as `CHGREC`:** if the re-chain under lock fails (record already gone or locked by someone else), nothing happens and no message is shown.
- **On exit:** `SHWREC` is set to the current `SFLRRN`.

### Validation (`VALIDT`, used only by `ADDREC` and `CHGREC`)

Structured as a single-pass `DO` loop whose sole purpose is to short-circuit on the first failure via `LEAVE` — each check below is only reached if all prior checks passed:

1. **Contract number required:** if `XWORDN = *ZEROS`, set `*IN99`/`*IN40` on, retrieve message `OEM0010`, and stop (no further checks run).
2. **Duplicate contract check (add mode only):** if `*IN36 = '1'` (adding — see the indicator-reuse caveat above), `XWORDN SETLL CONHDR` (indicator `99`) is used to test whether a record with this exact key already exists; `*IN99` is set on by `SETLL` when a matching record **is** found. If so, set `*IN40` on, retrieve message `Y2U0003`, and stop.
3. **Customer number must be valid:** `XWBCCD CHAIN CUSTS` (indicator `99`); if not found, set `*IN41` on, retrieve message `OEM0002`, and stop.
4. **Status code must be valid:** `XWSTAT CHAIN ORDSTS` (indicator `99`); if not found, set `*IN42` on, retrieve message `OEM0019`, and stop.
5. **Representative code must be valid:** `PERSON CHAIN SLMEN` (indicator `99`); if not found, set `*IN43` on, retrieve message `OEM0023`, and stop.

Any failure sets `*IN99` on and loads the message text via `RTNMSGTEXT` (constant `RTNMTX`) into `ERRMSG`, which the caller then copies into `ZMSAGE` for display. If all five checks pass, the loop completes normally with `*IN99` left off.

### Field Prompting (`SRPROM`)

Dispatches on a field-name indicator field `SFIELD` (presumably set by the display file to the name of the field the cursor was on when the Prompt action was triggered — `SFIELD` is not defined in any provided file source, so its declared size/origin cannot be confirmed beyond this usage):

- **`'XWBCCD'`** → calls `CUSTSSEL`, passing/returning `XWBCCD` (customer number) and `XWG4TX` (customer name).
- **`'XWSTAT'`** → calls `ORDSTSEL`, passing/returning `XWSTAT` (status code) and `XWSDSC` (status description).
- **`'PERSON'`** → calls `SLMENSEL`, passing/returning `PERSON` (rep code) and `PNAME` (rep name).

This subroutine is called from inside the entry loops of `ADDREC`, `DSPREC`, `CHGREC`, and `DELREC` (triggered by the Prompt action, tested via `*IN04`), and also from the dead `DSPSCN` subroutine described below.

### Lines Drill-Down (`ZLINES`)

- `XWORDN CHAIN(N) CONHDR` (no lock, indicator `36` = not found — see the indicator-reuse caveat at the top of this document for why this is risky when reached via the Lines action mid-entry-loop).
- If found (`*IN36 = '0'`), calls `WWCONDET` ("Work with Order Details"), passing `XWORDN` (contract number), `XWBCCD` (customer number), and `XWG4TX` (text/title field — see the note above about `XWG4TX` not always being cleared before this call depending on entry path).
- Invoked from two places: subfile option `'7'` in `ZSELEC` (where `XWG4TX` is pre-cleared), and the Lines action (`*IN07`) from inside any of the four entry-screen loops (where `XWG4TX` is *not* pre-cleared, so stale content may be passed through).

### Save/Restore Shadow Fields (`SAVEDATA`/`RESTOREDATA`)

Copy the 13 contract-header working fields — `XWORDN`, `XWBCCD`, `XWCREF`, `XWDLDT`, `XWSTAT`, `PERSON`, `XWTAMT`, `XWADD1`, `XWADD2`, `XWADD3`, `XWADD4`, `XWPCDE`, `XWCNTR` — to/from shadow fields `ZWORDN`, `ZWBCCD`, `ZWCREF`, `ZWDLDT`, `ZWSTAT`, `ZPERSON`, `ZWTAMT`, `ZWADD1`-`ZWADD4`, `ZWPCDE`, `ZWCNTR` (declared via `*LIKE DEFINE`, so each shadow field has the identical declared size/type of its source field — no truncation or precision loss occurs in this copy). This exists solely so that `CHGREC` can re-chain `CONHDR` under lock (which overwrites the in-memory record buffer with the on-disk image) without losing the user's on-screen edits: edits are saved before the re-chain and restored immediately after, then written with `UPDATE`.

### Program end

When the main loop's `DOWEQ`/`ANDEQ` condition on `*IN03`/`*IN12` becomes false (the Exit action or the Cancel action triggered on the subfile-list screen), the loop is left, `*INLR` is set to `'1'`, and the program `RETURN`s — ending the invocation and returning control to the caller (`WWCUSTS`).

### Dead/vestigial code

- **`CLEAR XWCUSN`** in `ADDREC` is commented out and never executes.
- **`DSPSCN`** is a fully-defined subroutine (writes `ZZMC01`, `EXFMT`s `ZZFT01`, clears messages, dispatches the Prompt/Lines actions) but is never invoked anywhere in the provided source (no `EXSR DSPSCN` exists) — it is entirely dead code.
- **`CUSFL3` chain data:** the `RCUSF` fields loaded by `CUNSO CHAIN CUSFL3` at program start are never referenced again anywhere in the RPG source; whether the display file uses any of them directly cannot be determined from provided code.
- **`DELETE CONHDRR`** in `DELREC` has no following error check — a failed delete is silent by design of the source, not an omission in this summary.

### Things that cannot be determined from provided code

- The display file `WCONHDRD` DDS source was not provided. Exact field lists, `DSPATR`/`CHECK`/edit-keyword conditioning, and action-to-indicator mappings (`*IN04`, `*IN06`, `*IN07`, `*IN23`, `*IN28`, and others) for record formats `ZZTR01`, `ZZMC01`, `ZZCT01`, `ZZSF01`, `ZZFT01`, `ZZCNF1` cannot be confirmed beyond what the RPG logic implies. Because no display-file DDS was supplied, no `fieldConstraint` entries (required/allow-blank) can be derived.
- Fields `SNAME` and `SFIELD` are used in the RPG but not declared in any provided file description; their declared sizes cannot be determined from provided code.
- The exact meaning/wiring of subfile-position field `SHWREC` to the display file (e.g. whether it is a `SFLRCDNBR`-style "position-to" field) is inferred only from its arithmetic treatment in the RPG (compared against and clamped to `SFLRRN`); it is not declared in any provided D-spec or file, so its exact declared size/type cannot be confirmed.


# WWCONHDR — Work with Orders (Contract Header Maintenance)
## Business Logic Extraction (Part 3)

Entry point: [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:1)
Primary maintained file: [`CONHDR.PF`](CONHDR.PF:2) (record format `CONHDRR`), accessed in key sequence via [`CONHDRL1.LF`](CONHDRL1.LF:2) (keyed by `XWBCCD` + `XWORDN`).
Reference/lookup files: [`CUSTS.PF`](CUSTS.PF:3), [`CUSFL3.LF`](CUSFL3.LF:2) (over [`CUSF.PF`](CUSF.PF:1)), [`ORDSTS.PF`](ORDSTS.PF:2), [`SLMEN.PF`](SLMEN.PF:1).

> **Note:** The display file source (`WCONHDRD`) referenced at [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:5) was not included in the provided workspace files. Therefore screen-level attributes such as `DSPATR(MDT)`, `CHECK(AB)`, and conditioned `DSPATR(PR)`/`DSPATR(ND)` indicator logic **cannot be determined from provided code**. All constraints documented below are derived from the RPG program logic itself (validation routines, field initialization, and physical/logical file definitions).

---

## Data Value Mappings

### Field: `DSSEL` (subfile line selection option)
- **2** — *Change* — Selecting a subfile line with `2` triggers the `CHGREC` subroutine ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:165)) to edit the contract header record on that line.
- **4** — *Delete* — Selecting `4` triggers the `DELREC` subroutine ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:168)) to delete the contract header record.
- **5** — *Display* — Selecting `5` triggers the `DSPREC` subroutine ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:171)) to view the record read-only.
- **7** — *Lines* — Selecting `7` clears `XWG4TX` and triggers the `ZLINES` subroutine ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:174)), which calls `WWCONDET` to work with the contract's detail lines/items.
- *(blank)* — No action; after each selection is processed the option is reset to blanks ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:179)).

### Field: `ACTDSP` (action-in-progress header text)
- **`ADDITION`** — *Add mode* — Set when the Add function is invoked ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:238)); 8 characters, no padding.
- **` DISPLAY`** — *Display mode* — Set in `DSPREC` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:311)); 8 characters with one leading space.
- **` UPDATE `** — *Change mode* — Set in `CHGREC` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:378)); 8 characters with one leading and one trailing space.
- **` DELETE `** — *Delete mode* — Set in `DELREC` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:476)); 8 characters with one leading and one trailing space.

### Field: `XWSTAT` (contract/order status code)
- **`01`** — *Default new-contract status* — Automatically assigned to every newly added contract header before the status description is looked up in [`ORDSTS.PF`](ORDSTS.PF:4) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:244)).
- Any other value must exist as a key in [`ORDSTS.PF`](ORDSTS.PF:7); the full list of valid status codes and their descriptions is maintained in that file and is **cannot be determined from provided code** beyond the default `01`.

### Field: `MSGID` (message identifier passed to `RTNMSGTEXT`)
- **`OEM0010`** — *Contract number is zero* — Raised in `VALIDT` when `XWORDN` equals zero on Add or Change ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:579)).
- **`Y2U0003`** — *Duplicate contract number on Add* — Raised in `VALIDT` when adding a contract whose number already exists on [`CONHDR.PF`](CONHDR.PF:2) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:590)).
- **`OEM0002`** — *Invalid customer number* — Raised in `VALIDT` when `XWBCCD` is not found in [`CUSTS.PF`](CUSTS.PF:3) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:601)).
- **`OEM0019`** — *Invalid status code* — Raised in `VALIDT` when `XWSTAT` is not found in [`ORDSTS.PF`](ORDSTS.PF:2) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:611)).
- **`OEM0023`** — *Invalid salesperson code* — Raised in `VALIDT` when `PERSON` is not found in [`SLMEN.PF`](SLMEN.PF:1) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:621)).
- **`OES0115`** — *Record no longer exists* — Raised in `DSPREC`/`CHGREC`/`DELREC` when the contract header cannot be re-read by `XWORDN` before the action proceeds ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:315), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:382), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:480)).
- **`Y3U9999`** — *Record locked* — Raised when the re-read of [`CONHDR.PF`](CONHDR.PF:2) fails with file status `1218` (record locked by another job) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:323), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:390), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:487)).
- **`OEM0004`** — *Record not available (generic)* — Raised when the re-read fails with an I/O error other than file status `1218` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:329), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:396), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:494)).
- **`Y2U0004`** — *Add failed* — Raised when the `WRITE CONHDRR` operation in `ADDREC` fails ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:289)).
- **`Y2U0007`** — *Update failed* — Raised when the `UPDATE CONHDRR` operation in `CHGREC` fails ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:451)).

### Field: `FILESTS` (file status from `CONHDR` INFDS, positions 11-15)
- **`1218`** — *Record locked by another job* — Checked after a failed re-chain to [`CONHDR.PF`](CONHDR.PF:2) in `DSPREC`/`CHGREC`/`DELREC` to decide between the `Y3U9999` (locked) and `OEM0004` (generic) messages ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:322)).

### Field: `SFLCHG` (subfile-changed flag)
- **`0`** — *No pending change* — Default/reset value; set at the start of `ZSELEC` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:156)) and used to decide whether the "show new record" counter (`SHWREC`) advances during `SFLWRT`.
- **`1`** — *Change pending* — Set whenever a subfile selection is processed ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:161)) or a record is added via command key ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:561)); causes the subfile to be rebuilt and repositioned at the end of the main loop.

### Field: `LOCATE` (Search field — subfile search/filter key, formerly described as a repositioning field)
- **`*ZEROS`** — *No search term entered* — Default; the subfile simply shows the current customer's contracts unfiltered.
- **any non-zero value** — *Search request* — Treated as a search term and copied into `XWORDN`; the subfile is rebuilt via `SFLWRT`, filtered to contract records whose number exactly matches or is prefixed by that value (exact match first, followed by prefix matches) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:68)).

### Field: `*IN03` (Exit action)
- **ON (`1`)** — *Exit requested* — Combined with `*IN12` OFF, ends the main processing loop and the program ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:62)); also used throughout the Add/Change/Delete/Display sub-screens to break out of their local edit loops.

### Field: `*IN12` (Cancel action)
- **ON (`1`)** — *Cancel requested* — Functionally equivalent to `*IN03` in every loop condition in this program; ends the current loop/action without saving.

### Field: `*IN04` (Prompt action)
- **ON (`1`)** — *Prompt requested* — Invokes subroutine `SRPROM` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:205)), which opens a selection window (`CUSTSSEL`, `ORdSTSEL`, or `SLMENSEL`) depending on which field the cursor is positioned on (`SFIELD`).

### Field: `*IN06` (Add action)
- **ON (`1`)** — *Add requested* — Detected in `CMDKEY` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:558)); triggers the `ADDREC` subroutine and marks the subfile as changed.

### Field: `*IN07` (Lines action)
- **ON (`1`)** — *Work with lines requested* — Invokes the `ZLINES` subroutine ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:208)) to call `WWCONDET` for the current contract.

### Field: `*IN23` (Delete confirmation response)
- **ON (`1`)** — *Delete confirmed* — Set by the user's response on the confirmation screen `ZZCNF1`; allows `DELREC` to proceed to the actual `DELETE CONHDRR` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:528), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:533)).

### Field: `*IN28` (Command-action-triggered indicator)
- **ON (`1`)** — *A command action other than a subfile row action was triggered* — Routes processing to the `CMDKEY` subroutine instead of `ZSELEC` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:75)).

### Field: `*IN31` (End-of-group indicator, `CONHDRL1` keyed read)
- **ON (`1`)** — *No more contract records for this customer* — Ends the `SETLL`/`READE` loop that builds the subfile in `SFLWRT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:111), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:118)).

### Field: `*IN32` (Message subfile initialization)
- **ON (`1`)** — *Message subfile needs initializing* — Set once at program start ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:646)) to control the one-time initialization of the message subfile control record.

### Field: `*IN34` (Screen protect indicator)
- **ON (`1`)** — *Fields protected (display-only)* — Set for Display (`DSPREC`) and Delete (`DELREC`) actions ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:308), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:473)).
- **OFF (`0`)** — *Fields enterable* — Set for Add (`ADDREC`) and Change (`CHGREC`) actions ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:235), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:375)).

### Field: `*IN35` (End-of-subfile-selections indicator)
- **ON (`1`)** — *No more selected subfile records* — Set by `READC ZZSF01` when there are no further lines with a pending selection; ends the `ZSELEC` loop ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:157), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:160)).

### Field: `*IN36` (Dual-purpose indicator — contract-number-enterable flag / CONHDR-not-found flag)
- **ON (`1`), set in `ADDREC`** — *Contract number field is enterable* — Because the contract does not exist yet ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:236)).
- **OFF (`0`), set in `DSPREC`/`CHGREC`/`DELREC`** — *Contract number field is protected* — Because the contract already exists and its key cannot be changed ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:309), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:376), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:474)).
- **Re-used inside `ZLINES`** — *CONHDR-record-not-found flag* — The same indicator number is also used as the "not found" error indicator on `XWORDN CHAIN(N) CONHDR` at [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:220); when the Lines action is triggered, this chain overwrites the field-protect meaning of `*IN36` for the remainder of that screen cycle. This is a direct consequence of RPG indicators being global — document as-is; do not "fix" the overlap when reimplementing unless the target design intentionally separates these two concerns.

### Field: `*IN37` (Delete-action screen indicator)
- **ON (`1`)** — *Delete action in progress* — Set only in `DELREC` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:475)); OFF for all other actions.

### Field: `*IN40` / `*IN41` / `*IN42` / `*IN43` (Field-level validation-error indicators, reset via `MOVEA '0000' *IN(40)`)
- **`*IN40` ON** — *Contract number is zero, or duplicate contract on Add* — Shared by the first two checks in `VALIDT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:577), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:589)).
- **`*IN41` ON** — *Invalid customer number* — Set in `VALIDT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:600)).
- **`*IN42` ON** — *Invalid status code* — Set in `VALIDT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:610)).
- **`*IN43` ON** — *Invalid salesperson code* — Set in `VALIDT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:620)).

### Field: `*IN66` (CONHDR re-read I/O error indicator)
- **ON (`1`)** — *Re-read of CONHDR failed with an error other than not-found* — Checked in `DSPREC`/`CHGREC`/`DELREC` immediately after the keyed re-chain at [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:313)/[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:380)/[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:478); combined with `FILESTS` to distinguish a record lock (`1218`) from any other error.

### Field: `*IN71` (SFLDSP — subfile display)
- **ON (`1`)** — *Subfile has at least one record (`SFLRRN > 0`)* — The subfile is displayed ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:139)).
- **OFF (`0`)** — *Subfile is empty* — The subfile area is not displayed, preventing an empty subfile frame from showing ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:142)).

### Field: `*IN72` (SFLDSPCTL — subfile control display)
- **ON (`1`)** — *Always set ON* after every subfile (re)build ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:146)), so the subfile control record (and its command-key line) is always shown regardless of whether the subfile itself has data.

### Field: `*IN74` (SFLCLR — subfile clear)
- **ON (`1`)** — *Clear the subfile* — Set immediately before `WRITE ZZCT01` at the start of `SFLWRT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:106)) to empty the subfile before rebuilding it.
- **OFF (`0`)** — *Normal load* — Turned off right after the `SETLL` that positions the file for the reload loop ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:113)).

### Field: `*IN77` (Description-lookup-not-found indicator)
- **ON (`1`)** — *Status or salesperson code no longer resolves to a description* — Used after re-chaining `ORDSTS`/`SLMEN` by the record's stored code in `DSPREC`/`CHGREC`/`DELREC`; when ON, the description field (`XWSDSC` or `PNAME`) is replaced with a dashed placeholder (`*ALL'-'`) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:336)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:343)).

### Field: `*IN99` (Generic not-found/error indicator, reused across the program)
- **ON (`1`)** — *The immediately preceding file operation (CHAIN/SETLL/WRITE/UPDATE/DELETE) failed* — This is the standard RPG convention of reusing one indicator for the result of the most recent I/O statement; it does not persist meaning across unrelated operations. Inside `VALIDT` it additionally doubles as the overall "this record failed validation" flag, tested at [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:571), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:274), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:431).

---

## Business Constants

- **Program/message-queue identifier** — `'WWCONHDR'` — *Why*: Moved into `ZZPGM` during initialization ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:647)) to identify this program's messages on the message subfile/queue.
  Changing this value would misidentify the program on any message/logging screen that displays `ZZPGM`.

- **Message-text retrieval program** — `` `RTNMSGTEXT` `` (constant `RTNMTX`) — *Why*: Every business-rule violation calls this external program to translate a `MSGID` into display text ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:23)).
  If this program name changes, every validation error message in `WWCONHDR` would fail to resolve to text.

- **Default new-contract status code** — `` `01` `` — *Why*: Hardcoded in `ADDREC` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:244)) so every newly added contract starts in a known, consistent status before a user explicitly changes it.
  Changing this value changes the default status assigned to all new contracts without any code elsewhere being updated to match.

- **Record-locked file status code** — `` `1218` `` — *Why*: Standard IBM i file-status value meaning "record already locked by another job"; used to distinguish a lock condition from any other I/O failure when re-reading `CONHDR` before Change/Delete/Display ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:322)).
  If this literal is wrong or omitted, locked-record conditions would incorrectly display the generic `OEM0004` message instead of the more accurate `Y3U9999` locked-record message.

- **Customer code parameter length** — `11` characters (`SWBCCD`) — *Why*: Matches the declared length of `XWBCCD` in [`CONHDR.PF`](CONHDR.PF:4) and [`CUSTS.PF`](CUSTS.PF:4); the entry parameter ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:637)) must be exactly this size since it directly seeds the subfile/contract key.
  A mismatched length passed by the calling program (`WWCUSTS`) would corrupt key comparisons against `CONHDRL1`/`CUSTS`.

- **Date format** — `DATEDIT(*YMD)` header option ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:1)) combined with the hardcoded `'-'` separators used to build `ZDATE` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:652), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:654)) — *Why*: Ensures the default contract date is always built and displayed as `YYYY-MM-DD`.
  Changing the separator or edit option would change the default date format shown/stored for new contracts.

- **Default field values on Add** — Contract Reference (`XWCREF`), Contract Value (`XWTAMT`), Address lines (`XWADD1`-`XWADD4`), Postal Code (`XWPCDE`), Country (`XWCNTR`), Salesperson (`PERSON`/`PNAME`) are all explicitly cleared to blanks/zeros in `ADDREC` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:240)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:256)) — *Why*: Guarantees a clean, blank entry form for every new contract regardless of what data remained from a prior screen cycle.
  Omitting any of these clears would leak the previous record's data into the new entry form.

---

## Field Constraints

### Field: `XWORDN` (Contract number — key field, [`CONHDR.PF`](CONHDR.PF:3), 6 digits, 0 decimals)
- **required** — *Must not be zero* — Enforced unconditionally in `VALIDT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:576)); a zero contract number raises message `OEM0010`.
  This guarantees every contract header has a meaningful, non-zero key value.
- **uniqueness** — *Must not already exist when the action is Add* — Checked via `SETLL CONHDR` in `VALIDT` only when `*IN36` is ON (Add mode) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:586)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:595)); raises `Y2U0003` if the key already exists.
  This prevents two contract headers from being created with the same contract number, consistent with the `UNIQUE` keyed physical file ([`CONHDR.PF`](CONHDR.PF:1)).
- **initialization** — *Cleared to zero at the start of Add* ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:256)) so the operator must key a new value.
- **length** — *6 digits, 0 decimal positions* as declared in [`CONHDR.PF`](CONHDR.PF:3).

### Field: `XWBCCD` (Customer/debtor number, [`CONHDR.PF`](CONHDR.PF:4), 11 alphanumeric)
- **required / valid-value** — *Must exist in [`CUSTS.PF`](CUSTS.PF:3)* — Checked unconditionally (regardless of Add/Change) in `VALIDT` via `XWBCCD CHAIN CUSTS` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:598)); raises `OEM0002` if not found.
  Because the lookup runs even on a blank value, in practice the field must contain a real, existing customer code to pass validation.
- **initialization** — *Pre-seeded from the entry parameter `SWBCCD`* at program start ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:640)), representing the customer context the program was called for; not cleared on Add (unlike `XWORDN`), so new contracts default to the current customer.
- **length** — *11 characters* as declared in [`CONHDR.PF`](CONHDR.PF:4).

### Field: `XWSTAT` (Status code, [`CONHDR.PF`](CONHDR.PF:7), 2 alphanumeric)
- **required / valid-value** — *Must exist in [`ORDSTS.PF`](ORDSTS.PF:4)* — Checked unconditionally in `VALIDT` via `XWSTAT CHAIN ORDSTS` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:608)); raises `OEM0019` if not found.
  Guarantees every contract's status always has a valid, describable status code.
- **initialization** — *Defaults to `01` on Add* ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:244)).
- **length** — *2 characters* as declared in [`CONHDR.PF`](CONHDR.PF:7).

### Field: `PERSON` (Salesperson/representative code, [`CONHDR.PF`](CONHDR.PF:8), 3 alphanumeric)
- **required / valid-value** — *Must exist in [`SLMEN.PF`](SLMEN.PF:2)* — Checked unconditionally in `VALIDT` via `PERSON CHAIN SLMEN` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:618)); raises `OEM0023` if not found.
  Ensures every contract header references a valid, known salesperson.
- **initialization** — *Cleared on Add* ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:247)), so the operator must key or prompt for a value before the record can be saved.
- **length** — *3 characters* as declared in [`CONHDR.PF`](CONHDR.PF:8).

### Field: `XWCREF` (Customer reference, [`CONHDR.PF`](CONHDR.PF:5), 20 alphanumeric)
- **length** — *20 characters*, no other business-rule validation is applied in the RPG source (free-form text).
- **initialization** — *Cleared on Add* ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:240)).

### Field: `XWDLDT` (Contract date, [`CONHDR.PF`](CONHDR.PF:6), `L`-type date field)
- **initialization** — *Defaults to today's date* — Built from the system date (`*YEAR`, `*MONTH`, `*DAY`) into the `ZDATE` work field (`YYYY-MM-DD`, hyphen-separated) and moved into `XWDLDT` on Add ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:241)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:242)).
- **format** — *Year-Month-Day display format*, driven by the `DATEDIT(*YMD)` header specification ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:1)) and the explicit `'-'` separators used when composing the default value.

### Field: `XWTAMT` (Contract value, [`CONHDR.PF`](CONHDR.PF:9), 13 digits, 2 decimals)
- **initialization** — *Cleared to zero on Add* ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:249)).
- **format** — *Displayed with edit code `M`* ([`CONHDR.PF`](CONHDR.PF:10)) — commas inserted, two decimal places, negative values shown in parentheses.
- **length** — *13 total digits, 2 after the decimal point* (maximum 11 integer digits).

### Field: `XWADD1` / `XWADD2` / `XWADD3` / `XWADD4` (Address lines, [`CONHDR.PF`](CONHDR.PF:11)-[`CONHDR.PF`](CONHDR.PF:14), 40 alphanumeric each)
- **length** — *40 characters each*.
- **initialization** — *All four cleared to blanks on Add* ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:250)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:253)); no other validation applied.

### Field: `XWPCDE` (Postal code, [`CONHDR.PF`](CONHDR.PF:15), 10 alphanumeric)
- **length** — *10 characters*.
- **initialization** — *Cleared on Add* ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:254)); no other validation applied.

### Field: `XWCNTR` (Country code, [`CONHDR.PF`](CONHDR.PF:16), 3 alphanumeric)
- **length** — *3 characters*.
- **initialization** — *Cleared on Add* ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:255)); no other validation applied.

### Field: `XWSDSC` (Status description, display-only, sourced from [`ORDSTS.PF`](ORDSTS.PF:5))
- **other: fallback display** — *Replaced with all dashes (`----...`)* when the stored `XWSTAT` no longer resolves to a valid status description during Display/Change/Delete re-display ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:338), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:405), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:503)); also defaulted to dashes immediately when the status is first set to `01` on Add if that code is somehow not found ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:246)).
  This communicates to the operator that the stored code is now orphaned/invalid without blocking display of the record.

### Field: `PNAME` (Salesperson name, display-only, sourced from [`SLMEN.PF`](SLMEN.PF:3))
- **other: fallback display** — *Replaced with all dashes* when the stored `PERSON` code no longer resolves to a valid salesperson during Display/Change/Delete re-display ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:342), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:409), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:507)).

---

## Operational Notes (Program Flow Summary)

- **Startup**: The program receives one parameter, `SWBCCD` (11A, customer number) ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:636)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:637)). It seeds `XWBCCD` from this parameter and zeroes `XWORDN` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:640)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:643)), then looks up the customer in `CUSTS`, the associated prospect record via `CUSFL3` (keyed by the customer's `CUSNO` prospect number returned from `CUSTS`), and the customer's assigned salesperson's name via `SLMEN` (using `PERCUS`, the `PERSON` field from `CUSTS` renamed on input) — moving that name into `SNAME` for header display ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:44)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:47)).
- **Subfile build (`SFLWRT`)**: Clears the subfile, positions [`CONHDRL1.LF`](CONHDRL1.LF:2) using the key list `XWBCCD`+`XWORDN`, then reads forward while the customer number matches, loading one subfile record per contract header belonging to that customer. `SFLDSP` (`*IN71`) is turned on only when at least one record was loaded; `SFLDSPCTL` (`*IN72`) is always turned on.
- **Search**: Entering a value into the `LOCATE` field (the Search field) and pressing Enter filters the subfile to contract records for the current customer whose contract number exactly matches or is prefixed by that value — the exact match appears first, followed by prefix matches — without processing any other action (`ITER`).
- **Selections loop (`ZSELEC`)**: Each subfile line flagged with `DSSEL` of `2`, `4`, `5`, or `7` is processed in turn via `CHGREC`, `DELREC`, `DSPREC`, or `ZLINES` respectively; after each, the option is cleared and the subfile line is rewritten.
- **Add (`ADDREC`)**: Initializes a blank record with status `01`, today's date, and blanks/zeros for all other fields; loops on the detail entry screen (`ZZFT01`) handling the Prompt action and the Lines action until the user exits/cancels or passes `VALIDT`; on success, shows a confirmation screen (`ZZCNF1`) and, unless cancelled there, writes the new `CONHDRR` record, showing `Y2U0004` on write failure.
- **Change (`CHGREC`)**: Re-reads the record by `XWORDN`; if not found shows `OES0115`; if locked/error shows `Y3U9999` (file status `1218`) or `OEM0004`; otherwise refreshes the status/salesperson descriptions (dashes if orphaned) and loops the edit screen through `VALIDT` as in Add. On confirmation, the edited values are saved to work fields (`SAVEDATA`), the record is re-chained immediately before update to refresh the lock, the saved values are restored (`RESTOREDATA`), and the record is updated; `Y2U0007` is shown if the update fails.
- **Display (`DSPREC`)**: Same existence/lock checks as Change, but the screen is shown read-only (no `VALIDT`, no update).
- **Delete (`DELREC`)**: Same existence/lock checks, then requires an explicit confirmation (`*IN23`) on `ZZCNF1` before issuing `DELETE CONHDRR`.
- **Command keys (`CMDKEY`)**: Currently only handles the Add action (indicator `*IN06`), which runs `ADDREC`, advances the "show record" pointer, and flags the subfile as changed so it's rebuilt and repositioned.
- **Prompt (`SRPROM`)**: Depending on which field the cursor is on (`SFIELD` = `XWBCCD`, `XWSTAT`, or `PERSON`), calls `CUSTSSEL`, `ORDSTSEL`, or `SLMENSEL` respectively to let the operator pick a value from a list.
- **Message handling**: Every validation/error path builds a `MSGID`, calls `RTNMSGTEXT` to resolve it to `ERRMSG` (132 characters), and moves it into `ZMSAGE` for display on the message subfile; `XBCCLMSG` is called after every screen format to clear the message queue before the next interaction.


# WWCONHDR — Work with Orders (Contract Header Maintenance)
## Business Logic Extraction (Part 4 — User Interface & Error Handling)

Entry point: [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:1)

> **Note:** The display file source (`WCONHDRD`, referenced at [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:5)) was not included in the provided workspace files. Screen structure, navigation, and option values below are derived entirely from the RPG program's `WRITE`/`EXFMT`/`READC` operations against each record format, and from the indicator usage documented in `summary_part1.md`–`summary_part3.md`. Exact field positions, attribute keywords (`DSPATR`, `CHECK`), and action legends cannot be determined from provided code, since no DDS source exists in the workspace for this display file.

---

## User Interface

### Contract List (subfile control screen)

**Type:** subfile. **Category:** standalone.

This is the program's main screen, built from three record formats: `ZZTR01` (title, write-only), `ZZCT01` (the subfile control record, read/write via `EXFMT`, which contains the subfile via `SFILE(ZZSF01:SFLRRN)`), and `ZZSF01` (one subfile row per contract header belonging to the current customer).

Purpose: lets the user browse, search, and act on every contract/order header ([`CONHDR.PF`](CONHDR.PF:2)) belonging to the single customer the program was called for ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:640)). The customer context (`XWBCCD`) is fixed for the life of the invocation and is not a field the user changes on this screen.

Each pass through the main loop ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:52-88)) writes `ZZTR01` unconditionally, then does `EXFMT ZZCT01` to display the subfile and read the user's response. The subfile itself (`ZZSF01`) is only displayed when it contains at least one row (`*IN71`, driven by `SFLRRN > 0`); the subfile control record `ZZCT01` is always shown regardless (`*IN72` is unconditionally on after every rebuild).

Each subfile row provides the following action buttons instead of an option code:
- **Change Contract** button: opens the row's contract header on the Contract Entry screen in edit mode.
- **Delete Contract** button (with confirmation): opens the row's contract header on the Contract Entry screen in a protected/delete-confirm flow.
- **Display Contract** button: opens the row's contract header on the Contract Entry screen read-only.
- **Contract Lines** button: calls `WWCONDET` ("Work with Order Details") directly for that row's contract, passing the contract number (`XWORDN`), customer number (`XWBCCD`), and a text field (`XWG4TX`); this does not end `WWCONHDR` — control returns to this screen afterward.

(The underlying option field `DSSEL` and its valid values are documented in the Data Value Mappings section.)

A Search field (`LOCATE`) lets the user type a contract number and click Search (or press Enter) to filter the subfile to contracts whose number exactly matches or begins with (prefix-matches) the entered value for the current customer — the exact match is shown first, followed by prefix matches — without acting on any row that pass ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:68-72)).

An **Add Contract** button (indicator `*IN06`) adds a new contract header by invoking the Contract Entry screen in add mode (`ADDREC`); the exact control cannot be confirmed without the DDS, only that it is gated behind a general command-action indicator `*IN28` that routes here instead of to row-selection processing ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:75)).

Navigation: this screen is shown first when the program starts (called by `WWCUSTS`, passing the customer number) and is returned to after every row action (Change/Delete/Display/Lines), after every Add, and after every search. Clicking the Exit button (`*IN03`) or the Cancel button (`*IN12`) on this screen ends the loop and the program, returning control to `WWCUSTS`.

### Contract Entry (add / change / display / delete header)

**Type:** maintain. **Category:** standalone.

This single-record screen, format `ZZFT01`, is shared by all four maintenance actions reached from the Contract List: Add (`ADDREC`), Change (`CHGREC`), Display (`DSPREC`), and Delete (`DELREC`). A header text field `ACTDSP` distinguishes which action is active for display purposes: `ADDITION`, ` UPDATE `, ` DISPLAY`, or ` DELETE ` (see `summary_part3.md` for exact literal values and padding). It shows the contract header fields `XWORDN`, `XWBCCD`, `XWCREF`, `XWDLDT`, `XWSTAT`/`XWSDSC`, `PERSON`/`PNAME`, `XWTAMT`, `XWADD1`-`XWADD4`, `XWPCDE`, and `XWCNTR` (field-level formats/lengths/constraints are documented in `summary_part3.md` and are not repeated here).

| Action | `XWORDN` (contract no.) editable? | Other fields editable? |
|---|---|---|
| Add (`ADDREC`) | Yes — indicator `*IN36` ON | Yes — indicator `*IN34` OFF |
| Change (`CHGREC`) | No — indicator `*IN36` OFF | Yes — indicator `*IN34` OFF |
| Display (`DSPREC`) | No — indicator `*IN36` OFF | No — indicator `*IN34` ON |
| Delete (`DELREC`) | No — indicator `*IN36` OFF | No — indicator `*IN34` ON |

(Beyond these two protect-group indicators, the exact `DSPATR`/edit-keyword conditioning of each field cannot be determined from provided code, since the display file DDS was not supplied.)

The user can, from this screen: click the Prompt button (`*IN04`) while positioned on the Customer (`XWBCCD`), Status (`XWSTAT`), or Representative (`PERSON`) field to open a prompt/lookup window (`CUSTSSEL`, `ORDSTSEL`, or `SLMENSEL` respectively, dispatched by `SRPROM` based on a field-name indicator `SFIELD`); or click the Lines button (`*IN07`) to drill into the contract's detail lines via `WWCONDET` (`ZLINES`), which does not end this screen — it returns here afterward. For Add and Change, submitting the screen triggers validation (`VALIDT`); any failure re-displays this same screen with an error message in `ZMSAGE` and the invalid data left in place for correction. For Delete, submitting the screen does not validate — it waits specifically for an explicit confirmation signal (`*IN23`) before proceeding to the Confirmation screen.

Navigation in: reached only from the Contract List screen, via the Add Contract button or via the Change Contract / Delete Contract / Display Contract action buttons. Navigation out: clicking the Exit or Cancel button (`*IN03`/`*IN12`) abandons the action and returns to the Contract List without saving; for Add/Change, successfully passing validation and submitting again leads to the Confirmation screen; for Delete, the confirmation trigger (`*IN23`) leads to the Confirmation screen.

### Confirmation (save/delete confirmation)

**Type:** confirmation. **Category:** standalone.

Format `ZZCNF1`, shown via `EXFMT` immediately after the Contract Entry screen for Add, Change, and Delete (never for Display, which has no save/delete step). It blocks further input until the user confirms or cancels. If the user clicks the Exit or Cancel button here (`*IN03`/`*IN12`), the pending Add/Change/Delete is abandoned and no database change is made; otherwise the action proceeds — a new record is written (Add), the edited record is updated (Change), or the record is deleted (Delete). Exact confirmation prompt text and any Yes/No control it may present cannot be determined from provided code, since the DDS source was not supplied; the program's branching logic only reacts to the Exit/Cancel action (and, for Delete, the separately-set `*IN23`) after this screen returns.

Navigation in: reached only from the Contract Entry screen, only after validation succeeds (Add/Change) or the delete confirmation trigger fires (Delete). Navigation out: always returns to the Contract List screen, whether confirmed or cancelled.

---

## Error Handling

- `OEM0010` — *Contract number is zero*
  Caused by leaving the contract number field `XWORDN` at zero when adding or changing a contract header, detected in `VALIDT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:576)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:584)).
  The user must key a non-zero contract number on the Contract Entry screen before the record can be saved; the screen redisplays with the error shown and the entered data preserved.

- `Y2U0003` — *Duplicate contract number on Add*
  Caused by keying a contract number that already exists in [`CONHDR.PF`](CONHDR.PF:2) while adding a new contract (checked via `SETLL CONHDR` in `VALIDT`, only in Add mode, [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:586)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:595)).
  The user must choose a different, unused contract number; the screen redisplays with the error shown.

- `OEM0002` — *Invalid customer number*
  Caused by a customer number (`XWBCCD`) on the Contract Entry screen that does not exist in [`CUSTS.PF`](CUSTS.PF:3), checked unconditionally in `VALIDT` for both Add and Change ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:598)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:606)).
  The user must correct the customer number or click the Prompt button (`CUSTSSEL`) to select a valid one; the screen redisplays with the error shown.

- `OEM0019` — *Invalid status code*
  Caused by a status code (`XWSTAT`) that does not exist in [`ORDSTS.PF`](ORDSTS.PF:4), checked in `VALIDT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:608)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:616)).
  The user must correct the status code or click the Prompt button (`ORDSTSEL`) to select a valid one; the screen redisplays with the error shown.

- `OEM0023` — *Invalid salesperson/representative code*
  Caused by a representative code (`PERSON`) that does not exist in [`SLMEN.PF`](SLMEN.PF:1), checked in `VALIDT` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:618)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:626)).
  The user must correct the representative code or click the Prompt button (`SLMENSEL`) to select a valid one; the screen redisplays with the error shown.

- `OES0115` — *Contract header record no longer exists*
  Caused when Display, Change, or Delete attempts to re-read the contract header by `XWORDN` and the record is not found ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:313)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:319), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:380)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:386), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:478)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:484)) — typically because another user deleted it between when the Contract List subfile was built and when this row was selected.
  Because the entry loop that would show `ZZFT01` is a pre-test loop gated on this same not-found indicator, the Contract Entry screen is never displayed in this case; the error message surfaces back on the Contract List screen's message area instead. The user should refresh/rebuild the list (e.g. reposition or re-enter the screen) to see the current state.

- `Y3U9999` — *Record locked by another job*
  Caused when the same re-read (Display/Change/Delete) fails with file status `1218` (checked against `FILESTS`, the subfield at positions 11-15 of `CONHDR`'s `INFDS`, [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:322)) — meaning another user/job currently holds a lock on this contract header.
  As with `OES0115`, the Contract Entry screen is not shown; the message surfaces on the Contract List screen. The user should wait and retry the action once the other job releases the record.

- `OEM0004` — *Record not available (generic I/O error)*
  Caused when the same re-read fails with any file-status value other than `1218` ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:329), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:396), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:494)) — an unclassified I/O failure.
  The Contract Entry screen is not shown; the message surfaces on the Contract List screen. Resolution depends on the underlying I/O condition and cannot be determined further from provided code.

- `Y2U0004` — *Add failed*
  Caused when `WRITE CONHDRR` fails after the user confirms adding a new contract header ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:287)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:295)).
  The error is shown in `ZMSAGE`; the exact underlying I/O cause cannot be determined from provided code (no file-status branching is coded for this failure, unlike the re-read checks above). The user would need to retry the Add.

- `Y2U0007` — *Update failed*
  Caused when `UPDATE CONHDRR` fails after the user confirms a change ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:449)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:457)).
  The error is shown in `ZMSAGE`; no file-status branching is coded for this specific failure. The user would need to retry the Change.

- *(no message code — silent gap)* — **Change/Delete: lock re-acquisition fails silently after confirmation**
  In both `CHGREC` and `DELREC`, after the user confirms on the Confirmation screen, the program re-chains `CONHDR` **with a lock** (`XWORDN CHAIN CONHDR`, indicators `99`/`66`) to refresh the record immediately before updating/deleting it ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:445)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:461), [`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:538)-[`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:543)). If this second chain fails (the record was deleted or became locked by someone else in the brief window between the initial read and the user's confirmation), the `IF` block guarding the `UPDATE`/`DELETE` is simply skipped — there is no `ELSE`, no message is built, and nothing is shown to the user. The screen returns to the Contract List as if the action succeeded, with no indication that it did not.
  This is a gap in the source as written, not an omission in this summary; a modern re-implementation should add explicit handling (e.g. re-show `OES0115`/`Y3U9999`/`OEM0004` as appropriate) for this case.

- *(no message code — no handling at all)* — **Delete: `DELETE CONHDRR` failure is completely unhandled**
  Unlike `ADDREC` (`Y2U0004`) and `CHGREC` (`Y2U0007`), `DELREC` has no code at all following its `DELETE CONHDRR` statement ([`WWCONHDR.RPGLE`](WWCONHDR.RPGLE:541)) to check the operation's exception indicator (`99`) or retrieve/display any message. If the delete itself fails for any reason (e.g. a referential constraint, an I/O error), the program proceeds exactly as if the delete had succeeded, returns to the Contract List, and rebuilds the subfile — which would then still show the "deleted" row, with no explanation to the user of why it is still present.
  As found in the source, this is a true absence of error handling (not merely undocumented); a modern re-implementation should check the delete outcome and surface a message on failure.

- **General validation message delivery caveat**
  In `ADDREC` and `CHGREC`, `VALIDT` is called unconditionally on every pass of the entry loop — including the pass where the user triggered the Exit or Cancel action to exit. On that final pass, any validation failure still runs and still builds an error message into `ERRMSG`/`ZMSAGE`, but because the loop's exit condition is now satisfied, the error is never actually displayed (the screen that would show it is not redisplayed). This is a pre-existing quirk of the loop structure, not a separate error code; it means a user exiting while leaving invalid data in an about-to-be-abandoned field never sees a corresponding validation message, which is of no practical consequence since the action is being cancelled anyway.