## Program Overview

### Purpose and business context

`DISTSSEL.RPGLE` is a **Distributor Selection** subfile program. Its sole business purpose is to let a user browse the list of distributors held in the [`DISTS.PF`](DISTS.PF:1) master file and pick one, returning the selected distributor's code and name to whatever program called it.

It is not run interactively as a stand-alone menu option; it is invoked as a **callable selection utility** by other programs that need the operator to pick a distributor:
- `CUSTMNT1` (Customer Detail Maintenance)
- `WWCUSTS` (Work with Customers)

These calling programs pass two parameters by reference, and `DISTSSEL` fills them in (or leaves them untouched) depending on whether the user makes a selection or cancels.

### Invocation / parameter interface

Defined in the `*ENTRY` parameter list at [`DISTSSEL.RPGLE:61`](DISTSSEL.RPGLE:61):

| Parameter | Declared size | Direction (as used in this program) | Business meaning |
|---|---|---|---|
| `PCODE`  | 2A  | Output only (never read by this program) | Receives the selected distributor's code, moved left from `DSDCDE` ([`DISTS.PF:2`](DISTS.PF:2)) |
| `PARNAM` | 34A | Output only (never read by this program) | Receives the selected distributor's name, moved left from `DNAME` ([`DISTS.PF:3`](DISTS.PF:3)) |

Important nuance: `PCODE` is **never read or tested** anywhere in the program logic before it is overwritten. Even though its name suggests it could be used by the caller to pass in a starting/filter code, this program applies no such filtering — it always loads the entire `DISTS` file into the subfile from the lowest key value, regardless of what value is passed in `PCODE` on entry. If the user cancels out of the screen instead of selecting a row, neither `PCODE` nor `PARNAM` is assigned by this program at all — they are returned to the caller exactly as they were passed in (unchanged).

### Major processing steps (in order)

1. **Build the subfile** (`ZBUILD` subroutine, [`DISTSSEL.RPGLE:40`](DISTSSEL.RPGLE:40)):
   - Reset the subfile relative-record-number field `SFLRRN` to zero.
   - Position the `DISTS` file at `*LOVAL` (the lowest possible key value) via `SETLL`.
   - Read the file sequentially forward (`READ(N)`) under indicator 31 (end-of-file indicator for this read).
   - For every record read, increment `SFLRRN` by 1 and `WRITE` a corresponding subfile record (`ZZSFL`) — the whole `DISTS` file is loaded into the subfile, unfiltered, in ascending `DSDCDE` key sequence.
   - Continue until `READ(N)` reaches end-of-file (indicator 31 turns on).
   - After the loop, if at least one record was written (`SFLRRN > 0`), indicator 31 is explicitly forced on (`MOVE '1' *IN31`). Since indicator 31 would already be on at this point (the loop only exits when it is on), this statement has no observable effect on program flow here; its only plausible purpose would be to drive a screen-level keyword (e.g. enabling subfile display) in the display file. **The exact screen effect of indicator 31 cannot be determined from the provided code**, because the display file DDS source (`DISTSSLD`) was not supplied — only its F-spec declaration is visible.

2. **Interactive selection loop** (mainline, [`DISTSSEL.RPGLE:14`](DISTSSEL.RPGLE:14)–[`DISTSSEL.RPGLE:32`](DISTSSEL.RPGLE:32)):
   - Loop while indicator 03 is off **and** indicator 12 is off.
   - Display the subfile control screen format `ZZCTL` (`EXFMT`).
   - If indicator 03 is on **or** indicator 12 is on (Exit/Cancel request), leave the loop immediately — no parameter is set, so `PCODE`/`PARNAM` pass back to the caller unchanged.
   - Otherwise, read the next changed subfile record with `READC ZZSFL` under indicator 30.
     - If indicator 30 is off (a selected/changed subfile record was found): move the record's `DSDCDE` into `PCODE` and `DNAME` into `PARNAM`, then leave the loop — this is the normal "user picked a row" exit path.
     - If indicator 30 is on (no changed record found), the loop repeats, redisplaying the screen so the user can page/scroll or make a selection.

3. **Program termination**: set `*INLR` on and `RETURN`. The program performs a complete build-and-display cycle on every call; it is not designed to maintain state across calls (no reuse of a previously built subfile).

### Files, data sources, and access

| Name | Type | Access mode | Key fields | Notes |
|---|---|---|---|---|
| `DISTSSLD` | Workstation (display) file, combined, externally described | Read/write (interactive, via `EXFMT`/`READC`) | N/A | Declared at [`DISTSSEL.RPGLE:4`](DISTSSEL.RPGLE:4)-[`DISTSSEL.RPGLE:5`](DISTSSEL.RPGLE:5). Contains subfile `ZZSFL` (with RRN control field `SFLRRN`) and control format `ZZCTL` used for display. A third format, `CFSTSCR`, is referenced only in a **commented-out, non-executable** `EXFMT` statement ([`DISTSSEL.RPGLE:12`](DISTSSEL.RPGLE:12)) — this is dead code and `CFSTSCR` is never actually displayed. The DDS source for `DISTSSLD` was **not provided** in the workspace, so exact subfile field names/attributes, screen layout, and the semantic meaning of indicators 03/12/30/31 as used on the screen cannot be determined from the provided code; they are inferred here only from how the RPG logic uses them (03/12 behave as Exit/Cancel actions, 30 as the subfile-read-not-found indicator, 31 as the DISTS end-of-file indicator during the build). |
| `DISTS` | Physical file, externally described, keyed | Read only (`SETLL` + `READ(N)`, sequential, full procedural) | `DSDCDE` (ascending, the only key) | Declared at [`DISTSSEL.RPGLE:6`](DISTSSEL.RPGLE:6); DDS at [`DISTS.PF:1`](DISTS.PF:1)-[`DISTS.PF:4`](DISTS.PF:4). Single record format `RPRODS` with two fields: `DSDCDE` (2A, "Code") and `DNAME` (34A, "Description"). The entire file is read from the lowest key value every time the program builds the subfile; no selection/filter criteria are applied. |

### Other programs / external integration

- This program makes **no `CALL` to any other program or service** — there is no outbound integration in the provided source. Its only internal structuring is the local subroutine `ZBUILD`.
- It is called **by** `CUSTMNT1` and `WWCUSTS` (per the supplied description), which pass `PCODE` (2A) and `PARNAM` (34A) and expect them populated with a chosen distributor's code/name on return, or left unchanged if the user cancels.

### Unused / dead / indeterminate items

- [`DISTSSEL.RPGLE:12`](DISTSSEL.RPGLE:12): `EXFMT CFSTSCR` is commented out — dead code, never executes. The `CFSTSCR` format's purpose cannot be determined from the provided code.
- [`DISTSSEL.RPGLE:26`](DISTSSEL.RPGLE:26): `MOVE DSNAME PNAME` is commented out — dead code. Fields `DSNAME` and `PNAME` are not declared or referenced anywhere else in this source; their intended purpose cannot be determined from the provided code.
- The incoming value of `PCODE` is never read or used by this program's logic (no pre-positioning or filtering of `DISTS` based on it), despite its name suggesting it might be an input filter.
- The display file `DISTSSLD`'s DDS source was not included in the provided files, so screen layout, subfile field list, field attributes/constraints, and the full semantic meaning of indicators 03, 12, 30, and 31 at the screen level cannot be determined from the provided code — only their effect on this program's control flow is documented above.


## How It Works

This program is a single-pass, interactive subfile picker. There is no persistent state between calls and no batch processing — every call rebuilds the subfile from scratch, then drives one display/response loop until the user exits or selects a row. It is organized below in the order execution actually occurs.

### Startup: building the subfile (`ZBUILD` subroutine)

Before any screen is shown, the mainline unconditionally calls the `ZBUILD` subroutine ([`DISTSSEL.RPGLE:11`](DISTSSEL.RPGLE:11), subroutine body at [`DISTSSEL.RPGLE:40`](DISTSSEL.RPGLE:40)). This subroutine loads the entire `DISTS` file into the subfile `ZZSFL` every time the program runs:

- **Reset RRN:** `SFLRRN` (the subfile relative-record-number control field) is set to zero (`MOVE *ZEROS SFLRRN`, [`DISTSSEL.RPGLE:44`](DISTSSEL.RPGLE:44)), declared as a 5,0 numeric field.
- **Position at start of file:** `SETLL *LOVAL` on `DISTS` ([`DISTSSEL.RPGLE:45`](DISTSSEL.RPGLE:45)) positions the cursor before the lowest possible key value of `DSDCDE`, the file's only key field.
- **No filter on `PCODE`:** Although the entry parameter `PCODE` (2A) is available at this point, it is never read or compared — the file is always read from the very beginning, in full. There is no business rule that restricts which distributors are loaded; this is a complete, unfiltered listing every time.
- **Sequential load loop:** `READ(N) DISTS` ([`DISTSSEL.RPGLE:46`](DISTSSEL.RPGLE:46)) reads forward through `DISTS` in ascending `DSDCDE` order, setting indicator 31 on at end-of-file. The loop ([`DISTSSEL.RPGLE:47`](DISTSSEL.RPGLE:47)–[`DISTSSEL.RPGLE:51`](DISTSSEL.RPGLE:51)) runs **while indicator 31 is off**:
  - **Increment RRN:** `ADD 1 SFLRRN` for each record read.
  - **Write subfile record:** `WRITE ZZSFL` adds one subfile row per `DISTS` record, implicitly carrying that record's `DSDCDE` and `DNAME` values into the subfile record format (via the program's input buffer — no explicit field-to-field moves are coded for the write, since `ZZSFL`'s output fields share names with the active `DISTS` record fields in the program's record level fields).
  - **Read next record:** `READ(N) DISTS` again, repeating until indicator 31 turns on.
  - Because this is a direct `SETLL`/`READ(N)` sequential load (not a keyed random read followed by a "next" loop), **every** record in `DISTS`, including the very first one in key sequence, is written to the subfile — there is no "first record excluded" concern here since the initial positioning is `SETLL *LOVAL` (a position-before-first, not a keyed read of a specific record).
- **Post-loop indicator fix-up:** After the loop ends, if `SFLRRN > 0` (at least one distributor record was written), the code explicitly does `MOVE '1' *IN31` ([`DISTSSEL.RPGLE:52`](DISTSSEL.RPGLE:52)–[`DISTSSEL.RPGLE:54`](DISTSSEL.RPGLE:54)). **This is vestigial/no-op logic**: indicator 31 is already guaranteed to be `'1'` at this point because the loop's exit condition is precisely "indicator 31 equals `'1'`" — the loop cannot exit any other way. This statement cannot change program flow. Its only conceivable purpose would be to ensure indicator 31 is explicitly on for a screen-level DDS condition (e.g. enabling display of the subfile or a "records exist" message), but **the effect, if any, on the display file cannot be determined from the provided code**, since the DDS source for `DISTSSLD` was not supplied — only the F-spec is visible ([`DISTSSEL.RPGLE:4`](DISTSSEL.RPGLE:4)–[`DISTSSEL.RPGLE:5`](DISTSSEL.RPGLE:5)).
- If `DISTS` is empty (`SFLRRN` stays `0`), indicator 31 is left on from the read loop's natural end-of-file, and no subfile records exist when the screen is first shown.

### Main interactive loop: the selection screen (`ZZCTL` format)

After the subfile is built, the mainline enters a `DOWEQ`/`ANDEQ` loop ([`DISTSSEL.RPGLE:14`](DISTSSEL.RPGLE:14)–[`DISTSSEL.RPGLE:32`](DISTSSEL.RPGLE:32)) that continues **while indicator 03 is off AND indicator 12 is off**. Note there is a commented-out `EXFMT CFSTSCR` immediately before this loop ([`DISTSSEL.RPGLE:12`](DISTSSEL.RPGLE:12)) — this is dead code, never executed, and the format `CFSTSCR`'s purpose cannot be determined from the provided code.

Each pass through the loop:

- **Display the screen:** `EXFMT ZZCTL` ([`DISTSSEL.RPGLE:17`](DISTSSEL.RPGLE:17)) writes and reads the control record format `ZZCTL`, which presumably displays the `ZZSFL` subfile built above (its layout and exact relationship to `ZZCTL` cannot be confirmed from the provided code, since the DDS source was not supplied). This is where the user sees the list of distributors and can page through them or key a selection.
- **Exit/Cancel check:** `*IN03 IFEQ '1' OREQ *IN12 EQ '1'` ([`DISTSSEL.RPGLE:19`](DISTSSEL.RPGLE:19)–[`DISTSSEL.RPGLE:20`](DISTSSEL.RPGLE:20)) — if indicator 03 is on **or** indicator 12 is on after the screen is returned, the program executes `LEAVE` ([`DISTSSEL.RPGLE:21`](DISTSSEL.RPGLE:21)), immediately breaking out of the main loop.
  - **Surprising behavior:** this exits the loop (and the program proceeds straight to termination) **without ever assigning `PCODE` or `PARNAM`**. The two output parameters are left exactly as the calling program passed them in — there is no explicit "clear" or "blank out" of these fields on cancel. A developer relying on the "obvious" pattern (cancel = blank the output) would be wrong; this program simply does nothing to the parameters on cancel.
  - Indicators 03 and 12 are standard response indicators tied to named actions (commonly an Exit action and a Cancel action, respectively, by IBMi convention), but their exact assignment is defined in the DDS, which was not provided, so this is an inference from naming convention and usage pattern, not a confirmed fact from source.
- **Selection check:** if neither exit indicator is on, the program reads the next changed/selected subfile record: `READC ZZSFL` under indicator 30 ([`DISTSSEL.RPGLE:24`](DISTSSEL.RPGLE:24)).
  - **Indicator 30 is the READC result/not-found indicator.** It is set on by the `READC` operation itself when there is no next changed subfile record to return; it is off when a changed record is successfully returned. (This indicator is exercised directly by this operation — it is not dead code.)
  - **Row selected (indicator 30 off):** the program moves the selected subfile record's fields to the output parameters and leaves the loop:
    - `MOVEL DSDCDE PCODE` ([`DISTSSEL.RPGLE:27`](DISTSSEL.RPGLE:27)) — moves the subfile row's `DSDCDE` (2A) left-adjusted into `PCODE` (2A). Both fields are the same declared length (2A), so no truncation or padding beyond normal left-adjust `MOVEL` semantics occurs.
    - `MOVEL DNAME PARNAM` ([`DISTSSEL.RPGLE:28`](DISTSSEL.RPGLE:28)) — moves the subfile row's `DNAME` (34A) left-adjusted into `PARNAM` (34A). Both fields are the same declared length (34A), so the full description is carried across with no truncation.
    - **Important caution on field provenance:** `DSDCDE` and `DNAME` here refer to the subfile record's current fields (populated by the `READC` from the row the user selected in `ZZSFL`), which were themselves populated at build time from the `DISTS` physical file's `RPRODS` record format fields of the same names ([`DISTS.PF:2`](DISTS.PF:2)-[`DISTS.PF:3`](DISTS.PF:3)). Since the DDS for the subfile record format itself was not provided, it cannot be independently confirmed from source that the subfile field names are identical to (and not merely similarly-named overlays of) the physical file's fields — this is inferred from the absence of any other move/assignment populating the subfile's display fields during the build loop. There is no separate data structure overlay involved for these two fields in this program (unlike `PCODE`/`PARNAM`, which are plain entry parameters, not structure subfields).
    - `LEAVE` ([`DISTSSEL.RPGLE:29`](DISTSSEL.RPGLE:29)) exits the main loop immediately after the moves — this is the normal "user picked a distributor" exit path.
  - **No row selected (indicator 30 on):** the `IFEQ`/`ENDIF` block is skipped entirely (no parameter moves, no `LEAVE`), and the outer `DOWEQ` loop repeats, redisplaying `ZZCTL` so the user can continue paging/scrolling or make a selection. This is the normal "just browsing" path — the screen keeps redisplaying until the user either selects a row or clicks the Exit button or Cancel button.
- **Dead code within the build/selection path:** `MOVE DSNAME PNAME` ([`DISTSSEL.RPGLE:26`](DISTSSEL.RPGLE:26)) is commented out and never executes. Neither `DSNAME` nor `PNAME` is declared or used anywhere else in this program — their intended business purpose cannot be determined from the provided code.

### Program termination

Once the loop is left (via either the Exit/Cancel path or the row-selection path), the program falls through to the common termination code ([`DISTSSEL.RPGLE:34`](DISTSSEL.RPGLE:34)–[`DISTSSEL.RPGLE:35`](DISTSSEL.RPGLE:35)):

- `MOVE '1' *INLR` sets Last Record on.
- `RETURN` ends the program, passing control back to the caller with `PCODE`/`PARNAM` either freshly populated (selection path) or unchanged from entry (cancel path).

There is no separate "confirm" screen, no validation of the selected distributor beyond what the subfile/`READC` mechanism itself provides, and no additional business rule (e.g. active/inactive distributor filtering, authority checks, or date-based rules) anywhere in the provided source — the entire business logic of this program is: load all distributors unfiltered, let the user browse/select or cancel, and return the chosen code/name (or nothing) to the caller.

### Indicators summary (as used in this program's control flow only)

| Indicator | Role in this program | Source evidence |
|---|---|---|
| 03 | Loop-exit / Exit condition, checked each pass after `EXFMT ZZCTL` | [`DISTSSEL.RPGLE:14`](DISTSSEL.RPGLE:14), [`DISTSSEL.RPGLE:19`](DISTSSEL.RPGLE:19) |
| 12 | Loop-exit / Cancel condition, checked each pass after `EXFMT ZZCTL` (ORed with 03) | [`DISTSSEL.RPGLE:15`](DISTSSEL.RPGLE:15), [`DISTSSEL.RPGLE:20`](DISTSSEL.RPGLE:20) |
| 30 | `READC ZZSFL` result indicator — on when no changed subfile record is available, off when a selected row is returned | [`DISTSSEL.RPGLE:24`](DISTSSEL.RPGLE:24)–[`DISTSSEL.RPGLE:25`](DISTSSEL.RPGLE:25) |
| 31 | `READ(N) DISTS` end-of-file indicator during subfile build; forced on again (no-op) after the build loop if any records were written | [`DISTSSEL.RPGLE:46`](DISTSSEL.RPGLE:46)–[`DISTSSEL.RPGLE:53`](DISTSSEL.RPGLE:53) |

The exact screen-level (DDS) meaning/conditioning of these indicators — e.g. which action indicator 03 or 12 is tied to, or what indicator 31 conditions on the display — **cannot be determined from the provided code**, since the `DISTSSLD` display file DDS source was not included; only its F-spec declaration ([`DISTSSEL.RPGLE:4`](DISTSSEL.RPGLE:4)–[`DISTSSEL.RPGLE:5`](DISTSSEL.RPGLE:5)) is available.


## Data Value Mappings

> Note: The display file DDS source for `DISTSSLD` was **not provided** in the workspace (only the F-spec declaration at [`DISTSSEL.RPGLE:4`](DISTSSEL.RPGLE:4)-[`DISTSSEL.RPGLE:5`](DISTSSEL.RPGLE:5) is available). No field in `DISTS.PF` (`DSDCDE`, `DNAME`) carries an enumerated/coded set of business values — both are free-form code/description text. The only fields in the provided source that take a specific, business-meaningful set of coded values are the RPG indicators that drive program control flow. These are documented below in place of a true "field," since they function as the program's coded-value flags.

### Field: `*IN03`

- **'0'** — *Screen not yet exited.*

  While off, the main `DOWEQ` loop at [`DISTSSEL.RPGLE:14`](DISTSSEL.RPGLE:14) continues to redisplay the `ZZCTL` format.
- **'1'** — *Exit requested.*

  When on after `EXFMT ZZCTL` ([`DISTSSEL.RPGLE:19`](DISTSSEL.RPGLE:19)), the program immediately leaves the main loop without setting `PCODE`/`PARNAM`, by convention this is tied to an Exit action, but the exact DDS action assignment cannot be determined from the provided code.

### Field: `*IN12`

- **'0'** — *Screen not yet cancelled.*

  While off (and `*IN03` is also off), the main `DOWEQ` loop at [`DISTSSEL.RPGLE:14`](DISTSSEL.RPGLE:14)-[`DISTSSEL.RPGLE:15`](DISTSSEL.RPGLE:15) continues.
- **'1'** — *Cancel requested.*

  When on after `EXFMT ZZCTL` ([`DISTSSEL.RPGLE:20`](DISTSSEL.RPGLE:20)), the program immediately leaves the main loop without setting `PCODE`/`PARNAM`, by convention this is tied to a Cancel action, but the exact DDS action assignment cannot be determined from the provided code.

### Field: `*IN30`

- **'0'** — *A changed/selected subfile record was returned by `READC`.*

  The program moves that row's `DSDCDE`/`DNAME` into `PCODE`/`PARNAM` and leaves the loop ([`DISTSSEL.RPGLE:25`](DISTSSEL.RPGLE:25)-[`DISTSSEL.RPGLE:29`](DISTSSEL.RPGLE:29)) — this is the "user picked a distributor" outcome.
- **'1'** — *No changed/selected subfile record is available.*

  `READC ZZSFL` ([`DISTSSEL.RPGLE:24`](DISTSSEL.RPGLE:24)) sets this on when the user has not keyed a selection; the program skips the move block and redisplays the screen so the user can keep browsing.

### Field: `*IN31`

- **'0'** — *More `DISTS` records remain to be read during subfile build.*

  The build loop at [`DISTSSEL.RPGLE:47`](DISTSSEL.RPGLE:47)-[`DISTSSEL.RPGLE:51`](DISTSSEL.RPGLE:51) continues reading and writing subfile rows while this is off.
- **'1'** — *End of the `DISTS` file reached during the sequential `READ(N)` load.*

  Set on automatically by `READ(N) DISTS` at end-of-file ([`DISTSSEL.RPGLE:46`](DISTSSEL.RPGLE:46)/[`DISTSSEL.RPGLE:50`](DISTSSEL.RPGLE:50)); also explicitly forced to `'1'` again after the loop if `SFLRRN > 0` ([`DISTSSEL.RPGLE:52`](DISTSSEL.RPGLE:52)-[`DISTSSEL.RPGLE:54`](DISTSSEL.RPGLE:54)), though this second assignment is a no-op since the loop cannot exit with the indicator in any other state.

## Business Constants

- **`*LOVAL` — positioning key for subfile build** — `*LOVAL` — *Ensures the subfile always starts from the very first distributor in `DSDCDE` key sequence.*

  Used in `SETLL *LOVAL DISTS` ([`DISTSSEL.RPGLE:45`](DISTSSEL.RPGLE:45)); if a different starting point were used instead, the subfile would omit distributors that sort before that point, silently breaking the "browse all distributors" business intent.

- **`*ZEROS` — initial value of `SFLRRN`** — `*ZEROS` — *Guarantees the subfile relative-record-number counter starts at 0 before the first row is written on every call.*

  Set via `MOVE *ZEROS SFLRRN` ([`DISTSSEL.RPGLE:44`](DISTSSEL.RPGLE:44)); if this reset were omitted, `SFLRRN` would retain a stale value from a prior invocation (if the program were ever reused without re-initialization), causing subfile row numbering/relative positions to be wrong or to start writing over unexpected relative record numbers.

- **`'1'` — forced value for `*IN31` after a non-empty build** — `'1'` — *Intended to assert "end of file / records exist" state, likely for a screen-level DDS condition.*

  Set via `MOVE '1' *IN31` only when `SFLRRN > 0` ([`DISTSSEL.RPGLE:52`](DISTSSEL.RPGLE:52)-[`DISTSSEL.RPGLE:54`](DISTSSEL.RPGLE:54)); because the read loop can only exit once indicator 31 is already `'1'`, this assignment is redundant for RPG control flow — if removed, program behavior in this source would not change, though any undocumented DDS-side use of indicator 31 (not visible in the provided files) could theoretically be affected.

- **`'1'` — value for `*INLR` at termination** — `'1'` — *Standard RPG convention marking the program as ending its activation group / not retaining state (Last Record indicator).*

  Set via `MOVE '1' *INLR` ([`DISTSSEL.RPGLE:34`](DISTSSEL.RPGLE:34)); if this were left off, the program would remain active, and open files/data would persist between calls in a way inconsistent with this program's build-fresh-every-call design.

- **`2` — declared length of `PCODE` / `DSDCDE`** — `2` — *A distributor code is always exactly 2 characters.*

  Declared on the `*ENTRY PLIST` ([`DISTSSEL.RPGLE:62`](DISTSSEL.RPGLE:62)) and in `DISTS.PF` ([`DISTS.PF:2`](DISTS.PF:2)); if this size changed, both the physical file and every calling program's parameter definition (`CUSTMNT1`, `WWCUSTS`) would need to change in lockstep, since `MOVEL DSDCDE PCODE` ([`DISTSSEL.RPGLE:27`](DISTSSEL.RPGLE:27)) relies on matching lengths with no truncation/padding logic coded.

- **`34` — declared length of `PARNAM` / `DNAME`** — `34` — *A distributor name/description is always stored and passed as exactly 34 characters.*

  Declared on the `*ENTRY PLIST` ([`DISTSSEL.RPGLE:63`](DISTSSEL.RPGLE:63)) and in `DISTS.PF` ([`DISTS.PF:3`](DISTS.PF:3)); if this size changed, `MOVEL DNAME PARNAM` ([`DISTSSEL.RPGLE:28`](DISTSSEL.RPGLE:28)) would either truncate longer descriptions or leave trailing blanks for shorter ones, with no explicit handling coded for a mismatch.

- **`5,0` — declared size of `SFLRRN`** — `5,0` (numeric, zero decimals) — *Caps the number of distributor rows the subfile can hold at 99,999.*

  Declared at [`DISTSSEL.RPGLE:44`](DISTSSEL.RPGLE:44); if the `DISTS` file ever grows beyond 99,999 records, the `ADD 1 SFLRRN` loop ([`DISTSSEL.RPGLE:48`](DISTSSEL.RPGLE:48)) would overflow this field, which would need to be resized (along with the subfile's RRN control field) to support a larger distributor list.

## Field Constraints

> Note: No `DSPATR(MDT)` or `CHECK(AB)` keywords can be identified because the display file DDS source for `DISTSSLD` was not provided — only its F-spec declaration is available ([`DISTSSEL.RPGLE:4`](DISTSSEL.RPGLE:4)-[`DISTSSEL.RPGLE:5`](DISTSSEL.RPGLE:5)). Screen-level constraints (required, allow-blank, display attributes) for the subfile/control format fields **cannot be determined from the provided code**. The constraints below are derived solely from the physical file DDS ([`DISTS.PF`](DISTS.PF:1)) and the RPG entry parameter list ([`DISTSSEL.RPGLE:61`](DISTSSEL.RPGLE:61)-[`DISTSSEL.RPGLE:63`](DISTSSEL.RPGLE:63)).

### Field: `DSDCDE`

- **length** — *Fixed at 2 alphanumeric characters.*

  Declared `2A` in `DISTS.PF` ([`DISTS.PF:2`](DISTS.PF:2)); the distributor code must always fit this width when stored or compared.
- **other (key field)** — *`DSDCDE` is the sole key field of `DISTS`, declared ascending (`K DSDCDE`, [`DISTS.PF:4`](DISTS.PF:4)).*

  This enforces uniqueness of distributor codes and determines the ascending sequence in which distributors are loaded into the subfile during `ZBUILD` ([`DISTSSEL.RPGLE:40`](DISTSSEL.RPGLE:40)-[`DISTSSEL.RPGLE:55`](DISTSSEL.RPGLE:55)).

### Field: `DNAME`

- **length** — *Fixed at 34 alphanumeric characters.*

  Declared `34A` in `DISTS.PF` ([`DISTS.PF:3`](DISTS.PF:3)); the distributor description/name must always fit this width when stored, displayed, or passed back via `PARNAM`.

### Field: `PCODE`

- **length** — *Fixed at 2 alphanumeric characters, matching `DSDCDE`.*

  Declared `2` on the `*ENTRY PLIST` ([`DISTSSEL.RPGLE:62`](DISTSSEL.RPGLE:62)); this parameter is populated only when the user selects a row (`MOVEL DSDCDE PCODE`, [`DISTSSEL.RPGLE:27`](DISTSSEL.RPGLE:27)) and is otherwise left unchanged from what the caller passed in.
- **other (output-only in this program)** — *The incoming value of `PCODE` is never read or used to filter/position the `DISTS` file.*

  Despite its name suggesting it could be an input filter, `ZBUILD` always loads the entire `DISTS` file unfiltered from `*LOVAL` ([`DISTSSEL.RPGLE:45`](DISTSSEL.RPGLE:45)), so any incoming value of `PCODE` has no effect on this program's behavior.

### Field: `PARNAM`

- **length** — *Fixed at 34 alphanumeric characters, matching `DNAME`.*

  Declared `34` on the `*ENTRY PLIST` ([`DISTSSEL.RPGLE:63`](DISTSSEL.RPGLE:63)); this parameter is populated only when the user selects a row (`MOVEL DNAME PARNAM`, [`DISTSSEL.RPGLE:28`](DISTSSEL.RPGLE:28)) and is otherwise left unchanged from what the caller passed in.

### Field: `SFLRRN`

- **initialization** — *Must be reset to zero at the start of every subfile build.*

  `MOVE *ZEROS SFLRRN` ([`DISTSSEL.RPGLE:44`](DISTSSEL.RPGLE:44)) ensures subfile relative record numbering restarts from 1 for the first row written on every call, since the program is rebuilt fresh on every invocation.
- **range** — *Numeric, 5 digits, 0 decimals (maximum value 99,999).*

  Declared at [`DISTSSEL.RPGLE:44`](DISTSSEL.RPGLE:44); this bounds the maximum number of distributor rows (`DISTS` records) that can be loaded into the subfile in a single call of this program.


# DISTSSEL.RPGLE — User Interface & Error Handling

## User Interface

> **Note on source availability:** Only the F-spec declaration of the display file is present in the workspace — `FDISTSSLD  CF   E             WORKSTN` with `SFILE(ZZSFL:SFLRRN)` ([`DISTSSEL.RPGLE:4`](DISTSSEL.RPGLE:4)-[`DISTSSEL.RPGLE:5`](DISTSSEL.RPGLE:5)). The DDS source for `DISTSSLD` itself was **not provided**, so exact field layout, field-level editable/protected attributes, `DSPATR`/`CHECK` keywords, and the literal meaning of each indicator at the screen (panel) level **cannot be determined from the provided code**. The description below documents everything that **can** be determined — the record formats referenced, the subfile-build logic, the control-flow role of indicators 03/12/30/31, and the parameter hand-off behavior.

### ZZCTL / ZZSFL (Distributor Selection Subfile Screen)

**Type:** subfile — the program declares a subfile `ZZSFL` controlled by relative record number field `SFLRRN` via the `SFILE(ZZSFL:SFLRRN)` keyword ([`DISTSSEL.RPGLE:5`](DISTSSEL.RPGLE:5)), and reads back a selected row with `READC ZZSFL` ([`DISTSSEL.RPGLE:24`](DISTSSEL.RPGLE:24)) — the row-based, page-at-a-time list pattern that defines the subfile type.

**Category:** lookup — the program is not reached on its own; per the program description it is called only by `CUSTMNT1` (Customer Detail Maintenance) and `WWCUSTS` (Work with Customers). It is invoked with incoming parameters `PCODE` and `PARNAM` ([`DISTSSEL.RPGLE:61`](DISTSSEL.RPGLE:61)-[`DISTSSEL.RPGLE:63`](DISTSSEL.RPGLE:63)), and when the user selects a row the program sets `PCODE` and `PARNAM` to the picked record's values and ends the program (`*INLR = '1'` then `RETURN`, [`DISTSSEL.RPGLE:34`](DISTSSEL.RPGLE:34)-[`DISTSSEL.RPGLE:35`](DISTSSEL.RPGLE:35)), handing control back to the caller — the defining lookup behavior. Note the caveat: although `PCODE` arrives as an incoming parameter, it is never read or used anywhere in the program's logic to filter or pre-position the list (the subfile is always built from the entire `DISTS` file, unfiltered — see below). So while the invocation/return pattern matches "lookup" exactly, the incoming parameter does not actually drive which rows are shown, unlike a strict filter-driven lookup.

**Purpose:** Let the user browse the full list of distributors on file (`DISTS`) and pick one, returning that distributor's code and description to the calling program (`CUSTMNT1` or `WWCUSTS`).

**Record formats used:** `ZZSFL` (the subfile detail format, one row per `DISTS` record), `ZZCTL` (the subfile control format that is actually displayed via `EXFMT ZZCTL`, [`DISTSSEL.RPGLE:17`](DISTSSEL.RPGLE:17)). A third format, `CFSTSCR`, appears only in a commented-out line (`C***  EXFMT CFSTSCR`, [`DISTSSEL.RPGLE:12`](DISTSSEL.RPGLE:12)) — this is dead/non-executable code and is never actually displayed; it is not part of the live screen flow.

**How the list is built:** Before the screen is first shown, the program runs subroutine `ZBUILD` ([`DISTSSEL.RPGLE:40`](DISTSSEL.RPGLE:40)-[`DISTSSEL.RPGLE:55`](DISTSSEL.RPGLE:55)), which positions to the lowest key value of `DISTS` (`SETLL *LOVAL`) and sequentially reads every record (`READ(N)`), writing one subfile row (`WRITE ZZSFL`) per `DISTS` record until end-of-file. Every record in `DISTS` is loaded, in ascending key (`DSDCDE`) order, with no selection or filter criteria applied — the list is always the complete distributor file, regardless of what parameters the caller passed in. The subfile is built exactly once, before the display loop begins; it is never rebuilt during the loop.

**How users interact with it:** The screen is displayed repeatedly in a loop (`EXFMT ZZCTL`, [`DISTSSEL.RPGLE:17`](DISTSSEL.RPGLE:17)) until the user signals exit/cancel. On each pass:
- If the user clicks the Exit button or the Cancel button (setting indicator 03 or indicator 12 respectively — the exact action assignments are defined in the DDS, which is not available), the program leaves the loop immediately without returning a selection, and the caller's original `PCODE`/`PARNAM` values are left unchanged.
- Otherwise, the program attempts to read back a selected subfile row with `READC ZZSFL` using indicator 30 to detect whether a changed/selected row was returned. If indicator 30 is off (a row was actually selected/changed), the program copies that row's `DSDCDE` into output parameter `PCODE` and `DNAME` into output parameter `PARNAM`, then leaves the loop and ends the program — returning the chosen distributor to the caller. If indicator 30 comes on (no selected row found — e.g., the user is browsing/paging through the list without choosing a row), the loop continues and the screen is redisplayed.

**Navigation:** Entered only by being called from `CUSTMNT1` or `WWCUSTS` with `PCODE`/`PARNAM` parameters; exited either by selecting a distributor (returns the selected `PCODE`/`PARNAM` to the caller) or by clicking the Exit button or Cancel button (returns to the caller with the original, unchanged parameter values). There is no navigation to any other screen or program from within `DISTSSEL` — selection always ends the program rather than calling another program (confirming the lookup, not drilldown, classification).

**Valid values / options enforced:** None are enforced by program logic — there is no validation of user input beyond the structural subfile/exit mechanics described above. The two fields carried through the subfile (`DSDCDE`, `DNAME`) are plain code/description text with no business-value restriction in `DISTS.PF`. The editable/protected state of any field on the `ZZCTL`/`ZZSFL` screen, and any `DSPATR`/`CHECK` field constraints, **cannot be determined from the provided code** because the `DISTSSLD` DDS source is not included in the workspace.

## Error Handling

This program contains no explicit error-handling logic (no `MONMSG`-equivalent indicator checks on file I/O, no `INFSR`, no error-message subfile handling coded in the RPG source). The only "error-like" control-flow is the indicator 30 check after `READC`, which is a normal no-selection case rather than an error condition — it simply causes the screen to redisplay. What actually happens if something does fail:

- **`DISTS` file open/I-O failure** — *A hardware, authority, or data-integrity problem on the `DISTS` physical file.*
  Cause: the file is damaged, the user lacks authority, or the file cannot be opened for any system reason when the program starts, or the `SETLL`/`READ(N)` operations in `ZBUILD` ([`DISTSSEL.RPGLE:45`](DISTSSEL.RPGLE:45)-[`DISTSSEL.RPGLE:50`](DISTSSEL.RPGLE:50)) encounter an I/O error.
  Resolution: because no error indicator or `INFSR` is coded on the `DISTS` F-spec ([`DISTSSEL.RPGLE:6`](DISTSSEL.RPGLE:6)), an unhandled file exception is left to the RPG/OS default exception handling — this results in the job receiving an unhandled escape/function-check message and the program ending abnormally. The system operator or user would need to resolve the underlying file condition (e.g., restore the file, grant authority) and re-run the calling program.

- **Empty `DISTS` file (no distributor records on file)** — *Not a coded error, but a boundary condition with no explicit handling.*
  Cause: if `DISTS` has zero records, the very first `READ(N)` in `ZBUILD` immediately reaches end-of-file, `SFLRRN` stays at zero, and no subfile rows are ever written ([`DISTSSEL.RPGLE:44`](DISTSSEL.RPGLE:44)-[`DISTSSEL.RPGLE:54`](DISTSSEL.RPGLE:54)).
  Resolution: the program does not detect or message this case itself — the subfile is simply displayed empty. Whether the `ZZCTL` screen shows a "no records" message in this situation depends on the (unavailable) DDS; from the RPG source alone, the program proceeds normally into the display loop with an empty list and waits for the user to click the Exit button or Cancel button, since there is nothing to select.

- **Caller passes an unexpected/invalid `PCODE` or `PARNAM` value** — *No validation is performed on incoming parameters.*
  Cause: `PCODE` (2 characters) is accepted from the caller but never read or used by any logic in this program ([`DISTSSEL.RPGLE:62`](DISTSSEL.RPGLE:62)); `PARNAM` (34 characters) is only ever overwritten, never read, on input.
  Resolution: no resolution is needed from a user perspective since the values are not used for processing; however, this means a caller cannot rely on `PCODE` to pre-filter or pre-position the list — any such expectation would not be met by this program's current logic.