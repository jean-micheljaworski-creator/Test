## Program Overview

### Purpose and Business Context

`CUSGRSEL.RPGLE` is a **selection/enquiry program** for the Purchaser/Customer Groups file (`CUSGRP`). It presents all customer group records in a subfile, lets the user pick one row, and returns the selected group's code and description to the calling program via parameters. It performs no add/change/delete maintenance of its own — it is a pure "pick list" / lookup utility.

It is invoked (called) by two other programs:
- **CUSTMNT1** — Customer Detail Maintenance
- **WWCUSTS** — Work with Customers

Both presumably use `CUSGRSEL` to let their users look up/select a valid customer group code instead of typing it directly. `CUSGRSEL` itself does not call any other program or service — no `CALL` operations exist anywhere in the source.

### Invocation / Parameters

The program's `*ENTRY` parameter list (`*ENTRY PLIST`) defines two parameters:

| Parameter | Size | Usage in this program |
|---|---|---|
| `PCODE` | 2A | Output only — set to `XWBNCD` (the selected customer group code) when the user selects a subfile row |
| `PARNAM` | 40A | Output only — set to `XWKHTX` (the selected customer group description) when the user selects a subfile row |

Although both parameters are passed by reference (and could theoretically carry an incoming value from the caller), **this program never reads or uses the incoming values of `PCODE` or `PARNAM`** — there is no logic that uses them to pre-position the subfile or pre-select a row. If the user exits or cancels without selecting a row, `PCODE` and `PARNAM` are left completely untouched by this program (they retain whatever value the caller passed in, since no reset/clear logic exists).

### Processing Steps (in order)

1. **(Dead code)** `EXSR ZCLRLF` is commented out in the mainline and never executes. Additionally, no `ZCLRLF` subroutine is defined anywhere in this source — the call is fully vestigial.
2. `EXSR ZBUILD` runs once at program start to load the entire `CUSGRP` file into the subfile `ZZSFL` (see **ZBUILD** below).
3. Main loop (`DOW *IN03 = '0' AND *IN12 = '0'`) — loops as long as neither the Exit indicator (`*IN03`) nor the Cancel indicator (`*IN12`) is on:
   1. `EXFMT ZZCTL` — displays the screen (control record format `ZZCTL`, which contains/controls subfile `ZZSFL`) and waits for user input.
   2. If `*IN03 = '1'` (Exit) **or** `*IN12 = '1'` (Cancel) → `LEAVE` the loop immediately. No parameters are set in this path.
   3. Otherwise, `READC ZZSFL` reads the next subfile record flagged by the user as selected/changed, setting indicator `*IN30` on if no such record is found.
   4. If `*IN30 = '0'` (a selected record was found):
      - `MOVEL XWBNCD → PCODE` — copies the customer group code into the output parameter.
      - `MOVEL XWKHTX → PARNAM` — copies the customer group description into the output parameter.
      - **(Dead code)** `MOVEL XWKSTY PARSTS` is commented out. A third field (`XWKSTY`, a status) and third parameter (`PARSTS`) were apparently planned but never implemented — `PARSTS` is not even declared in the `*ENTRY PLIST`, so this line is fully inert.
      - `LEAVE` the loop — only a single selection is processed; the program does not support multi-row selection.
   5. If no row was selected (`*IN30 = '1'`), the loop continues and the screen is redisplayed.
4. After the loop ends, `*INLR` is set to `'1'` and the program returns control to the caller.

### ZBUILD Subroutine (subfile load)

Rebuilds the subfile from scratch every time the program runs:
1. `SFLRRN` (a 5,0 numeric field used as the subfile relative record number) is reset to zero.
2. `SETLL *LOVAL` positions the cursor at the start of `CUSGRP` (lowest key value).
3. `READ(N) CUSGRP` reads the file sequentially in ascending key order (no key value filter is applied — this is effectively a full-file read of every `CUSGRP` record), setting indicator `*IN31` on at end-of-file.
4. Loop (`DOW *IN31 = '0'`) while more records exist:
   - **(Dead code)** `Z-ADD 1 SFLRRN` is commented out, superseded by the functionally-equivalent `ADD 1 SFLRRN` directly below it.
   - `ADD 1 SFLRRN` increments the subfile relative record number.
   - `WRITE ZZSFL` writes a new subfile record. Because `CUSGRP` and the subfile record format share identically-named fields (`XWBNCD`, `XWKHTX`), the values just read from `CUSGRP` are carried into the subfile write automatically via RPG's externally-described field linkage.
   - `READ(N) CUSGRP` reads the next record.
5. After the loop, if `SFLRRN > 0` (i.e., at least one record was written to the subfile), indicator `*IN31` is turned back on (`MOVE '1' *IN31`). This is a **reuse of the same indicator** for a different purpose than its earlier end-of-file role in this same subroutine — it is presumably used by the display file to control subfile display (e.g., an `SFLDSP`/`SFLCTL` conditioning indicator), but the exact screen usage cannot be confirmed because the display file's DDS source was not provided.

### Files / Data Sources

| File | Type | Access Mode | Key(s) | Notes |
|---|---|---|---|---|
| `CUSGRSLD` | Display file (workstation) | Combined (read/write), full procedural, externally described | N/A | Contains subfile record format `ZZSFL` linked to relative-record-number field `SFLRRN`, and a control/format record `ZZCTL` used by `EXFMT`. **The DDS source for this display file was not provided in the workspace, so its field list, screen layout, attributes, and indicator-conditioning details cannot be determined from the provided code.** |
| `CUSGRP` | Physical file (disk), "Purchaser/Customer Groups" | Input only, keyed, full procedural, externally described | `XWBNCD` (unique key) | Record format `CUSGRPR`. Fields: `XWBNCD` (2A — customer group code, the unique key) and `XWKHTX` (40A — group description). The file is declared `UNIQUE`, meaning the business rule enforced at the data level is that no two `CUSGRP` records may share the same `XWBNCD` code. Accessed via `SETLL *LOVAL` + sequential `READ(N)` — every record in the file is read in key sequence to populate the subfile; no selective/partial read is performed. |

### Indicators Used

| Indicator | Meaning in this program |
|---|---|
| `*IN03` | Exit button clicked on the screen; when on, terminates the main loop |
| `*IN12` | Cancel button clicked on the screen; when on, terminates the main loop |
| `*IN30` | Set by `READC ZZSFL`; on (`'1'`) means no selected subfile record was found; off (`'0'`) means a selected row was read and should be returned to the caller |
| `*IN31` | Dual-purpose: first used as the end-of-file flag during the `READ(N) CUSGRP` loop in `ZBUILD`; after that loop, if any subfile records were written, it is turned back on — likely to drive subfile display conditioning on the screen, though this cannot be confirmed without the display file source |

### Unused / Dead Code Summary

- `EXSR ZCLRLF` (mainline) — commented out; the `ZCLRLF` subroutine is not defined in this source at all.
- `Z-ADD 1 SFLRRN` (in `ZBUILD`) — commented out; replaced by the equivalent `ADD 1 SFLRRN`.
- `MOVEL XWKSTY PARSTS` (mainline selection branch) — commented out; `PARSTS` is not declared as a program parameter, so this logic is entirely non-functional/vestigial in the current version.

### Items Not Determinable From Provided Code

- Full field list, screen layout, DSPATR/CHECK conditioning, and indicator-driven attributes of display file `CUSGRSLD` — its DDS source was not included in the provided files.
- The precise on-screen purpose/label of `*IN31` after being reused post-`ZBUILD` (e.g., whether it conditions `SFLDSP`, `SFLCTL`, or a "no records found" message) — requires the display file source.


## How It Works

`CUSGRSEL` is an interactive, single-screen "pick list" program. It has exactly one screen (format `ZZCTL`, which contains subfile `ZZSFL`), so the narrative below follows the program from program start, through that one screen, to program end.

### Program start — building the list before the screen is ever shown

Before the screen is displayed for the first time, the program always rebuilds the subfile from the entire `CUSGRP` file:

- **Subfile clear is dead code:** The mainline contains `EXSR ZCLRLF`, but this line is commented out in the source, and no `ZCLRLF` subroutine exists anywhere in the program. No explicit subfile-clear logic runs. The subfile is only ever populated once per program invocation, starting from relative record number 1 (see below), so in practice this has no visible effect on a single call — but it means there is no programmatic safeguard clearing leftover subfile contents if the program were ever re-entered without a fresh file open.
- **`ZBUILD` always runs exactly once**, unconditionally, at the very start of the mainline, before the first screen display.

**ZBUILD subroutine — data operation (source: `CUSGRP`, destination: subfile `ZZSFL`):**
- `SFLRRN` (declared 5,0 numeric — the subfile relative-record-number field) is reset to `*ZEROS` (0).
- `SETLL *LOVAL` positions the file cursor over `CUSGRP` at the lowest possible key value. This is a positioning operation only — it does not itself read a record.
- `READ(N) CUSGRP` performs the first (priming) read of `CUSGRP` in ascending key (`XWBNCD`) order, setting result indicator `*IN31` on if the file is empty (end-of-file immediately).
- **Build loop:** `DOW *IN31 = '0'` — repeats as long as a `CUSGRP` record is available:
  - `ADD 1 SFLRRN` — increments the subfile relative record number for the next subfile row (so the first record written lands at `SFLRRN = 1`).
  - `WRITE ZZSFL` — writes one new subfile record. The subfile record format and the `CUSGRP` record format share identically named fields, `XWBNCD` (2A) and `XWKHTX` (40A); because of RPG's externally-described field linkage, the values most recently read from `CUSGRP` are carried into the subfile write automatically — no explicit field-to-field move is coded for this step.
  - `READ(N) CUSGRP` reads the next record in key order, again updating `*IN31` when end-of-file is reached.
  - Because the priming read (the first `READ(N) CUSGRP` above the loop) is itself written inside the loop body on the first iteration, **every** `CUSGRP` record — including the very first one in key order — is loaded into the subfile. (This is a standard priming-read loop, not a keyed read followed by a "read-next" that would skip the first record.)
  - **(Dead code)** `Z-ADD 1 SFLRRN` appears commented out directly above the live `ADD 1 SFLRRN` — it is a superseded, non-executing duplicate of the same increment.
- **Post-loop indicator reuse:** After the build loop ends (no more `CUSGRP` records), `IF SFLRRN > 0` — i.e., if at least one row was written to the subfile — the program executes `MOVE '1' *IN31`, forcing `*IN31` back on. This is a **second, different use of the same indicator `*IN31`**: during the loop it was the end-of-file flag for `READ(N) CUSGRP`; after the loop, its value is repurposed to signal "the subfile contains at least one record." Because the screen's DDS source (`CUSGRSLD`) was not provided, the exact screen-side effect of `*IN31` in this second role (e.g., conditioning `SFLDSP`/`SFLCTL`, or a "no records found" message) **cannot be determined from provided code.** If `SFLRRN` is still 0 after the loop (an empty `CUSGRP` file), `*IN31` is left at whatever its end-of-file-triggered value was (on), which is the same value the loop exit already produced — so the explicit `IF` branch only has an observable effect when records exist and the loop ended for a reason other than immediate end-of-file, and otherwise changes nothing.

### The selection screen — display and user input

After `ZBUILD` completes, the program enters its main processing loop:

- **Loop condition:** `DOW *IN03 = '0' AND *IN12 = '0'` — the screen keeps being redisplayed as long as **both** the Exit indicator (`*IN03`) and the Cancel indicator (`*IN12`) are off. (Only one condition shape appears here — a plain AND of two equality tests — so there is no AND/OR precedence ambiguity to resolve.)
- **`EXFMT ZZCTL`** displays the control format (which shows/controls subfile `ZZSFL`) and waits for the user to either select a row, use the pagination feature, or click an action button, then reads the user's input back into the program.
- **Exit/Cancel check:** `IF *IN03 = '1' OR *IN12 = '1'` — if the Exit button was clicked **or** the Cancel button was clicked, the program executes `LEAVE`, immediately breaking out of the main loop **without** touching `PCODE` or `PARNAM` in any way. Because both parameters are passed by reference from the caller and are never written to in this path, they retain exactly whatever value the caller originally passed in. A developer expecting Exit/Cancel to clear or blank the output parameters would be surprised — this program never does that.
- **Selection read:** If neither Exit nor Cancel was pressed, `READC ZZSFL` reads the next subfile record that the user flagged (e.g., by placing a cursor/selection value on a row and pressing Enter), using indicator `*IN30` as its result indicator:
  - `*IN30 = '1'` means no (more) selected subfile records were found by this `READC` — the user pressed Enter without marking a row, or all previously-flagged rows have already been consumed by prior iterations of this same loop.
  - `*IN30 = '0'` means a flagged subfile record was successfully read into the subfile's output fields.
- **If a row was selected (`*IN30 = '0'`):**
  - **`PCODE` ← `XWBNCD`:** `MOVEL XWBNCD PCODE` copies the subfile row's customer group code. Both `XWBNCD` (file/subfile field) and `PCODE` (entry parameter) are declared 2A, so this is a full, untruncated copy with no digit/character loss.
  - **`PARNAM` ← `XWKHTX`:** `MOVEL XWKHTX PARNAM` copies the subfile row's group description. Both `XWKHTX` and `PARNAM` are declared 40A, so again this is a full, untruncated copy.
  - **(Dead code) Third parameter never implemented:** `MOVEL XWKSTY PARSTS` is commented out immediately below the two live moves. Neither a field named `XWKSTY` in the subfile/file record formats nor a parameter named `PARSTS` is declared anywhere in this program's `*ENTRY PLIST` (which defines only `PCODE` and `PARNAM`). This line is fully inert — it references identifiers that do not exist in the current parameter list, confirming a planned-but-abandoned third return value (apparently an associated status).
  - `LEAVE` — the loop is exited immediately after processing this one selected row. The program only ever returns a single selection to the caller per invocation; it does not support returning multiple rows, and it does not loop back to look for a second flagged row even if more than one happened to be flagged.
- **If no row was selected (`*IN30 = '1'`):** control falls through to `ENDDO`, the `DOW` condition is re-evaluated, and (since `*IN03`/`*IN12` are still off) the loop repeats — the screen is redisplayed via `EXFMT ZZCTL` again, preserving subfile paging/cursor position for the user to try again.

### Program end

Once the loop is left (via either the Exit/Cancel branch or the successful-selection branch), the program sets `*INLR = '1'` and executes `RETURN`, ending the call and handing control back to whichever caller invoked it (`CUSTMNT1` or `WWCUSTS`), with `PCODE`/`PARNAM` either freshly populated (selection path) or completely untouched (Exit/Cancel path).

### Parameters (entry interface)

| Parameter | Declared size | Behavior in this program |
|---|---|---|
| `PCODE` | 2A | Output only in this program. Set to `XWBNCD` only when a subfile row is selected. Untouched on Exit/Cancel. Incoming value (if any) from the caller is never read or used. |
| `PARNAM` | 40A | Output only in this program. Set to `XWKHTX` only when a subfile row is selected. Untouched on Exit/Cancel. Incoming value (if any) from the caller is never read or used. |

No third parameter (`PARSTS`) exists in the live `*ENTRY PLIST` — see the dead-code note above.

### Files

- **`CUSGRP`** (physical file, keyed on `XWBNCD`, declared `UNIQUE`): the sole source of data for the subfile. Read input-only, full procedural, in ascending key order via `SETLL *LOVAL` + `READ(N)`, with no selection/filtering — every record in the file is loaded into the subfile on every program call. Fields: `XWBNCD` (2A, customer group code, the unique key) and `XWKHTX` (40A, group description).
- **`CUSGRSLD`** (workstation display file): contains the subfile record format `ZZSFL` (linked to relative-record-number field `SFLRRN`) and the control/format record `ZZCTL` used by `EXFMT`. **The DDS source for this display file was not provided in the workspace**, so its complete field list, screen layout/labels, function-key assignments beyond what indicators `*IN03`/`*IN12` imply, and any field-level attributes or constraints (e.g., `DSPATR(MDT)`/`CHECK(AB)` driven required/allow-blank rules) **cannot be determined from provided code.**

### Indicators

| Indicator | Role |
|---|---|
| `*IN03` | Set by the workstation device when the Exit button is clicked; when on, ends the main loop (combined with `*IN12` via AND in the loop condition, and via OR in the explicit exit check). |
| `*IN12` | Set by the workstation device when the Cancel button is clicked; when on, ends the main loop (same combination as `*IN03` above). |
| `*IN30` | Result indicator for `READC ZZSFL`. On (`'1'`) = no flagged subfile row was read (nothing selected); off (`'0'`) = a flagged row was read and its data should be returned to the caller. This indicator is actively used as described — it is not dead code. |
| `*IN31` | Dual role within `ZBUILD` only: (1) result/EOF indicator for `READ(N) CUSGRP` during the build loop (on = no more records); (2) after the build loop, reused and forced on when `SFLRRN > 0` (at least one subfile record was written), presumably to condition subfile display on the screen — the precise screen-side meaning of this second role cannot be confirmed without the `CUSGRSLD` DDS source. |

### Dead / vestigial code (consolidated)

- `EXSR ZCLRLF` (mainline, commented out) — the referenced `ZCLRLF` subroutine does not exist in this source at all.
- `Z-ADD 1 SFLRRN` (in `ZBUILD`, commented out) — superseded by the live `ADD 1 SFLRRN` immediately below it.
- `MOVEL XWKSTY PARSTS` (mainline selection branch, commented out) — references a field (`XWKSTY`) and a parameter (`PARSTS`) that are not defined anywhere else in this program; a third return value was evidently planned but never completed.


## Data Value Mappings

### Field: `*IN03`

- **'0'** — *Exit button not clicked*

  Default/off state; the main `DOW` loop in [`CUSGRSEL.RPGLE:15`](CUSGRSEL.RPGLE:15) keeps iterating and the Exit/Cancel check at [`CUSGRSEL.RPGLE:20`](CUSGRSEL.RPGLE:20) does not trigger `LEAVE`.
- **'1'** — *Exit button was clicked on the screen*

  Set by the workstation device during `EXFMT ZZCTL` ([`CUSGRSEL.RPGLE:18`](CUSGRSEL.RPGLE:18)); when on, the loop condition at [`CUSGRSEL.RPGLE:15`](CUSGRSEL.RPGLE:15) and the explicit check at [`CUSGRSEL.RPGLE:20`](CUSGRSEL.RPGLE:20) both cause the program to leave the main loop without setting `PCODE`/`PARNAM`.

### Field: `*IN12`

- **'0'** — *Cancel button not clicked*

  Default/off state; required (together with `*IN03 = '0'`) for the main loop at [`CUSGRSEL.RPGLE:15`](CUSGRSEL.RPGLE:15)-[`CUSGRSEL.RPGLE:16`](CUSGRSEL.RPGLE:16) to keep running.
- **'1'** — *Cancel button was clicked on the screen*

  Set by the workstation device during `EXFMT ZZCTL`; when on, the check at [`CUSGRSEL.RPGLE:21`](CUSGRSEL.RPGLE:21) (`OREQ '1'`) causes `LEAVE` ([`CUSGRSEL.RPGLE:22`](CUSGRSEL.RPGLE:22)) without setting `PCODE`/`PARNAM`.

### Field: `*IN30`

- **'0'** — *A flagged/selected subfile row was found*

  Result of `READC ZZSFL` at [`CUSGRSEL.RPGLE:25`](CUSGRSEL.RPGLE:25); when off, the program copies `XWBNCD` → `PCODE` and `XWKHTX` → `PARNAM` ([`CUSGRSEL.RPGLE:27`](CUSGRSEL.RPGLE:27)-[`CUSGRSEL.RPGLE:28`](CUSGRSEL.RPGLE:28)) and leaves the loop.
- **'1'** — *No selected subfile row was found by this read*

  Result of `READC ZZSFL` when the user pressed Enter without flagging a row, or all previously-flagged rows were already consumed; the loop continues and the screen is redisplayed.

### Field: `*IN31`

- **'0'** — *(Build phase) a `CUSGRP` record was successfully read*

  Set by `READ(N) CUSGRP` at [`CUSGRSEL.RPGLE:47`](CUSGRSEL.RPGLE:47)/[`CUSGRSEL.RPGLE:52`](CUSGRSEL.RPGLE:52); keeps the `ZBUILD` loop at [`CUSGRSEL.RPGLE:48`](CUSGRSEL.RPGLE:48) running.
- **'1'** — *(Build phase) end-of-file on `CUSGRP`, OR (post-loop) at least one subfile record was written*

  First meaning: set by `READ(N) CUSGRP` when no more records exist, ending the `ZBUILD` loop. Second meaning: explicitly forced on by `MOVE '1' *IN31` at [`CUSGRSEL.RPGLE:55`](CUSGRSEL.RPGLE:55) when `SFLRRN > 0` ([`CUSGRSEL.RPGLE:54`](CUSGRSEL.RPGLE:54)), reusing the same indicator to (presumably) signal to the screen that the subfile contains data — the exact screen-side effect cannot be determined from provided code since the display file DDS was not supplied.

## Business Constants

- **`*LOVAL` (SETLL positioning value)** — `*LOVAL` — *Positions the file cursor at the lowest possible key value of `CUSGRP` before the build loop starts.*
  If this were changed to a specific key value, the subfile build would start partway through the file instead of loading every customer group record, so some records would be silently omitted from the pick list.
- **`*ZEROS` (SFLRRN initial value)** — `*ZEROS` (0) — *Resets the subfile relative-record-number counter to zero before the first row is written, so the first record written lands at relative record 1.*
  If this were not reset to zero on each call, the first subfile write would land at whatever `SFLRRN` last held from a prior use, potentially overwriting or skipping subfile rows.
- **`'1'` (literal assigned to `*INLR`)** — `'1'` — *Standard RPG convention marking the program's Last Record indicator before `RETURN`, telling the system to close all files and fully end the program rather than leave it active for a fast re-call.*
  If this were left off, the program would remain active in an RPG cycle sense and files would stay open across calls, which could leave stale `CUSGRP` positioning or subfile content for a subsequent invocation.
- **`'0'` / `'1'` (indicator on/off literal comparisons)** — `'0'` = off, `'1'` = on — *Standard RPG encoding for indicator state used throughout the program's `IFEQ`/`DOWEQ`/`OREQ` tests (e.g., `*IN03`, `*IN12`, `*IN30`, `*IN31`).*
  Changing these comparison literals would invert the on/off logic for Exit, Cancel, selection-found, and end-of-file detection, breaking the loop/exit behavior.
- **Fixed record format relationship `ZZSFL` ↔ `SFLRRN`** — `SFILE(ZZSFL:SFLRRN)` — *Declares that `SFLRRN` is the relative-record-number field controlling which subfile row is written/read for format `ZZSFL`.*
  If `SFLRRN` were not incremented before each `WRITE ZZSFL` ([`CUSGRSEL.RPGLE:50`](CUSGRSEL.RPGLE:50)), every write would target the same (or an unintended) relative record, corrupting the subfile contents shown to the user.

## Field Constraints

### Field: `XWBNCD`

- **length** — *Declared as 2 alphanumeric characters in `CUSGRP.PF` ([`CUSGRP.PF:3`](CUSGRP.PF:3)).*
  The customer group code must fit in exactly 2 characters; this size also matches the `PCODE` output parameter, so the full code is always returned to the caller without truncation.
- **other: uniqueness** — *`CUSGRP.PF` is declared with the `UNIQUE` keyword ([`CUSGRP.PF:1`](CUSGRP.PF:1)) and keyed on `XWBNCD` ([`CUSGRP.PF:5`](CUSGRP.PF:5)).*
  No two customer group records may share the same `XWBNCD` value; this guarantees each subfile row (and therefore each selectable pick-list entry) represents one distinct customer group code.

### Field: `XWKHTX`

- **length** — *Declared as 40 alphanumeric characters in `CUSGRP.PF` ([`CUSGRP.PF:4`](CUSGRP.PF:4)).*
  The group description must fit in exactly 40 characters; this size also matches the `PARNAM` output parameter, so the full description is always returned to the caller without truncation.

### Field: `PCODE`

- **length** — *Declared as 2 alphanumeric characters in the `*ENTRY PLIST` ([`CUSGRSEL.RPGLE:64`](CUSGRSEL.RPGLE:64)).*
  Must exactly match the size of `XWBNCD` so the `MOVEL XWBNCD PCODE` copy ([`CUSGRSEL.RPGLE:27`](CUSGRSEL.RPGLE:27)) transfers the full code with no character loss or padding surprises.

### Field: `PARNAM`

- **length** — *Declared as 40 alphanumeric characters in the `*ENTRY PLIST` ([`CUSGRSEL.RPGLE:65`](CUSGRSEL.RPGLE:65)).*
  Must exactly match the size of `XWKHTX` so the `MOVEL XWKHTX PARNAM` copy ([`CUSGRSEL.RPGLE:28`](CUSGRSEL.RPGLE:28)) transfers the full description with no character loss or padding surprises.

### Field: `SFLRRN`

- **format** — *Declared as a 5,0 numeric field ([`CUSGRSEL.RPGLE:45`](CUSGRSEL.RPGLE:45)), i.e. a 5-digit integer with no decimal places.*
  Limits the subfile to a maximum of 99,999 rows; if `CUSGRP` ever contained more records than that, the relative-record-number counter would overflow and the build would fail or wrap incorrectly.
- **initialization** — *Explicitly reset to `*ZEROS` at the start of the `ZBUILD` subroutine ([`CUSGRSEL.RPGLE:45`](CUSGRSEL.RPGLE:45)), before any subfile rows are written.*
  Ensures the subfile row numbering always restarts cleanly at 1 for the first `CUSGRP` record on every program invocation, rather than carrying over a stale value.

### Note on display-file-driven constraints

The display file `CUSGRSLD` (containing formats `ZZCTL` and `ZZSFL`) was not provided as DDS source — only the RPGLE program and the `CUSGRP` physical file were supplied. Therefore, any field-level constraints that would normally be driven by display-file keywords such as `DSPATR(MDT)` (required), `CHECK(AB)` (allow-blank), `DSPATR(PR)` (protected), edit codes, or other screen-field attributes **cannot be determined from provided code.**


# CUSGRSEL.RPGLE — Customer Group Selection

## Program Overview

CUSGRSEL is a selection-enquiry program over [`CUSGRP.PF`](CUSGRP.PF:1), the "Purchaser Groups" file. It builds a subfile listing every record in [`CUSGRP`](CUSGRP.PF:2) (code + description), displays it to the user, and — when the user selects a row — returns that row's code and description to the caller through parameters, then ends the program.

It is called by Customer Detail Maintenance (`CUSTMNT1`) and Work with Customers (`WWCUSTS`), presumably to let an operator pick a valid customer group.

**Entry parameters** (`*ENTRY PLIST`):
- `PCODE` — 2A. Output only in this program's logic: it is never read before being overwritten, only set when a selection is made. It receives `XWBNCD` (2A), the selected customer-group code. Both source and target are 2 characters, so no truncation occurs.
- `PARNAM` — 40A. Output only, set from `XWKHTX` (40A), the selected customer-group description. Both source and target are 40 characters, so no truncation occurs.

There is no logic in the program that reads an incoming value of `PCODE`/`PARNAM` to filter, pre-position, or default the list — the subfile is always built from the entire file starting at `*LOVAL` (the lowest key value), i.e. every row in [`CUSGRP`](CUSGRP.PF:1) is shown, unfiltered.

A commented-out line (`EXSR ZCLRLF`, disabled via the `C**` comment marker) shows the program once called a subroutine named `ZCLRLF` (presumably to clear the subfile) before building it; this call is inactive in the current source and `ZCLRLF` is not defined anywhere in this program, so it has no effect on current behavior.

### Subfile build logic (`ZBUILD` subroutine)
- `SFLRRN` (declared 5 digits, 0 decimals) is reset to zero.
- `SETLL *LOVAL` positions to the start of [`CUSGRP`](CUSGRP.PF:1) (keyed by `XWBNCD`, unique key).
- The file is read forward sequentially (`READ(N) CUSGRP`) with indicator 31 signaling end-of-file/no-record.
- While indicator 31 is off (a record was found): `SFLRRN` is incremented by 1 and used as the relative record number for a `WRITE` of subfile record format `ZZSFL`, carrying forward `XWBNCD` and `XWKHTX` from the just-read `CUSGRP` record (same-named fields, so values move across unchanged). The next record is then read.
- After the loop, if `SFLRRN > 0` (at least one row was written), indicator 31 is explicitly forced back to `'1'`. This reuses indicator 31 — no longer as an end-of-file signal but apparently as a flag that the subfile has at least one record, likely consumed by the display file (e.g. to control `SFLDSP`/`SFLDSPCTL` or an empty-list message). The DDS source for the display file was not provided, so this cannot be fully confirmed.

### Main processing loop
The program loops (`DOW *IN03 = '0' AND *IN12 = '0'`) — i.e. continues as long as neither indicator 03 nor indicator 12 is on:
1. Display/read format `ZZCTL` via `EXFMT` (the subfile control format, which presumably contains the `ZZSFL` subfile).
2. If indicator 03 (Exit, by standard IBM i convention) or indicator 12 (Cancel, by standard IBM i convention) is on, the loop ends immediately (`LEAVE`) with no selection returned.
3. Otherwise, the program issues `READC ZZSFL` (read next changed/selected subfile record) with indicator 30 signaling "no record found."
   - If indicator 30 is off (a changed/selected record WAS found): the program copies `XWBNCD` into `PCODE` and `XWKHTX` into `PARNAM`, then leaves the loop immediately. Only the single, first selected subfile record is processed per screen display — the program does not continue scanning for additional selected rows.
   - A further line, `MOVEL XWKSTY PARSTS`, is commented out (inactive). `XWKSTY` is not a field defined in [`CUSGRP.PF`](CUSGRP.PF:1), so its origin/meaning cannot be determined from the provided code; it has no effect on current behavior since the line is disabled.
   - If indicator 30 is on (no row selected/changed), the loop repeats, redisplaying the screen.
4. Once the loop ends (by Exit, Cancel, or a selection being made), `*INLR` is set on and the program issues `RETURN`, ending and handing control back to the caller with whatever values are currently in `PCODE`/`PARNAM` (unchanged from input if the user exited/cancelled without selecting).

No DDS source for the display file (`CUSGRSLD`) was provided in the supplied files, so field attributes, protection/edit keywords, screen layout, headings, and literal text cannot be determined from the provided code.

## User Interface

### Customer Group Selection List

**Type:** subfile. **Category:** standalone (the list is always built from the entire [`CUSGRP`](CUSGRP.PF:1) file starting at `*LOVAL`; no incoming parameter filters or drives what the list shows, so it does not meet the requirement for lookup/drilldown classification despite returning a value and ending the program like a lookup would).

**Purpose:** lets the operator browse every customer group on file and pick one, so the calling program (`CUSTMNT1` or `WWCUSTS`) can use the selected group code and description.

**Record formats used:** `ZZCTL` (displayed via `EXFMT`, the subfile control format) and `ZZSFL` (the subfile detail format, written one row per [`CUSGRP`](CUSGRP.PF:1) record, with relative record numbers tracked in `SFLRRN`).

**What it displays:** one row per customer group in the file, in ascending key (`XWBNCD`) order, each row carrying `XWBNCD` (customer group code) and `XWKHTX` (description).

**How users interact with it:** the user selects a row (the row-selection mechanism itself — e.g. an option/selection field or cursor-sensitive select — is defined in the display file DDS, which was not provided, so the exact field/method cannot be determined from the provided code). Only the first row the program detects as changed/selected via `READC` is processed; selecting it returns its code and description to the caller and ends the program. Clicking the Exit or Cancel button (indicators 03/12) ends the program without returning a selection.

**Navigation:** reached only by being called from `CUSTMNT1` or `WWCUSTS`; there is no menu entry for it described in the provided code. On selection, Exit, or Cancel, the program sets `*INLR` on and returns control directly to its caller — it does not call another program by name, so it does not drill down.

**Valid values/options enforced:** none determinable from the provided code — no DDS was supplied, so field-level edit/validity checks (if any) on the display file cannot be confirmed. The program's own logic enforces no selection validation beyond detecting whether a subfile row was changed/selected.

## Error Handling

This program has no explicit error handling coded (no `MONMSG`, no explicit error messages built or sent, no validation of input parameters). The only "error-like" signals used are ordinary loop-control indicators:

- `indicator 31` — *End-of-file / no-record signal during the subfile build and file read, not a true error.*
  Set on by `READ(N) CUSGRP` when there are no more records to read while building the subfile. This is normal end-of-loop behavior, not a failure condition. After the build loop, the program repurposes this same indicator (forcing it to `'1'` if `SFLRRN > 0`), presumably as a "subfile has data" flag consumed by the display file; this cannot be fully confirmed without the DDS source.

- `indicator 30` — *No subfile row was selected/changed.*
  Set on by `READC ZZSFL` when there is no next changed record to read (i.e., the user pressed Enter without selecting a row). This simply causes the screen to redisplay; it is not reported to the user as an error.

Because no `MONMSG` or error-indicator handling is coded around the file operations (`SETLL`, `READ(N)` on [`CUSGRP`](CUSGRP.PF:1), `WRITE`/`READC` on `ZZSFL`, or the `EXFMT`), any genuine I/O failure (e.g., [`CUSGRP`](CUSGRP.PF:1) not found/not allocatable, a record-format mismatch, or a workstation I/O error) is not caught by this program. Such a failure would surface as an unhandled RPG runtime exception/escape message, abnormally ending the program (and, absent handling in the caller, likely abnormally ending the calling program's call as well). No recovery, retry, or user-facing error message is coded for this scenario in the provided source.