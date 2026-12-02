## Program Overview

### Purpose and Business Context

[`SLMENSEL.RPGLE`](SLMENSEL.RPGLE:1) is the **Salespersons Selection** program. It is not run interactively by an end user on its own initiative — it is a reusable "picker" (list-of-values style) program that is `CALL`ed by other application programs whenever the user needs to look up and choose a salesperson code from the list of salespersons on file. The description identifies its callers as:

- Customer Detail Maintenance (`CUSTMNT1`)
- Work with Orders (`WWCONHDR`)
- Work with Customers (`WWCUSTS`)

The program's job is: build a scrollable subfile list of every salesperson on file, let the operator browse/page through it on a workstation screen, let the operator either pick one row or cancel out, and then hand the selected salesperson's code and name back to the calling program through parameters. No business validation or maintenance (add/change/delete) of salesperson records is performed here — this is a read-only selection/enquiry program.

### Invocation

The program is invoked via a standard RPG `CALL` from the calling program, which must supply two parameters matching the `*ENTRY PLIST` at [`SLMENSEL.RPGLE:65-67`](SLMENSEL.RPGLE:65):

| Parameter | Size | Direction | Business meaning |
|---|---|---|---|
| `PER` | 3 characters | in/out | Salesperson code. On return (if a selection was made), holds the selected salesperson's code. |
| `PARNAM` | 34 characters | in/out | Salesperson name. On return (if a selection was made), holds the selected salesperson's full name. |

Incoming values of `PER`/`PARNAM` passed in by the caller are **not used** by the program to pre-position or filter the list — there is no logic in the source that reads or acts on these parameters before the subfile is built or displayed. They only become meaningful as output after a selection is made.

### Major Processing Steps (in order)

1. **Mainline start** — the call to subroutine `ZCLRFLD` (clear fields) at [`SLMENSEL.RPGLE:11`](SLMENSEL.RPGLE:11) is commented out (`C***`), so it does not execute. No subroutine named `ZCLRFLD` is defined anywhere in the source, so its intended behavior cannot be determined from the provided code — it is dead/disabled code.
2. **Build the subfile** — subroutine `ZBUILD` is executed unconditionally once at [`SLMENSEL.RPGLE:12`](SLMENSEL.RPGLE:12), before the screen is ever shown:
   - Relative record number field `SFLRRN` (5,0) is reset to zero ([`SLMENSEL.RPGLE:47`](SLMENSEL.RPGLE:47)).
   - The `SLMEN` file is positioned to its lowest key value (`*LOVAL SETLL SLMEN`, [`SLMENSEL.RPGLE:48`](SLMENSEL.RPGLE:48)) — i.e., positioned before the first record in ascending key sequence (key = `PERSON`).
   - The file is read sequentially from that point forward with `READ(N) SLMEN` under indicator 31 ([`SLMENSEL.RPGLE:49`](SLMENSEL.RPGLE:49)). Because the keyed positioning read (`SETLL`) itself does not retrieve a record, the very first record returned by this loop is the first salesperson in the file — every record in `SLMEN` is picked up by this loop, in ascending `PERSON` key order.
   - For every record read (loop at [`SLMENSEL.RPGLE:50-54`](SLMENSEL.RPGLE:50-54), driven by `*IN31 DOWEQ '0'`): `SFLRRN` is incremented by 1 and a subfile record is written (`WRITE ZZSFL`). The subfile record is populated implicitly by matching field names between the `SLMEN` input buffer (`PERSON`, `PNAME`) and the `ZZSFL` subfile record format — no explicit `MOVE` of these two fields is coded.
   - Loop ends when `READ(N)` sets indicator 31 on (end of file / no further records).
   - After the loop, if `SFLRRN` is greater than zero (i.e., at least one salesperson record existed and was loaded into the subfile), indicator `*IN31` is deliberately forced back to `'1'` ([`SLMENSEL.RPGLE:56`](SLMENSEL.RPGLE:56)). Given `*IN31` is not referenced again after this point in the mainline, and is not shown among the display file's indicator usage in the available source, the purpose of this reset cannot be fully determined from the provided code; it is presumably intended to drive a subfile-display-control indicator on the (unavailable) display file format. A further line setting indicator `*IN81` off is commented out ([`SLMENSEL.RPGLE:57`](SLMENSEL.RPGLE:57)) and does not execute — dead code.
3. **Interactive selection loop** ([`SLMENSEL.RPGLE:14-35`](SLMENSEL.RPGLE:14)) — runs `DOWEQ` while indicator `*IN03` equals `'0'` **and** indicator `*IN12` equals `'0'` (i.e., continues until one of these turns on):
   - `EXFMT ZZCTL` ([`SLMENSEL.RPGLE:17`](SLMENSEL.RPGLE:17)) displays the screen's control record format `ZZCTL` (which embeds the subfile `ZZSFL`) and waits for the operator to respond.
   - If `*IN03` equals `'1'` **or** `*IN12` equals `'1'` (the operator clicks the Exit button or the Cancel button): the program `LEAVE`s the loop immediately without selecting a record ([`SLMENSEL.RPGLE:24`](SLMENSEL.RPGLE:24)). Statements that would blank out `PER`, `PARNAM`, and a field `PCATG` on cancel are present but commented out ([`SLMENSEL.RPGLE:21-23`](SLMENSEL.RPGLE:21)) — dead code. The practical effect is that on exit/cancel, `PER` and `PARNAM` are returned to the caller **unchanged from whatever they held on entry** (nothing is cleared or altered).
   - Otherwise, the program reads the next changed/selected subfile record with `READC ZZSFL` under indicator 30 ([`SLMENSEL.RPGLE:27`](SLMENSEL.RPGLE:27)):
     - If indicator 30 is `'0'` (a record was successfully read, i.e., the operator selected a row), the subfile's `PERSON` field is moved into output parameter `PER` and the subfile's `PNAME` field is moved into output parameter `PARNAM` ([`SLMENSEL.RPGLE:29-30`](SLMENSEL.RPGLE:29)). A further `MOVEL` of a `PCATG` field into `PCATGS` is commented out and does not execute ([`SLMENSEL.RPGLE:31`](SLMENSEL.RPGLE:31)) — dead code; no such parameter exists in this program's interface. The loop is then exited via `LEAVE` ([`SLMENSEL.RPGLE:32`](SLMENSEL.RPGLE:32)).
     - If indicator 30 is `'1'` (no record selected, e.g., operator pressed Enter without selecting a row), the `IFEQ` block is skipped and the `DOWEQ` loop repeats, redisplaying the screen (the subfile is **not** rebuilt on repeat iterations — `ZBUILD` only runs once, before the loop starts).
4. **Program termination** ([`SLMENSEL.RPGLE:36-38`](SLMENSEL.RPGLE:36)) — `*INLR` is set to `'1'` and `RETURN` is executed, ending the program and returning control (and the `PER`/`PARNAM` parameter values) to the calling program.

### Files, Data Sources, and Access

| Name | Type | Access mode | Key fields | Notes |
|---|---|---|---|---|
| `SLMNSELD` | Workstation display file (`WORKSTN`, combined `CF E`) | Read/write (interactive) | N/A | Referenced at [`SLMENSEL.RPGLE:4-5`](SLMENSEL.RPGLE:4). Contains subfile `ZZSFL` keyed/indexed by relative record number field `SFLRRN`, and is driven via record formats `ZZCTL` (control format, shown with `EXFMT`) and `ZZSFL` (subfile detail format, written with `WRITE` and read with `READC`). **The DDS source for this display file was not provided in the workspace**, so its exact screen layout, field attributes, indicator conditioning, and function-key assignments (beyond what can be inferred from the RPG logic, e.g., indicator 03 and 12 ending the loop, indicator 30 signaling subfile record selection) cannot be determined from the provided code. |
| `SLMEN` | Physical file (`IF E K DISK` — input-only, externally described, keyed) | Read only (`SETLL` + `READ(N)`) | `PERSON` (3A) | Defined in [`SLMEN.PF`](SLMEN.PF:1-4). Single record format `RSLMEN` with fields `PERSON` (3A, "Person" — the salesperson code) and `PNAME` (34A, "Full Name" — the salesperson's name). Keyed uniquely by `PERSON` ([`SLMEN.PF:4`](SLMEN.PF:4)). This is the master list of salespersons that the subfile is built from, read in ascending key order from the first record to the last. |

### Other Programs Called

None. There are no `CALL` operations present anywhere in [`SLMENSEL.RPGLE`](SLMENSEL.RPGLE:1-68) — this program does not invoke any other program or service; it only performs file I/O against `SLMEN` and screen I/O against `SLMNSELD`. It is purely a callee in this interaction: it is called BY `CUSTMNT1`, `WWCONHDR`, and `WWCUSTS` (per the program description) but does not call anything itself.

### Dead / Unused Code Noted in Source

- `EXSR ZCLRFLD` (mainline, [`SLMENSEL.RPGLE:11`](SLMENSEL.RPGLE:11)) — commented out; the `ZCLRFLD` subroutine is not defined anywhere in this source, so its intended purpose cannot be determined from the provided code.
- Blanking of `PER`, `PARNAM`, and `PCATG` on exit/cancel ([`SLMENSEL.RPGLE:21-23`](SLMENSEL.RPGLE:21)) — commented out; parameters are left unchanged on cancel rather than cleared.
- `MOVEL PCATG PCATGS` ([`SLMENSEL.RPGLE:31`](SLMENSEL.RPGLE:31)) — commented out; there is no `PCATG`/`PCATGS` parameter or field defined elsewhere in this program, so a "category" selection (if ever intended) is not implemented and cannot be determined from the provided code.
- `MOVE '0' *IN81` in subroutine `ZBUILD` ([`SLMENSEL.RPGLE:57`](SLMENSEL.RPGLE:57)) — commented out; indicator 81's intended role cannot be determined from the provided code.


## How It Works

This is an interactive "selection list" program with no menu options beyond browse-and-pick. There is exactly one screen format cycle in the whole program, preceded by one unconditional subfile build. The narrative below follows execution order: build the list once, then loop on the single screen until the operator either cancels or picks a row.

### Step 1 — Build the subfile (runs once, before the screen is ever shown)

This logic lives in subroutine `ZBUILD` ([`SLMENSEL.RPGLE:43-59`](SLMENSEL.RPGLE:43)), called unconditionally from the mainline at [`SLMENSEL.RPGLE:12`](SLMENSEL.RPGLE:12), before the display loop begins. It runs exactly once per program call — it is never re-executed inside the display loop, so the list the operator sees always reflects the content of `SLMEN` at the moment the program started, not at the moment each screen is redisplayed.

- **Reset the subfile relative record number:** `SFLRRN` (declared 5,0 — a 5-digit zero-decimal numeric work field) is set to zero ([`SLMENSEL.RPGLE:47`](SLMENSEL.RPGLE:47)) before any records are written, so subfile relative record numbering always restarts at 1 for a fresh build.
- **Position to the start of the salesperson file:** `*LOVAL SETLL SLMEN` ([`SLMENSEL.RPGLE:48`](SLMENSEL.RPGLE:48)) positions the file cursor immediately before the lowest possible key value. `SLMEN` is keyed on `PERSON` (3A) ascending ([`SLMEN.PF:4`](SLMEN.PF:4)), so this positions the cursor ahead of the first salesperson record in ascending `PERSON` order. `SETLL` by itself does not return a record.
- **Read-loop to load every salesperson into the subfile:** A `READ(N) SLMEN` ([`SLMENSEL.RPGLE:49`](SLMENSEL.RPGLE:49)) immediately follows the `SETLL`, under result indicator 31. Because the `SETLL` only positions the cursor and does not consume a record, this first `READ(N)` retrieves the very first record in the file — i.e., **no records are skipped**; every salesperson in `SLMEN` is included in the build.
  - The loop at [`SLMENSEL.RPGLE:50-54`](SLMENSEL.RPGLE:50) runs `DOWEQ` while `*IN31` equals `'0'` (i.e., while a record was successfully read).
  - **Subfile population, field by field:** On each iteration, `SFLRRN` is incremented by 1 ([`SLMENSEL.RPGLE:51`](SLMENSEL.RPGLE:51)), then `WRITE ZZSFL` ([`SLMENSEL.RPGLE:52`](SLMENSEL.RPGLE:52)) adds a subfile record. No explicit `MOVE`/`MOVEL` statements populate the subfile record's fields in this subroutine — the subfile record format `ZZSFL` is populated by RPG's implicit "like-named field" matching between the `SLMEN` input buffer fields (`PERSON`, `PNAME`) and identically named fields in the `ZZSFL` record format. This means `ZZSFL` must contain fields literally named `PERSON` and `PNAME` (and presumably `SFLRRN` as its relative-record-number key, since `SFILE(ZZSFL:SFLRRN)` is declared at [`SLMENSEL.RPGLE:5`](SLMENSEL.RPGLE:5)) for this data to flow through; the exact DDS layout of `ZZSFL` is not provided in the workspace, so field attributes/screen positions on the subfile line **cannot be determined from the provided code**.
  - `READ(N) SLMEN` is repeated at the bottom of the loop ([`SLMENSEL.RPGLE:53`](SLMENSEL.RPGLE:53)) to fetch the next record; the loop ends when indicator 31 turns on (no more records — end of file reached). Indicator 31 is therefore legitimately used here as the read/EOF result indicator for this loop — it is not dead, although its later reuse (below) is of uncertain intent.
- **Post-build indicator reset (uncertain purpose):** After the loop, if `SFLRRN` is greater than 0 — i.e., at least one salesperson record was loaded — indicator `*IN31` is explicitly forced back to `'1'` ([`SLMENSEL.RPGLE:55-58`](SLMENSEL.RPGLE:55)). Since `*IN31` is not tested anywhere else in the mainline or referenced in the available source after this point, and the display file DDS (where it might condition a "subfile has data"/"subfile is empty" message, or similar) is not provided in the workspace, the ultimate effect of this reset **cannot be determined from the provided code**. It is presumably meant to drive a display-file indicator (e.g., to suppress a "no records found" message or to allow the subfile to be shown), but this cannot be confirmed without the DDS source.
  - A line that would additionally turn indicator `*IN81` off is present but commented out ([`SLMENSEL.RPGLE:57`](SLMENSEL.RPGLE:57)) — dead code; indicator 81's intended role cannot be determined from the provided code.
  - **Empty-file case:** If `SFLRRN` is still 0 after the loop (no salesperson records exist in `SLMEN` at all), this `IFGT` block is skipped entirely and `*IN31` is left at `'1'` (its value from the loop's final failed read) — no special "no records" handling is coded other than this indicator state, and what the screen does with it is unknown without the DDS.

### Step 2 — Display the screen and wait for operator action

The subroutine finishes and control returns to the mainline, which enters a `DOWEQ` loop ([`SLMENSEL.RPGLE:14-35`](SLMENSEL.RPGLE:14)):

- **Loop continuation condition:** the loop keeps iterating as long as `*IN03 = '0'` **and** `*IN12 = '0'` ([`SLMENSEL.RPGLE:14-15`](SLMENSEL.RPGLE:14)) — i.e., it only stops once either indicator 03 or indicator 12 is turned on by the workstation device after a screen response.
- **Show the screen:** `EXFMT ZZCTL` ([`SLMENSEL.RPGLE:17`](SLMENSEL.RPGLE:17)) writes and then reads the control record format `ZZCTL` (which embeds subfile `ZZSFL`), displaying the built list of salespersons and suspending the program until the operator responds (e.g., selects a row and/or clicks an action button). The exact screen layout, field attributes (protected/required/blank-allowed), and which actions set indicators 03/12/30 are defined in the `SLMNSELD` display file DDS, which **was not provided in the workspace** — these specifics cannot be determined from the provided code. Only the indicator numbers' functional role can be inferred from how the RPG code branches on them.

#### Exit / Cancel handling

- **Exit/Cancel check:** Immediately after `EXFMT`, the program checks: `IF *IN03 = '1' OR *IN12 = '1'` ([`SLMENSEL.RPGLE:19-20`](SLMENSEL.RPGLE:19)). This is a plain OR of the two indicators — either one being on is sufficient to trigger cancellation. Based on standard IBMi convention and the way these indicators are used here, indicator 03 and indicator 12 each correspond to a cancel/exit action button defined on the display file (exact button assignment not confirmable without the DDS).
- **Effect of exit/cancel:** the program executes `LEAVE` ([`SLMENSEL.RPGLE:24`](SLMENSEL.RPGLE:24)), immediately breaking out of the `DOWEQ` loop without reading the subfile or making any selection.
  - **Surprising behavior for a developer expecting "cancel clears the result":** statements that would blank `PER`, `PARNAM`, and a field named `PCATG` on this path are present in the source but commented out ([`SLMENSEL.RPGLE:21-23`](SLMENSEL.RPGLE:21)) — dead code, not executed. The actual, live behavior is that **`PER` and `PARNAM` are returned to the caller completely unchanged from whatever values the caller passed in** when the program was called. The program does NOT clear these parameters on cancel, even though the commented-out code suggests that was once (or was intended to be) the behavior. A modern reimplementation must preserve this: on cancel, pass back the input values unmodified, not blanks.
  - `PCATG`/`PCATGS` do not exist anywhere else in this program (no such parameter is declared on the `*ENTRY PLIST`, and no such field is defined) — this is vestigial code from a related/copied program and has no effect; its intended business meaning cannot be determined from the provided code.

#### Row selection handling

- If the exit/cancel condition is false (neither indicator 03 nor 12 is on), the program attempts to read a selected subfile row: `READC ZZSFL` under indicator 30 ([`SLMENSEL.RPGLE:27`](SLMENSEL.RPGLE:27)). `READC` reads the next subfile record that the operator flagged/changed (per standard subfile "read changed records" semantics); indicator 30 is `READC`'s result indicator, turned on when there is no (more) changed record to read.
- **Selection made (`*IN30 = '0'`):** a changed/selected subfile record was found ([`SLMENSEL.RPGLE:28-33`](SLMENSEL.RPGLE:28)):
  - **Field transfer, output parameters:** `PERSON` (subfile field, 3A, sourced originally from `SLMEN.PERSON`, 3A) is moved left-justified into output parameter `PER` (3A, per the `*ENTRY PLIST` at [`SLMENSEL.RPGLE:66`](SLMENSEL.RPGLE:66)) — [`SLMENSEL.RPGLE:29`](SLMENSEL.RPGLE:29). Both are 3 characters, so no truncation or padding adjustment occurs; the value passes through unchanged.
  - `PNAME` (subfile field, 34A, sourced originally from `SLMEN.PNAME`, 34A) is moved left-justified into output parameter `PARNAM` (34A, per [`SLMENSEL.RPGLE:67`](SLMENSEL.RPGLE:67)) — [`SLMENSEL.RPGLE:30`](SLMENSEL.RPGLE:30). Both are 34 characters, so again no truncation or padding adjustment occurs.
  - A further `MOVEL PCATG PCATGS` is present but commented out ([`SLMENSEL.RPGLE:31`](SLMENSEL.RPGLE:31)) — dead code; neither `PCATG` nor `PCATGS` exists as a field or parameter in this program, so no "category" value is ever passed back, despite the vestigial code suggesting this was once a planned/shared feature.
  - The program then executes `LEAVE` ([`SLMENSEL.RPGLE:32`](SLMENSEL.RPGLE:32)), exiting the `DOWEQ` loop with the selected salesperson's code and name now loaded into the output parameters.
- **No selection (`*IN30 = '1'`):** no changed subfile record was found (e.g., the operator pressed Enter to page/scroll through the list without flagging a row for selection). The `IFEQ` block at [`SLMENSEL.RPGLE:28-33`](SLMENSEL.RPGLE:28) is skipped entirely, `PER`/`PARNAM` are left untouched, and control falls through to the bottom of the `DOWEQ` loop, which re-tests `*IN03`/`*IN12` (both still `'0'` in this path) and loops back to redisplay the same screen ([`SLMENSEL.RPGLE:17`](SLMENSEL.RPGLE:17)) via `EXFMT` again. **Important nuance:** the subfile is NOT rebuilt on this repeat — `ZBUILD` only ever runs once, at program start ([`SLMENSEL.RPGLE:12`](SLMENSEL.RPGLE:12)), before the loop. Any change to the underlying `SLMEN` data made by another process while this program is active (e.g., a salesperson added by another user) would not appear in the list, since the list is a static snapshot taken once per invocation.

### Step 3 — Program termination

Once the `DOWEQ` loop is exited (via either `LEAVE` path above — exit/cancel or successful selection), the mainline falls through to [`SLMENSEL.RPGLE:36-38`](SLMENSEL.RPGLE:36): `*INLR` is set to `'1'` and `RETURN` is executed. This ends the program and hands control back to the calling program, along with the final values of `PER` and `PARNAM`:

- If a selection was made, `PER`/`PARNAM` hold the selected salesperson's `PERSON`/`PNAME`.
- If exit/cancel occurred, `PER`/`PARNAM` hold whatever values the caller originally passed in (unchanged — see note above).

There is no other exit path from this program — it always terminates via this single `*INLR`/`RETURN` pair after the loop, whether a row was picked or the operator cancelled.

### Summary of indicator roles (as evidenced by the RPG logic; display-file DDS not available to confirm screen-side meaning)

| Indicator | Role in this program | Source evidence |
|---|---|---|
| `*IN03` | Exit/cancel signal from the workstation, tested to both stop the main loop and trigger the cancel path | [`SLMENSEL.RPGLE:14`](SLMENSEL.RPGLE:14), [`SLMENSEL.RPGLE:19`](SLMENSEL.RPGLE:19) |
| `*IN12` | A second exit/cancel signal (likely a different action button, e.g. Cancel vs. Exit), functionally equivalent to `*IN03` for ending the program without selection | [`SLMENSEL.RPGLE:15`](SLMENSEL.RPGLE:15), [`SLMENSEL.RPGLE:20`](SLMENSEL.RPGLE:20) |
| `*IN30` | Result indicator for `READC ZZSFL` — on (`'1'`) when there is no changed/selected subfile record to read, off (`'0'`) when a selected record was found | [`SLMENSEL.RPGLE:27-28`](SLMENSEL.RPGLE:27) |
| `*IN31` | Result indicator for `READ(N) SLMEN` during the build — on at end-of-file. After the build loop, deliberately forced back to `'1'` if any records were loaded; this post-loop reuse is not referenced again in the provided source, so its screen-side purpose (if any) cannot be determined from the provided code | [`SLMENSEL.RPGLE:49`](SLMENSEL.RPGLE:49), [`SLMENSEL.RPGLE:55-58`](SLMENSEL.RPGLE:55) |
| `*IN81` | Referenced only in a commented-out (non-executing) line; its intended role cannot be determined from the provided code | [`SLMENSEL.RPGLE:57`](SLMENSEL.RPGLE:57) |

### Items that cannot be determined from the provided code

- The `SLMNSELD` display file DDS was not supplied, so the following cannot be confirmed: exact screen layout and field positions for `ZZCTL`/`ZZSFL`; which physical buttons map to indicators 03 and 12; any field-level attributes such as `DSPATR(MDT)`/`DSPATR(PR)` or `CHECK(AB)` edit rules on screen fields; subfile control fields (e.g., `SFLCLR`, `SFLDSP`, `SFLDSPCTL`, page/record-count indicators) and exactly which indicator(s) they use — including whether `*IN31`'s post-build value of `'1'` ties into any of these.
- The business meaning of the vestigial `PCATG`/`PCATGS` fields (a "category" concept referenced only in dead/commented-out code) cannot be determined — no such parameter or field exists elsewhere in this program.
- The intended behavior of the `ZCLRFLD` subroutine (called only from a commented-out line, and not defined anywhere in this source) cannot be determined.
- The purpose of indicator `*IN81` cannot be determined — it appears only in a commented-out line.


## Data Value Mappings

No application/business data field in the provided source (`PER`, `PARNAM`, `PERSON`, `PNAME`) carries a fixed set of coded business values (e.g., status codes, type flags) — `PERSON`/`PER` is a free-form 3-character salesperson identifier and `PNAME`/`PARNAM` is a free-form 34-character name, not an enumerated code. The only fields in the program that behave as coded "state" values are the RPG indicators, which drive control flow rather than business data. These are documented below because their on/off values each carry a distinct, specific business meaning for how the program behaves.

### Field: `*IN03`

- **'0'** — *No exit request.* The selection loop ([`SLMENSEL.RPGLE:14`](SLMENSEL.RPGLE:14)) keeps iterating and the cancel branch ([`SLMENSEL.RPGLE:19`](SLMENSEL.RPGLE:19)) is skipped while this indicator holds `'0'`.
- **'1'** — *Exit/Cancel requested.* Set on by the workstation (action button, DDS detail not available) and checked at [`SLMENSEL.RPGLE:19`](SLMENSEL.RPGLE:19); when `'1'`, the program abandons the selection loop via `LEAVE` ([`SLMENSEL.RPGLE:24`](SLMENSEL.RPGLE:24)) without picking a row.

### Field: `*IN12`

- **'0'** — *No exit request (second action).* Combined with `*IN03` at [`SLMENSEL.RPGLE:15`](SLMENSEL.RPGLE:15) to keep the loop running while both are off.
- **'1'** — *Exit/Cancel requested (second action).* Functionally identical to `*IN03 = '1'` — ORed with it at [`SLMENSEL.RPGLE:20`](SLMENSEL.RPGLE:20) to trigger the same cancel/`LEAVE` behavior, most likely representing a different action button (e.g., a distinct Cancel button from the Exit button tested by `*IN03`); the exact button cannot be determined without the display-file DDS.

### Field: `*IN30`

- **'0'** — *A selected subfile row was found.* Result of `READC ZZSFL` ([`SLMENSEL.RPGLE:27`](SLMENSEL.RPGLE:27)) being `'0'` means the operator flagged/changed a subfile row; the program then copies that row's `PERSON`/`PNAME` into the `PER`/`PARNAM` output parameters ([`SLMENSEL.RPGLE:28-32`](SLMENSEL.RPGLE:28)) and leaves the loop.
- **'1'** — *No selected row available.* `READC` found no changed subfile record (e.g., operator pressed Enter to scroll without selecting); the `IFEQ` selection block is skipped and the screen is redisplayed unchanged ([`SLMENSEL.RPGLE:28-33`](SLMENSEL.RPGLE:28)).

### Field: `*IN31`

- **'0'** — *A record was read.* During the build loop, `READ(N) SLMEN` ([`SLMENSEL.RPGLE:49`](SLMENSEL.RPGLE:49)/[`SLMENSEL.RPGLE:53`](SLMENSEL.RPGLE:53)) succeeded in returning a salesperson record, so the loop continues adding rows to the subfile.
- **'1'** — *End of file reached during build* (natural result of `READ(N)` finding no more records), **or** *deliberately forced on after the build* when `SFLRRN > 0` ([`SLMENSEL.RPGLE:55-58`](SLMENSEL.RPGLE:55)) — i.e. at least one salesperson record was loaded into the subfile. This post-build forced value is not tested again anywhere in the provided mainline code; its downstream screen-side meaning (e.g. possibly conditioning a subfile display or "records exist" indicator on the display file) cannot be determined from the provided code since the `SLMNSELD` DDS was not supplied.

## Business Constants

- **Low-value file positioning constant** — `*LOVAL` — *Used to position the `SLMEN` file cursor immediately before the first record in ascending `PERSON` key order ([`SLMENSEL.RPGLE:48`](SLMENSEL.RPGLE:48)).* If this were changed (e.g., to a specific key value), the subfile build would start partway through the salesperson list instead of including every record, silently excluding salespersons with lower keys.
- **Subfile relative-record-number reset value** — `*ZEROS` — *`SFLRRN` (5,0) is reset to zero before the build loop ([`SLMENSEL.RPGLE:47`](SLMENSEL.RPGLE:47)) so that relative record numbering for the subfile always restarts at 1.* If this reset were omitted or changed to a non-zero starting value, subfile rows would be written at the wrong relative record numbers, potentially overwriting or skipping rows from a prior build (relevant if `ZBUILD` were ever invoked more than once per call).
- **End-of-program flag value** — `'1'` (assigned to `*INLR`, [`SLMENSEL.RPGLE:37`](SLMENSEL.RPGLE:37)) — *Standard RPG convention: setting `*INLR` to `'1'` tells the runtime this program's resources (open files, etc.) should be closed/released when it returns ("last record" condition).* If this were not set, the program's files and resources would remain active across calls, which is inappropriate for a program meant to run once per invocation and return.
- **Salesperson code length** — `3` characters — *Both `SLMEN.PERSON` ([`SLMEN.PF:2`](SLMEN.PF:2)) and the `PER` entry parameter ([`SLMENSEL.RPGLE:66`](SLMENSEL.RPGLE:66)) are declared as exactly 3 alphanumeric characters.* If this size were changed in only one of the two places, the `MOVEL PERSON PER` ([`SLMENSEL.RPGLE:29`](SLMENSEL.RPGLE:29)) would either truncate the salesperson code or pad it unexpectedly, corrupting the value passed back to the calling program.
- **Salesperson name length** — `34` characters — *Both `SLMEN.PNAME` ([`SLMEN.PF:3`](SLMEN.PF:3)) and the `PARNAM` entry parameter ([`SLMENSEL.RPGLE:67`](SLMENSEL.RPGLE:67)) are declared as exactly 34 alphanumeric characters.* If this size were changed in only one of the two places, the `MOVEL PNAME PARNAM` ([`SLMENSEL.RPGLE:30`](SLMENSEL.RPGLE:30)) would truncate or pad the salesperson's name, corrupting the value passed back to the calling program.

## Field Constraints

No `DSPATR(MDT)` or `CHECK(AB)` keywords (or any other screen-field attribute conditioning) can be evaluated for this program's interactive fields, because the DDS source for the display file `SLMNSELD` (containing record formats `ZZCTL` and `ZZSFL`) was not provided in the workspace. Only the length/format constraints evidenced by the RPG program and the `SLMEN` physical file DDS can be documented below. Any `required`/`allow-blank`/protection constraints that would normally come from the display file **cannot be determined from the provided code**.

### Field: `PERSON` (file `SLMEN`, also underlies parameter `PER`)

- **length** — *Fixed length of exactly 3 alphanumeric characters ([`SLMEN.PF:2`](SLMEN.PF:2)).*
  This is the declared size of the salesperson code throughout the program; the `PER` entry parameter is also declared 3A ([`SLMENSEL.RPGLE:66`](SLMENSEL.RPGLE:66)) so the value moves through unchanged with no truncation or padding.
- **format** — *Alphanumeric (`3A`), no numeric or check-digit validation is present in the provided source.*
  `SLMEN` is defined with `IF E` (input only), so this program never validates or edits this field — it only reads existing values.

### Field: `PNAME` (file `SLMEN`, also underlies parameter `PARNAM`)

- **length** — *Fixed length of exactly 34 alphanumeric characters ([`SLMEN.PF:3`](SLMEN.PF:3)).*
  This is the declared size of the salesperson's full name throughout the program; the `PARNAM` entry parameter is also declared 34A ([`SLMENSEL.RPGLE:67`](SLMENSEL.RPGLE:67)) so the value moves through unchanged with no truncation or padding.
- **format** — *Alphanumeric (`34A`), no further validation is present in the provided source.*
  `SLMEN` is defined with `IF E` (input only), so this program never validates or edits this field — it only reads existing values.

### Field: `PER` (entry parameter)

- **length** — *Fixed length of exactly 3 characters ([`SLMENSEL.RPGLE:66`](SLMENSEL.RPGLE:66)).*
  Must match the size of `SLMEN.PERSON` so that `MOVEL PERSON PER` ([`SLMENSEL.RPGLE:29`](SLMENSEL.RPGLE:29)) transfers the full salesperson code without truncation or padding.
- **initialization** — *Not cleared or defaulted by this program on any path.*
  On cancel/exit, the live code path leaves `PER` exactly as it was when the caller passed it in — the statement that would blank it (`MOVE *BLANKS PER`, [`SLMENSEL.RPGLE:21`](SLMENSEL.RPGLE:21)) is commented out and does not execute, so a modern re-implementation must not clear this parameter on cancel.

### Field: `PARNAM` (entry parameter)

- **length** — *Fixed length of exactly 34 characters ([`SLMENSEL.RPGLE:67`](SLMENSEL.RPGLE:67)).*
  Must match the size of `SLMEN.PNAME` so that `MOVEL PNAME PARNAM` ([`SLMENSEL.RPGLE:30`](SLMENSEL.RPGLE:30)) transfers the full salesperson name without truncation or padding.
- **initialization** — *Not cleared or defaulted by this program on any path.*
  On cancel/exit, the live code path leaves `PARNAM` exactly as it was when the caller passed it in — the statement that would blank it (`MOVE *BLANKS PARNAM`, [`SLMENSEL.RPGLE:22`](SLMENSEL.RPGLE:22)) is commented out and does not execute, so a modern re-implementation must not clear this parameter on cancel.

### Field: `SFLRRN` (program work field, subfile relative record number)

- **initialization** — *Explicitly reset to `*ZEROS` before every subfile build ([`SLMENSEL.RPGLE:47`](SLMENSEL.RPGLE:47)).*
  Ensures the subfile's relative record numbering always restarts at 1 for a fresh list, so that the first salesperson in key order lands on subfile row 1.
- **format** — *Declared as a 5-digit, zero-decimal numeric field (5,0), per the explicit length/decimal specification on the `MOVE *ZEROS SFLRRN 5 0` statement ([`SLMENSEL.RPGLE:47`](SLMENSEL.RPGLE:47)).*
  This caps the maximum number of salespersons the subfile can hold at 99,999 rows; exceeding this would overflow the field, though no overflow handling is coded in the provided source.


## User Interface

### Salesperson Selection List

**Type: subfile.** This is the program's only screen, built from the workstation display file `SLMNSELD` ([`SLMENSEL.RPGLE:4`](SLMENSEL.RPGLE:4)). It is a row-based, page-at-a-time list: the mainline declares `SFILE(ZZSFL:SFLRRN)` ([`SLMENSEL.RPGLE:5`](SLMENSEL.RPGLE:5)), populates the subfile with a `WRITE ZZSFL` loop ([`SLMENSEL.RPGLE:52`](SLMENSEL.RPGLE:52)), and reads the operator's chosen row back with `READC ZZSFL` ([`SLMENSEL.RPGLE:27`](SLMENSEL.RPGLE:27)) — the defining pattern of a subfile-type screen.

**Category: standalone.** This program is `CALL`ed directly by `CUSTMNT1`, `WWCONHDR`, and `WWCUSTS` (per the program description) rather than reached from a menu, and it passes back a picked value by ending the program — behavior that looks superficially like a "lookup." However, the classification of lookup/drilldown specifically requires that an incoming key/filter parameter *drive what list the screen shows*. Here the two parameters received on the `*ENTRY PLIST` (`PER`, `PARNAM`, [`SLMENSEL.RPGLE:66-67`](SLMENSEL.RPGLE:66)) are never read or acted upon before the subfile is built — `ZBUILD` always loads every record in `SLMEN` from `*LOVAL` forward ([`SLMENSEL.RPGLE:48-49`](SLMENSEL.RPGLE:48)) regardless of what the caller passed in. Because the list shown is not filtered or positioned by the incoming parameters, this screen is categorized as **standalone** under the given rules, even though it is only ever reached via a `CALL` from another program and ends the program when a row is picked.

**Purpose.** Let the operator browse the complete list of salespersons on file (`SLMEN`) and either pick one or cancel, so the calling program can obtain a salesperson code and name without the caller having to implement its own lookup list.

**Record formats used.** `ZZCTL` (the control format shown via `EXFMT`, [`SLMENSEL.RPGLE:17`](SLMENSEL.RPGLE:17)) and `ZZSFL` (the subfile detail format, written once per salesperson via `WRITE` and read back via `READC`). The DDS source defining these two formats (field positions, headings, subfile page size, function-key assignments, any message subfile) was not provided in the workspace, so those structural and visual details cannot be determined from the provided code.

**What it displays / how users interact with it.** Each subfile row corresponds to one `SLMEN` record, carrying the salesperson's code (`PERSON`) and full name (`PNAME`) — these flow into the subfile by RPG's implicit like-named-field matching, with no explicit `MOVE` in [`SLMENSEL.RPGLE:43-59`](SLMENSEL.RPGLE:43). The list is always presented in ascending `PERSON` key order ([`SLMEN.PF:4`](SLMEN.PF:4)) and always contains every record in `SLMEN` — there is no filtering, searching, or positioning by the incoming `PER`/`PARNAM` values. The operator uses the pagination feature to browse the list (exact pagination behavior is a function of the unavailable DDS) and flags one row for selection; pressing Enter with a flagged row causes `READC ZZSFL` to find that row (indicator 30 off) and the program copies its `PERSON`/`PNAME` into the output parameters `PER`/`PARNAM` ([`SLMENSEL.RPGLE:29-30`](SLMENSEL.RPGLE:29)). Pressing Enter with no row flagged (indicator 30 on) simply redisplays the same, unrebuilt list ([`SLMENSEL.RPGLE:40`](SLMENSEL.RPGLE:28) logic path). Editable/protected state of individual screen fields cannot be determined from the provided code, because the `SLMNSELD` DDS was not supplied in the workspace.

**Navigation to and from this screen.** The screen is shown automatically and immediately upon the program starting — there is no menu or prior screen inside this program; the list is built once by `ZBUILD` ([`SLMENSEL.RPGLE:12`](SLMENSEL.RPGLE:12)) before the display loop begins, and that same loaded list is simply redisplayed on each repeat iteration ([`SLMENSEL.RPGLE:14-35`](SLMENSEL.RPGLE:14)) — it is never rebuilt mid-program. The operator leaves this screen in exactly one of two ways, both of which end the program via `*INLR = '1'` / `RETURN` ([`SLMENSEL.RPGLE:37-38`](SLMENSEL.RPGLE:37)) and hand control back to whichever program called `SLMENSEL`:
- **Selecting a row** (`*IN30 = '0'` after `READC`): `PER`/`PARNAM` are set to the selected salesperson's `PERSON`/`PNAME`, then the loop is left via `LEAVE` ([`SLMENSEL.RPGLE:32`](SLMENSEL.RPGLE:32)).
- **Exit/Cancel** (`*IN03 = '1'` or `*IN12 = '1'`, checked at [`SLMENSEL.RPGLE:19-20`](SLMENSEL.RPGLE:19)): the loop is left via `LEAVE` ([`SLMENSEL.RPGLE:24`](SLMENSEL.RPGLE:24)) without altering `PER`/`PARNAM` — they are returned to the caller exactly as they were received on entry. Which physical buttons set indicators 03 and 12 cannot be determined from the provided code.

**Valid values / options enforced.** None are enforced by this program's own logic beyond the implicit requirement that a selectable row must be an existing `SLMEN` record — the list itself is the complete set of valid salespersons, built directly from the file with no exclusion or status filter applied. There is no hardcoded/literal option list on this screen (ruling out the "menu" Type) and no separate confirmation or dialog window is coded.

## Error Handling

This program contains no explicit error-handling logic — no error indicators, no `MONMSG`-equivalent trapping, and no custom error messages are coded on any operation in [`SLMENSEL.RPGLE`](SLMENSEL.RPGLE:1). Every file and screen operation (`SETLL`, `READ(N)`, `WRITE`, `EXFMT`, `READC`) is coded with, at most, a single result indicator used for normal end-of-file / no-selection signaling (indicators 31 and 30) — none of these indicators are positioned as error indicators, and no operation has a distinct error-indicator column filled in. This has concrete consequences for what happens when something does go wrong:

- **`no explicit error handling coded`** — *Any hard I/O or device failure is left entirely to the RPG runtime's default exception handling.*
  Causes: a damaged or unavailable `SLMEN` file at `SETLL`/`READ(N)` time ([`SLMENSEL.RPGLE:48-49`](SLMENSEL.RPGLE:48)); a workstation communications or device error during `EXFMT ZZCTL` ([`SLMENSEL.RPGLE:17`](SLMENSEL.RPGLE:17)); or a `WRITE ZZSFL` failure ([`SLMENSEL.RPGLE:52`](SLMENSEL.RPGLE:52)) — for example, if the number of `SLMEN` records being loaded exceeds whatever maximum subfile size is defined on the (unavailable) `SLMNSELD` DDS, the `WRITE` would fail because no overflow/error indicator is coded to catch it.
  Resolution: since the program defines no indicator or monitor to intercept these conditions, the RPG runtime raises its standard unhandled/unmonitored exception for the failing operation. This does not return control to the mainline — the program terminates abnormally (a function-check / escape-message condition sent to the job log) instead of reaching its normal `*INLR = '1'` / `RETURN` path at [`SLMENSEL.RPGLE:37-38`](SLMENSEL.RPGLE:37). The calling program (`CUSTMNT1`, `WWCONHDR`, or `WWCUSTS`) would receive this escape condition rather than usable `PER`/`PARNAM` values, and resolution would require operator/system-administrator intervention (e.g., correcting the damaged file, or — for a reimplementation — enlarging the row limit the new UI can handle) outside of anything this program itself does.
- **`*IN31` / `*IN30` (not true error conditions)** — *These are normal end-of-data signals, not errors.*
  `*IN31` turns on when `READ(N) SLMEN` reaches end-of-file during the build ([`SLMENSEL.RPGLE:49-53`](SLMENSEL.RPGLE:49)) — this is expected, normal loop termination, not a failure. `*IN30` turns on when `READC ZZSFL` finds no flagged row ([`SLMENSEL.RPGLE:27-28`](SLMENSEL.RPGLE:27)) — also expected, normal "no selection yet" signaling, causing the screen to simply redisplay rather than any error path. Neither indicator represents a business or system error, and no resolution action is needed for either — they are routine control-flow signals the program itself anticipates and handles by design.