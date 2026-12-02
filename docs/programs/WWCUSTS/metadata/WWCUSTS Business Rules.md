## Program Overview

### Purpose and Business Context

[`WWCUSTS.RPGLE`](WWCUSTS.RPGLE:1) implements "Work with Customers" — the interactive subfile maintenance screen for the Purchases/Customers master file [`CUSTS.PF`](CUSTS.PF:1). It is the primary place in the system where a user can list, search/position, add, change, delete, and display customer master records, and from which they can branch into related customer-centric functions (full customer detail maintenance, order enquiry, and lookups for salesperson/customer-group/distributor/calendar values).

The program is invoked by `CUSTMENU` (a menu-driver program, per the supplied description; its source was not provided) with no parameters passed to [`WWCUSTS.RPGLE`](WWCUSTS.RPGLE:1) (there is no `*ENTRY PLIST`/parameter list in the source — the program always starts at the top of the customer list, it cannot be invoked positioned to a specific customer).

### How It Runs — Mainline Flow

1. **Initialization** (`*INZSR`, [`WWCUSTS.RPGLE:624`](WWCUSTS.RPGLE:624)):
   - Sets indicator `*IN82` on permanently — this enables `SFLINZ`/`SFLDSP`/`SFLDSPCTL`/`SFLEND` for the message subfile control format [`ZZMC01`](WCUSTSD.DSPF:203), i.e. the message-subfile area of the screen is initialized once and left displayable for the life of the program.
   - The constant `INIDAT` = `'0001-01-01'` ([`WWCUSTS.RPGLE:21`](WWCUSTS.RPGLE:21)) is declared but never referenced anywhere else in the program — it is dead/unused.

2. **Build the initial subfile page** — `EXSR SFLWRT` ([`WWCUSTS.RPGLE:49`](WWCUSTS.RPGLE:49)) is called once before the main loop to load the first page of customers.

3. **Main work-with loop** (`DOWEQ *IN03='0' AND *IN12='0'`, [`WWCUSTS.RPGLE:51`](WWCUSTS.RPGLE:51)) — repeats until the user clicks the Exit button (`*IN03`) or the Cancel button (`*IN12`):
   - Clears the search field `LOCATE`.
   - Writes the trailer format [`ZZTR01`](WCUSTSD.DSPF:74) (message line).
   - Conditionally writes the message-subfile control format [`ZZMC01`](WCUSTSD.DSPF:203) when indicator `99` (general error flag) is on, so pending error messages are shown.
   - `EXFMT` on the subfile control format [`ZZCT01`](WCUSTSD.DSPF:29) — displays the customer list and waits for user input.
   - Calls program `XBCCLMSG` (no parameters) to clear the program message queue after each screen interaction.
   - If the Exit or Cancel button was clicked, the loop exits immediately.
   - **Search (`LOCATE`) handling**: if the user typed a value into the Search field, the subfile is reset (`SFLRRN` = 0), `XWBCCD` is set to the typed value, `EXSR SFLWRT` filters and reloads the list to show only customers whose key matches the typed value (exact match first, then prefix matches), and the loop iterates (`ITER`) back to redisplay without further key/selection processing.
   - **Command key vs. row-selection handling**: if indicator `28` (any valid command key defined via `VLDCMDKEY(28 'Valid Command Key')`, [`WCUSTSD.DSPF:15`](WCUSTSD.DSPF:15)) is on, `EXSR CMDKEY` runs; otherwise `EXSR ZSELEC` processes subfile row option selections (the user typed one or more option codes into the subfile `DSSEL` column and pressed Enter).
   - If any change was made (`SFLCHG = '1'`), the subfile is repositioned to `*LOVAL` and completely reloaded via `EXSR SFLWRT` so the list reflects the change.
   - Loop back to redisplay the screen.

4. On exit from the loop, `*INLR` is set on and the program returns (ends).

### Subfile Load/Paging Logic (`SFLWRT`, [`WWCUSTS.RPGLE:93`](WWCUSTS.RPGLE:93))

- If `SFLRRN = 0` (fresh load / search request): the subfile is cleared (`SETON 74` → `SFLCLR`), the displayed/active-page indicators (`71`=`SFLDSP`, `72`=`SFLDSPCTL`, `81`=`SFLEND(*MORE)`) are turned off, the (now empty) control record [`ZZCT01`](WCUSTSD.DSPF:29) is written, then `74` is turned off again, `SFLRRN` is re-zeroed, and the file [`CUSTS.PF`](CUSTS.PF:1) is searched/filtered by key `XWBCCD` (exact match first, then prefix matches).
- It then reads a page of records sequentially by key (`READ(N) CUSTS`) matching the search filter, building one subfile record ([`ZZSF01`](WCUSTSD.DSPF:19)) per row until the page is full or end-of-file (`*IN81` from the `READ(N)`) is reached. `*IN81` on drives `SFLEND(*MORE)` off (no more data) so the pagination feature's "More..."/"Bottom" indicator reflects whether another page exists.
- For each loaded row it sets `SHWREC` to the first row's relative record number (cursor position), clears the row's selection column `DSSEL`, and converts two values into subfile-only fields:
  - `YWGIVA` (subfile field, `9Y 2`) ← `XWGIVA` (customer credit limit in [`CUSTS.PF`](CUSTS.PF:30), declared `15P 2`). This is a straight `Z-ADD` with no validation: the subfile field holds only 7 integer digits versus 13 integer digits in the source field, so credit-limit values with more than 7 integer digits would overflow/truncate in the subfile column.
  - `YWARDT` (subfile field, `8 0` numeric) ← derived from `XWARDT` (date field `L`, "Last Sale" in [`CUSTS.PF`](CUSTS.PF:47)) via `%dec(%char(xWARDT:*iso0):8:0)`, producing an 8-digit `YYYYMMDD` number. An intermediate field `test8` (`8A`) is also assigned the same `%char(...:*iso0)` value but is never actually used for the `YWARDT` computation (which recomputes directly from `xWARDT`) — `test8` is dead/vestigial.
- After the read loop, indicator `71` (`SFLDSP`) is turned on only if at least one row was loaded (`SFLRRN > 0`); indicator `72` (`SFLDSPCTL`) is always turned on.
- Pagination is wired through `*IN26`: `PAGEDOWN(26)` is active while `*IN81` is off ([`WCUSTSD.DSPF:33`](WCUSTSD.DSPF:33)); using the pagination feature while more data exists re-invokes `EXSR SFLWRT` from `CMDKEY` to load the next page.

### Row-Selection Processing (`ZSELEC`, [`WWCUSTS.RPGLE:157`](WWCUSTS.RPGLE:157))

Reads every subfile row the user flagged with an option (`READC`), looping until none remain (`*IN35`). For each flagged row, the option in `DSSEL` selects:

| `DSSEL` value | Action |
|---|---|
| `2` | Change — `EXSR CHGREC` |
| `4` | Delete — `EXSR DELREC` |
| `5` | Display — `EXSR DSPREC` |
| `6` | Customer Detail Maintenance — `CALL 'CUSTMNT1'` passing `XWBCCD` |
| `8` | Work with Orders — `EXSR ZORDER` |
| `9` | Work with Transaction History — **disabled/commented out** in source (`EXSR ZHISTO` is commented); selecting option 9 does nothing |

After each row is processed, `DSSEL` is cleared and the row is rewritten (`UPDATE ZZSF01`) before reading the next flagged row. After all selections are processed, `*IN12` is forced off, `SHWREC` is reset to 1 and `SFLRRN` to 0 (an explicit `EXSR SFLWRT` that previously reloaded the subfile here has been commented out — the actual reload instead happens back in the mainline loop via the `SFLCHG` check).

### Command-Key Processing (`CMDKEY`, [`WWCUSTS.RPGLE:136`](WWCUSTS.RPGLE:136))

- `*IN26` (triggered by the pagination feature) → `EXSR SFLWRT` (load next page).
- `*IN06` (Add button) → `EXSR ADDREC`, then `SHWREC` is set to 1 and `SFLCHG` to `'1'` to force a full subfile reload/redisplay.
- In both cases (and unconditionally at the end of the subroutine), `*IN12` is forced off — this prevents a click of the Cancel button inside a called sub-screen (e.g. cancelling the Add dialog) from being mistaken for a Cancel of the main Work-with-Customers screen.

### Add / Change / Delete / Display Record Workflows

All four share the same screen format [`ZZFT01`](WCUSTSD.DSPF:88) (the "flat" one-customer-per-screen maintenance format) and the confirmation format [`ZZCNF1`](WCUSTSD.DSPF:221), and all loop on `EXFMT`/command-key processing until the user clicks the Exit or Cancel button or the action completes:

- **Add (`ADDREC`, [`WWCUSTS.RPGLE:278`](WWCUSTS.RPGLE:278))**: clears a blank record buffer `CUSTSR`, blanks `PNAME`/`DNAME`/`XWKHTX` (the related-name lookup display fields), sets `ACTDSP` to `'ADDITION'`, defaults the "Date Loaded" field `ZWBPD0` to today (`%date()`) before the screen is first shown (the user may still change it on screen or via the Calendar prompt). Inside the entry loop: `EXFMT ZZFT01`, copy screen fields back to record fields (`EXSR MVSCDB`), clear the program message queue, process the Prompt button (`EXSR SRPROM`) / Orders button (`EXSR ZORDER`) / Transaction History action (commented out, disabled); clicking Exit or Cancel leaves immediately, clicking Prompt or Orders re-iterates the loop (re-display, skipping validation). Otherwise `EXSR VALID1` validates the entered data; on failure the error text is shown and the loop re-iterates. On success, a confirmation screen (`ZZCNF1`) is shown; if the user doesn't cancel, `WRITE CUSTSR` adds the new row to [`CUSTS.PF`](CUSTS.PF:1); a write failure produces message `Y2U0004`; success leaves the subroutine.
- **Change (`CHGREC`, [`WWCUSTS.RPGLE:361`](WWCUSTS.RPGLE:361))**: sets `ACTDSP` to `'  UPDATE'`, calls `EXSR GETREC` to retrieve and lock the record. The edit loop only runs if the record was found with no file error (`*IN99` and `*IN66` both off); otherwise the subroutine falls through without showing the maintenance screen (the error text from `GETREC` is still shown via `ZMSAGE` on the next trailer display). The edit loop behaves like Add (Prompt/Orders/Transaction History actions, validation via `EXSR VALID1`, confirmation via `ZZCNF1`). On confirmation, the record is re-chained for update (`CHAIN(E) CUSTSR`); if still found, screen values are copied into the record buffer (`EXSR MVSCDB`) and then **`XWBAD0` ("Chg-Date") is unconditionally overwritten with `%date()` (today) immediately before the `UPDATE`**, discarding whatever value was displayed/typed in that field — this is an enforced system timestamp, not a true user-editable value, despite the field being unprotected on screen in change mode. `UPDATE CUSTSR` failure produces message `Y2U0007`; if the record is no longer found, the lock is released (`UNLOCK CUSTS`) and the subroutine leaves.
- **Delete (`DELREC`, [`WWCUSTS.RPGLE:455`](WWCUSTS.RPGLE:455))**: sets `ACTDSP` to `'  DELETE'`, calls `EXSR GETREC` (unlike Change, the maintenance screen loop runs regardless of whether `GETREC` reported not-found/locked). Same Prompt/Orders/Transaction History action handling. After confirmation (`ZZCNF1`), the record is re-chained (`CHAIN(E) CUSTSR`); if found, `DELETE CUSTSR` removes it; if not found, the lock is released (`UNLOCK CUSTS`). Either way the subroutine then leaves.
- **Display (`DSPREC`, [`WWCUSTS.RPGLE:522`](WWCUSTS.RPGLE:522))**: sets `ACTDSP` to `' DISPLAY'`, calls `EXSR GETREC` (again, no found/error guard around the screen loop), shows the maintenance screen (all fields protected via indicator `94`, see Field Constraints), allows Prompt/Orders/Transaction History action handling, but performs no validation, no confirmation, and no update/delete — it is read-only.

### Shared Retrieval Logic (`GETREC`, [`WWCUSTS.RPGLE:573`](WWCUSTS.RPGLE:573))

Reads the customer via `CHAIN(N) CUSTS` keyed by `XWBCCD` with resulting indicators for not-found (`99`) and file error (`66`):
- Not found (`99` on) → message `OES0115`.
- File error (`66` on) → if `FILESTS` (the file-status sub-field of the `INFDS`, [`WWCUSTS.RPGLE:23`](WWCUSTS.RPGLE:23)) equals `1218` (IBM i status code for "record currently locked by another job") → message `Y3U9999`; otherwise → generic message `OEM0004`.
- Otherwise (record successfully retrieved and locked) → look up and cache the related descriptive names: salesperson name via `PERSON CHAIN(E) SLMEN`, distributor name via `DSDCDE CHAIN(E) DISTS`, customer-group description via `XWBNCD CHAIN(E) CUSGRP`; then copy all record fields into the screen fields (`EXSR MVDBSC`).

### Field-Level Validation (`VALID1`, [`WWCUSTS.RPGLE:206`](WWCUSTS.RPGLE:206))

Used by both Add and Change. Rules are checked in order and validation stops at the first failure (each failing check does a `LEAVE`), so only the first applicable error message is ever shown in one pass:

1. `XWBCCD` (Customer code) must not be blank → else message `OEM0002`, indicator `31` on.
2. When `ACTDSP = 'ADDITION'`: `XWBCCD` must not already exist in [`CUSTS.PF`](CUSTS.PF:1) (`SETLL` found) → else message `Y2U0003` (duplicate), indicator `31` on.
3. `XWG4TX` (Customer Name) must not be blank → else message `OEM0012`, indicator `32` on.
4. `XWBNCD` (Customer Group) must exist in [`CUSGRP.PF`](CUSGRP.PF:1) → else message `OES0374`, indicator `33` on.
5. `PERSON` (Salesperson code) must exist in [`SLMEN.PF`](SLMEN.PF:1) → else message `OEM0023`, indicator `34` on.
6. `DSDCDE` (Distributor code) must exist in [`DISTS.PF`](DISTS.PF:1) → else message `OEM0018`, indicator `35` on.

All error messages are built by calling program `RTNMSGTEXT` (constant `RTNMTX`, [`WWCUSTS.RPGLE:20`](WWCUSTS.RPGLE:20)) passing a 7-character message ID and receiving back a 132-character message text (`ERRMSG`), which is then moved into the displayable message field `ZMSAGE`.

### Field Prompt / Pop-up Lookups (`SRPROM`, [`WWCUSTS.RPGLE:642`](WWCUSTS.RPGLE:642))

Triggered by clicking the Prompt button while on the maintenance screen [`ZZFT01`](WCUSTSD.DSPF:88). The display file captures the field the cursor is on via `RTNCSRLOC(&RECNAM &SFIELD)` ([`WCUSTSD.DSPF:94`](WCUSTSD.DSPF:94)) into hidden fields `RECNAM`/`SFIELD`. Based on `SFIELD`:

| Cursor field (`SFIELD`) | Program called | Parameters passed |
|---|---|---|
| `ZPERSON` | `SLMENSEL` | `ZPERSON`, `PNAME` |
| `ZWBNCD` | `CUSGRSEL` | `ZWBNCD`, `ZWKHTX` |
| `ZDSDCDE` | `DISTSSEL` | `ZDSDCDE`, `DNAME` |
| `ZWBPD0` | `CALENDAR` | `ZWBPD0`, hardcoded popup position line `15`/column `40` |
| `ZWBAD0` | `CALENDAR` | `ZWBAD0`, hardcoded popup position line `15`/column `22` |
| `ZWARDT` | `CALENDAR` | `ZWARDT`, hardcoded popup position line `15`/column `22` |

If the cursor is on any other field when the Prompt button is clicked, no prompt program is called (no matching `WHEN`/`OTHER`).

### Field Copy Helpers (`MVDBSC` / `MVSCDB`)

`MVDBSC` ([`WWCUSTS.RPGLE:742`](WWCUSTS.RPGLE:742)) copies every maintained [`CUSTS.PF`](CUSTS.PF:1) record field (`X`-prefixed) into its corresponding screen field (`Z`-prefixed) for display; `MVSCDB` ([`WWCUSTS.RPGLE:767`](WWCUSTS.RPGLE:767)) copies the screen fields back into the record fields after the user edits them. The date field `XWARDT`/`ZWARDT` ("Last Sale") is copied with a direct date-to-date assignment (`zWARDT=XWARDT;` / `xWARDT=zWARDT;`) rather than `MOVEL`, since it is a native date (`L`) data type.

### Files, Data Sources Accessed

| Name | Type | Access | Key field(s) | Notes |
|---|---|---|---|---|
| [`WCUSTSD.DSPF`](WCUSTSD.DSPF:1) | Display file (workstation) | Read/Write (`CF E`) | n/a | Subfile [`ZZSF01`](WCUSTSD.DSPF:19)/[`ZZCT01`](WCUSTSD.DSPF:29) (customer list), maintenance format [`ZZFT01`](WCUSTSD.DSPF:88), confirmation [`ZZCNF1`](WCUSTSD.DSPF:221), trailer [`ZZTR01`](WCUSTSD.DSPF:74), message subfile [`ZZMS01`](WCUSTSD.DSPF:195)/[`ZZMC01`](WCUSTSD.DSPF:203), unused format `DUMMY` ([`WCUSTSD.DSPF:215`](WCUSTSD.DSPF:215)) which is never referenced by name in the RPG source. |
| [`CUSTS.PF`](CUSTS.PF:1) | Physical file (Customer master) | Update (`UF A E`, keyed) | `XWBCCD` (Customer code, 11A) | The program's primary data file — read (list/positioning, `SETLL`/`READ(N)`), added to (`WRITE`), updated (`UPDATE`), deleted (`DELETE`), and read by key (`CHAIN`) throughout. `INFDS(FILEDS)` captures the file-status code (`FILESTS`) used to detect record-lock conflicts (status `1218`). |
| [`SLMEN.PF`](SLMEN.PF:1) | Physical file (Salesperson master) | Read only (keyed `CHAIN`) | `PERSON` (3A) | Validates/looks up salesperson code and retrieves `PNAME` (full name). |
| [`CUSFL3.LF`](CUSFL3.LF:1) | Logical file over [`CUSF.PF`](CUSF.PF:1) | Declared, opened — **not actually read** | `CUSNO` (5P 0) | The file is declared (`FCUSFL3 IF E K DISK`) and its field `DSDCDE` is renamed to `XSDCDE` via an I-spec ([`WWCUSTS.RPGLE:42-43`](WWCUSTS.RPGLE:42)) purely to avoid a name clash with the `DSDCDE` field already used from [`CUSTS.PF`](CUSTS.PF:1)/[`DISTS.PF`](DISTS.PF:1). No `CHAIN`/`READ`/`SETLL` is ever issued against `CUSFL3` in the source — it is opened but unused/dead for this program's actual processing. |
| [`CUSGRP.PF`](CUSGRP.PF:1) | Physical file (Customer Group) | Read only (keyed `CHAIN`) | `XWBNCD` (2A) | Validates/looks up customer-group code and retrieves `XWKHTX` (description). |
| [`DISTS.PF`](DISTS.PF:1) | Physical file (Distributor) | Read only (keyed `CHAIN`) | `DSDCDE` (2A) | Validates/looks up distributor code and retrieves `DNAME` (description). |
| [`CONHDRL1.LF`](CONHDRL1.LF:1) | Logical file over [`CONHDR.PF`](CONHDR.PF:1) | Declared, opened — **not actually read** | `XWBCCD`, `XWORDN` | A `CHAIN` against this file in subroutine `ZORDER` to verify a customer has orders before calling `WWCONHDR` is entirely commented out ([`WWCUSTS.RPGLE:706-718`](WWCUSTS.RPGLE:706)); the active code unconditionally calls `WWCONHDR`. The file is opened but unused/dead code. |
| [`TRNHSTL3.LF`](TRNHSTL3.LF:1) | Logical file over [`TRNHST.PF`](TRNHST.PF:1) | Declared, opened — **not actually read** | `XWBCCD`, `XWE4NB`, `XWRICD` | The entire "Transaction History" feature (subroutine `ZHISTO`, option `9` on the subfile, the Transaction History action on the maintenance screens, and the planned call to `WWTRNHST`) is commented out throughout the source. The file is opened but entirely unused/dead for this program. |
| [`CUSF.PF`](CUSF.PF:1) | Physical file | Not directly accessed by this program | `CUSNO` (implied by [`CUSFL3.LF`](CUSFL3.LF:1)) | Only present as the base physical file for the unused [`CUSFL3.LF`](CUSFL3.LF:1) logical. |
| [`CONHDR.PF`](CONHDR.PF:1) | Physical file | Not directly accessed by this program | `XWORDN` | Only present as the base physical file for the unused [`CONHDRL1.LF`](CONHDRL1.LF:1) logical. |
| [`TRNHST.PF`](TRNHST.PF:1) | Physical file | Not directly accessed by this program | `XWE4NB`, `XWDLDT`, `XWC8DT` | Only present as the base physical file for the unused [`TRNHSTL3.LF`](TRNHSTL3.LF:1) logical. |

### Other Programs Called / Integrations

| Program | How called | Parameters passed | Purpose |
|---|---|---|---|
| `XBCCLMSG` | `CALL` | none | Clears the program message queue after every screen interaction (list screen and every maintenance screen). |
| `RTNMSGTEXT` (constant `RTNMTX`) | `CALL` | `MSGID` (7A, in), `ERRMSG` (132A, out) | Looks up and returns display text for a given message ID; used throughout for every validation/error message. |
| `CUSTMNT1` | `CALL` | `XWBCCD` (in/out) | Customer Detail Maintenance — invoked for subfile option `6`. |
| `WWCONHDR` | `CALL` | `XWBCCD` (in/out) | Work with Orders — invoked for subfile option `8` and the Orders button on the maintenance screens (subroutine `ZORDER`). |
| `SLMENSEL` | `CALL` | `ZPERSON`, `PNAME` | Salesperson selection/lookup pop-up, invoked via the Prompt button when the cursor is on the Rep field. |
| `CUSGRSEL` | `CALL` | `ZWBNCD`, `ZWKHTX` | Customer Group selection/lookup pop-up, invoked via the Prompt button when the cursor is on the Customer Group field. |
| `DISTSSEL` | `CALL` | `ZDSDCDE`, `DNAME` | Distributor selection/lookup pop-up, invoked via the Prompt button when the cursor is on the Distributor field. |
| `CALENDAR` | `CALL` | date field (`ZWBPD0`/`ZWBAD0`/`ZWARDT`), `sline`, `spost` (hardcoded popup row/column) | Date-picker pop-up, invoked via the Prompt button when the cursor is on a date field (Date Loaded, Chg-Date, or Last Sale). |
| `WWTRNHST` | Not called — reference is fully commented out | n/a | Intended "Work with Transaction History" integration (subroutine `ZHISTO`); disabled/dead in this version of the program. |
| `CUSTMENU` | Caller (not called by this program) | none documented | The menu program that invokes [`WWCUSTS.RPGLE`](WWCUSTS.RPGLE:1); source not provided. |

### Summary of Unused / Dead Elements

- Constant `INIDAT` ('0001-01-01') — declared, never referenced.
- File [`CUSFL3.LF`](CUSFL3.LF:1) (and its base [`CUSF.PF`](CUSF.PF:1)) — opened, never read; its only trace is the `DSDCDE`→`XSDCDE` rename to avoid a field-name clash.
- File [`CONHDRL1.LF`](CONHDRL1.LF:1) (and its base [`CONHDR.PF`](CONHDR.PF:1)) — opened, never read; the order-existence check against it is commented out.
- File [`TRNHSTL3.LF`](TRNHSTL3.LF:1) (and its base [`TRNHST.PF`](TRNHST.PF:1)) — opened, never read; the entire Transaction History feature (subroutine `ZHISTO`, subfile option `9`, the Transaction History action, and the call to `WWTRNHST`) is commented out.
- Intermediate work field `test8` in `SFLWRT` — assigned but its value is never used (the real computation re-derives the value directly from `xWARDT`).
- Display format `DUMMY` ([`WCUSTSD.DSPF:215`](WCUSTSD.DSPF:215)) — defined in the display file but not referenced anywhere in [`WWCUSTS.RPGLE`](WWCUSTS.RPGLE:1).


## How It Works

### Entry and Initial List Screen

On start, [`WWCUSTS.RPGLE`](WWCUSTS.RPGLE:1) runs `*INZSR` ([`WWCUSTS.RPGLE:624`](WWCUSTS.RPGLE:624)): it turns indicator `*IN82` on permanently (keeps the message subfile control format [`ZZMC01`](WCUSTSD.DSPF:203) initialized/displayable for the whole session via `SFLINZ`/`SFLDSP`/`SFLDSPCTL`/`SFLEND` all conditioned on `82`). It then calls `EXSR SFLWRT` once to load the first page of customers before entering the main loop.

The main loop (`*IN03 DOWEQ '0' ANDEQ *IN12 '0'`, [`WWCUSTS.RPGLE:51`](WWCUSTS.RPGLE:51)) repeats until `*IN03` (Exit button) or `*IN12` (Cancel button) is `'1'`:

- **Clear search:** `LOCATE` is blanked every iteration so a stale search value is never re-applied.
- **Write trailer:** [`ZZTR01`](WCUSTSD.DSPF:74) (message line `ZMSAGE`) is always rewritten.
- **Conditional pending-message display:** `WRITE ZZMC01` executes only `99              WRITE     ZZMC01` — i.e. only when indicator `99` is on — showing the message subfile when a validation/processing error is pending.
- **Display and wait:** `EXFMT ZZCT01` shows the subfile list [`ZZSF01`](WCUSTSD.DSPF:19)/control [`ZZCT01`](WCUSTSD.DSPF:29) and waits for the user to press Enter or click an action button.
- **Clear message queue:** `CALL 'XBCCLMSG'` (no parameters) runs after every screen interaction.
- **Exit check:** if `*IN03='1'` OR `*IN12='1'`, the loop `LEAVE`s immediately — no further processing of the just-entered screen data occurs.
- **Search handling:** if `LOCATE` is not blank (user typed a value into the Search field), `SFLRRN` is reset to `0`, `XWBCCD` is set to `LOCATE`'s value, `EXSR SFLWRT` filters and reloads the list to show only matching customers (exact match first, then other customers whose code starts with the typed text), and the loop `ITER`ates — command-key/row-selection processing for this cycle is skipped entirely.
- **Command key vs. selection:** if indicator `28` is on (`VLDCMDKEY(28 'Valid Command Key')`, [`WCUSTSD.DSPF:15`](WCUSTSD.DSPF:15) — turned on whenever any command key defined on the current format is pressed), `EXSR CMDKEY` runs; otherwise `EXSR ZSELEC` runs to process subfile row option codes.
- **Reload on change:** if `SFLCHG='1'` (set by either `CMDKEY` or `ZSELEC` when data changed), `XWBCCD` is reset to `*LOVAL` and `EXSR SFLWRT` reloads the whole list from the beginning so the change is reflected.

On loop exit, `*INLR` is set on and the program returns (ends). The program takes no parameters, so it always starts showing the top of the customer list — it cannot be invoked already positioned to a specific customer.

### Subfile Load / Paging (`SFLWRT`, [`WWCUSTS.RPGLE:93`](WWCUSTS.RPGLE:93))

- **Fresh-load branch:** when `SFLRRN = 0`, the subfile is cleared (`SETON 74` drives `SFLCLR`), indicators `71` (`SFLDSP`), `72` (`SFLDSPCTL`), `81` (`SFLEND(*MORE)`) are turned off, the empty control record [`ZZCT01`](WCUSTSD.DSPF:29) is rewritten (`WRITE ZZCT01`, with indicator `99` wired to its op-code result slot — set only if the write itself errors, not a condition on whether it executes), indicator `74` is turned back off, `SFLRRN` is re-zeroed, and [`CUSTS.PF`](CUSTS.PF:1) is searched/filtered by key `XWBCCD` (exact match first, then prefix matches).
- **Read-and-build loop:** a page of rows is read (sequential `READ(N) CUSTS` with indicator `81` as its end-of-file result). For each row successfully read (`*IN81='0'`):
  - **First-row cursor:** on the first row of the batch (`SFLCTR = 1`), `SHWREC` is set to that row's `SFLRRN` (positions the subfile cursor there on display).
  - **Clear row selection:** `DSSEL` is blanked for the new row.
  - **Credit-limit transform:** `YWGIVA` (subfile field, `9Y 2` — 7 integer digits, 2 decimals) is set via `Z-ADD` straight from `XWGIVA` ([`CUSTS.PF:30`](CUSTS.PF:30), `15P 2` — 13 integer digits, 2 decimals). No range check is performed; a stored credit limit with more than 7 integer digits would overflow/truncate in the displayed subfile column.
  - **Last-sale-date transform:** `YWARDT` (subfile field, `8 0` numeric) is computed as `%dec(%char(xWARDT:*iso0):8:0)` from `XWARDT` ([`CUSTS.PF:47`](CUSTS.PF:47), native date `L`, "Last Sale"), producing an 8-digit `YYYYMMDD` value. A work field `test8` (`8A`) is assigned the same `%char(xWARDT:*iso0)` string but is never read afterward — it is dead/vestigial and plays no role in the actual `YWARDT` value.
  - `WRITE ZZSF01` adds the row to the subfile (indicator `99` again wired as its op-code result slot, not a condition).
- **Page indicators:** after the loop, indicator `71` (`SFLDSP`) is turned on only if `SFLRRN > 0` (at least one row loaded); indicator `72` (`SFLDSPCTL`) is turned on unconditionally. The pagination feature (`PAGEDOWN(26)`, [`WCUSTSD.DSPF:33`](WCUSTSD.DSPF:33)) is active only while `*IN81` is off (more data remains); using it sets indicator `26`, which `CMDKEY` turns into another `EXSR SFLWRT` call that appends the next page.
- Note: the search/filter is applied using keyed sequential access, so the batch of rows loaded begins from the matching position in key sequence and proceeds forward from there — it is not a record already shown before the filter was applied.

### Row-Selection Processing (`ZSELEC`, [`WWCUSTS.RPGLE:157`](WWCUSTS.RPGLE:157))

`SFLCHG` is reset to `'0'`, then `READC ZZSF01` (result indicator `35`) reads the first subfile row the user flagged with any non-blank `DSSEL` value. The loop (`*IN35 DOWEQ '0'`) continues reading flagged rows until `READC` finds none left (`*IN35` turns on as the genuine end-of-data signal for this `READC`):

- Each pass sets `SFLCHG='1'` unconditionally (any selected row is treated as a change requiring reload), then dispatches on `DSSEL`:
  - `'2'` → **Change** — `EXSR CHGREC`
  - `'4'` → **Delete** — `EXSR DELREC`
  - `'5'` → **Display** — `EXSR DSPREC`
  - `'6'` → **Customer Detail Maintenance** — `CALL 'CUSTMNT1'` passing `XWBCCD`
  - `'8'` → **Work with Orders** — `EXSR ZORDER`
  - `'9'` (Transaction History) — commented out in source; selecting `9` falls through with no matching `WHEN`, so **nothing happens** for that option.
  - **Any other value** (e.g. `'1'`, `'3'`, `'7'`) — no `WHEN`/`OTHER` clause exists, so the option is silently ignored. This is a non-obvious behavior: an invalid option code produces no error message; the row is simply cleared and rewritten as if nothing had been entered.
- After the `SELECT`, `DSSEL` is blanked and `UPDATE ZZSF01` rewrites the row (indicator `99` wired as op-code result, not a condition), then the next flagged row is read (`READC ZZSF01 35`) and the loop repeats.
- After the loop ends, `*IN12` is forced off (so clicking Cancel inside a sub-screen called during row processing is not mistaken for clicking Cancel on the list screen), and `SHWREC` is reset to `1` with `SFLRRN` to `0`. The `EXSR SFLWRT` call that would reload the list here is commented out in source — the actual reload happens back in the mainline loop's `SFLCHG='1'` check.

### Command-Key Processing (`CMDKEY`, [`WWCUSTS.RPGLE:136`](WWCUSTS.RPGLE:136))

A `SELECT` dispatches on which action indicator is on:
- `*IN26` (pagination feature) → `EXSR SFLWRT` (load next page).
- `*IN06` (Add button, `CA06(06 'Add')`, [`WCUSTSD.DSPF:32`](WCUSTSD.DSPF:32), unconditionally active on the list screen) → `EXSR ADDREC`, then `SHWREC` is forced to `1` and `SFLCHG` to `'1'` (forces a full reload and repositions the cursor to the top row — **not** to the newly added customer's row, unless that customer happens to sort first by key).
- In all cases, `*IN12` is forced off at the end of the subroutine (same reasoning as in `ZSELEC` — prevents clicking Cancel in an inner screen from exiting the outer list screen).

### Add / Change / Delete / Display — Shared Screen Mechanics

All four workflows show the single maintenance format [`ZZFT01`](WCUSTSD.DSPF:88) and (for Add/Change/Delete) the confirmation format [`ZZCNF1`](WCUSTSD.DSPF:221). [`ZZFT01`](WCUSTSD.DSPF:88) captures the cursor location into hidden fields `RECNAM`/`SFIELD` via `RTNCSRLOC(&RECNAM &SFIELD)` ([`WCUSTSD.DSPF:94`](WCUSTSD.DSPF:94)), used by the Prompt button.

**Field protection/attributes on [`ZZFT01`](WCUSTSD.DSPF:88):**
- `ACTDSP` (mode caption: `'ADDITION'`, `'  UPDATE'`, `'  DELETE'`, `' DISPLAY'`) is always shown in reverse image (`DSPATR(RI)` unconditional).
- `ZWBCCD` (Customer code): `DSPATR(RI)` when indicator `31` is on (validation error on this field); separately, `DSPATR(PR)` (protected) when indicator `96` is **off** (`N96`). Since `*IN96` is set to `'1'` only in `ADDREC` ([`WWCUSTS.RPGLE:283`](WWCUSTS.RPGLE:283)) and `'0'` in Change/Delete/Display, this field is editable only in Add mode and protected otherwise — the customer key cannot be changed once a record exists.
- `ZWG4TX` (Customer Name) and every other data field below it (`ZWB2CD`, `ZWB3CD`, `ZWHITX`, `ZWE0NB`, `ZWJUN0`, `ZWDVCD`, `ZWBNCD`, `ZPERSON`, `ZDSDCDE`, `ZWBTCD`, `ZWGIVA`, `ZWAOCD`, `ZWBBCD`, `ZWG4T0`, `ZWC7ST`, `ZWDAST`, `ZWBPD0`, `ZWBAD0`, `ZWARDT`): each carries its own `DSPATR(PR)` conditioned on indicator `94` (protected whenever `*IN94='1'`). `*IN94` is `'0'` for Add and Change, `'1'` for Delete and Display — so all these fields are editable in Add/Change and protected (view-only) in Delete/Display. (`ZWBNCD`, `ZPERSON`, `ZDSDCDE` additionally get their own `DSPATR(RI)` on indicators `33`, `34`, `35` respectively — these are separate, independently-conditioned attribute lines, not an OR'd pair with the `94`-conditioned `PR`.)
- `ZWG4TX` also carries `CHECK(LC)` — lowercase letters are accepted on this field without forced upper-case translation (no other `CHECK` or `DSPATR(MDT)` keyword appears anywhere in this display file, so no further field-level required/allow-blank/case constraints exist in the DDS itself — required-ness is instead enforced entirely by the program's own `VALID1` logic described below).
- `CA04` (Prompt button) is defined only when indicator `94` is **off** (`N94`) — i.e. the Prompt button is only available in Add and Change modes; in Delete and Display modes the button is not defined on the format at all, so clicking it there cannot set `*IN04`, and the `*IN04 WHENEQ '1'` branch in those two workflows' command-key `SELECT` is consequently never triggered in practice even though the code is present. Correspondingly, the Prompt button's legend text itself is hidden (`DSPATR(ND)`) whenever `*IN94` is on.
- `CA08` (Orders button) has no conditioning indicator — it is always active in all four modes.

**Common entry-loop pattern** (Add/Change/Delete/Display), each wrapped in `*IN03 DOWNE '1' ANDNE *IN12 '1'` (loop while neither the Exit button nor the Cancel button has been clicked):
1. `EXFMT ZZFT01` displays the maintenance screen and waits.
2. `EXSR MVSCDB` copies the just-entered screen (`Z`-prefixed) fields back into the record-buffer (`X`-prefixed) fields.
3. `CALL 'XBCCLMSG'` clears the message queue.
4. `EXSR OFFIND` clears all validation-error indicators (`99`,`31`–`37`) and blanks `ZMSAGE`.
5. **Action dispatch:** `*IN04` (Prompt button) → `EXSR SRPROM`; `*IN08` (Orders button) → `EXSR ZORDER`; `*IN09` (Transaction History action) is commented out — it does nothing in any workflow.
6. **Exit check:** `*IN03='1'` OR `*IN12='1'` → `LEAVE` (abandon this record action, return to the list without any write/update/delete).
7. **Re-iterate on Prompt/Orders** (`*IN04='1'` OR `*IN08='1'`) → `ITER` — loop back to redisplay immediately, skipping validation/confirmation for this pass.
8. (Add/Change only) `EXSR VALID1` runs; if it set `*IN99` on, the returned error text is moved into `ZMSAGE` and the loop `ITER`ates (redisplay with the error, no confirmation shown).
9. (Add/Change/Delete only) `EXFMT ZZCNF1` shows the confirmation recap screen (all fields output-only, read-only recap of the current values — no further editing happens here).
10. If, at the confirmation screen, **neither** the Exit button nor the Cancel button was clicked (`*IN03 IFNE '1' ANDNE *IN12 '1'`), the actual database operation is performed (write/update/delete, detailed per-workflow below); if the Exit or Cancel button **was** clicked at confirmation, this block is skipped entirely — no database change occurs, and because `*IN03`/`*IN12` are now on, the surrounding `DOWNE` loop condition becomes false and the loop ends on its own without an explicit `LEAVE` and without redisplaying [`ZZFT01`](WCUSTSD.DSPF:88). This is a subtle but important flow: clicking Cancel at the confirmation screen cancels the whole action in one step, falling straight back out to the customer list.

### Add (`ADDREC`, [`WWCUSTS.RPGLE:278`](WWCUSTS.RPGLE:278))

- Sets `*IN94='0'` (fields unprotected), `*IN96='1'` (customer code field unprotected), `*IN97='0'`, `ACTDSP='ADDITION'`, runs `EXSR OFFIND`.
- `CLEAR CUSTSR` zeroes/blanks the entire record buffer — **every** field on [`CUSTS.PF`](CUSTS.PF:1), including the many statistics/history fields never shown on the maintenance screen (`XWF0VA`, `XWASDT`, `XWF0V0`, `XWBQDT`, `XWF1VA`, `XWF1V0`, `XWF2VA`, `XWF3VA`, `XWF4VA`, `XWF6VA`, `XWIDV0`, `XWGAVA`, `XWGBVA`–`XWGGVA` aging buckets, `CUSNO`) is initialized to zero/blank for a newly-added customer; these fields are never populated by this program and are presumably maintained elsewhere (e.g. by transaction-history processing).
- `PNAME`, `DNAME`, `XWKHTX` (the related-description display fields for salesperson/distributor/customer-group) are explicitly blanked.
- `EXSR MVDBSC` copies the (now blank) record fields to the screen fields.
- `ZWBPD0 = %date()` defaults the "Date Loaded" field to today **before** the screen is first shown; the user may still change it on screen or via the Calendar prompt — this is a default, not an enforced value.
- Runs the common entry loop described above. On reaching the write step: `WRITE CUSTSR` (result indicator `99`); if `99` is on (write failed, e.g. a duplicate added concurrently by another job after validation passed), message `Y2U0004` is shown and the loop re-iterates to let the user retry; if `99` is off (success), the subroutine `LEAVE`s.

### Change (`CHGREC`, [`WWCUSTS.RPGLE:361`](WWCUSTS.RPGLE:361))

- Sets `ACTDSP='  UPDATE'`, `*IN94='0'`, `*IN96='0'`, `*IN97='0'`, runs `EXSR OFFIND`, then `EXSR GETREC` to retrieve the record (see Retrieval below).
- **Guard:** the entire entry loop (display/edit/confirm/update) runs only if `*IN99='0'` AND `*IN66='0'` (record found with no file error) — i.e. **`AND`, not `OR`**: both conditions must hold. If the record is not found, or a file error (e.g. lock conflict) occurred, the maintenance screen is never shown for this action; the error text set by `GETREC` is left in `ZMSAGE` to display on the trailer the next time the list screen's trailer is written.
- Runs the common entry loop. On confirmation: the record is re-fetched **with a lock** via `CHAIN(E) CUSTSR` (unlike `GETREC`'s initial `CHAIN(N)` which takes **no** lock — see Retrieval below); if still found (`%found(custs)`), `EXSR MVSCDB` copies screen values into the record buffer, and then **`XWBAD0` ("Chg-Date") is unconditionally overwritten with `%date()` (today), discarding whatever was typed/displayed in that field**, immediately before `UPDATE CUSTSR` — this happens even though the field is unprotected and editable on screen during Change, so any user-entered Chg-Date value is silently discarded and replaced with the system date at commit time. `UPDATE CUSTSR` failure (indicator `99`) shows message `Y2U0007` and the loop re-iterates; success leaves the subroutine. If the record is no longer found on the re-chain (deleted by another job in the meantime), the record lock is released (`UNLOCK CUSTS`) and the subroutine leaves without updating.
- On leaving, `SHWREC` is set to the original `SFLRRN` so the list redisplay cursor returns to the same row.

### Delete (`DELREC`, [`WWCUSTS.RPGLE:455`](WWCUSTS.RPGLE:455))

- Sets `ACTDSP='  DELETE'`, `*IN94='1'` (fields protected — view-only), `*IN96='0'`, `*IN97='1'`, runs `EXSR OFFIND`, then `EXSR GETREC`.
- Unlike Change, there is **no** found/error guard here — the entry loop (screen display) runs regardless of whether `GETREC` reported not-found or a file error; the user would simply see the maintenance screen with blank/stale fields and whatever error text `GETREC` produced on the next trailer.
- No validation (`VALID1`) is called for Delete (fields are protected, nothing to validate).
- On confirmation, the record is re-chained **with a lock** (`CHAIN(E) CUSTSR`); if found, `DELETE CUSTSR` removes it; if not found, the lock is released (`UNLOCK CUSTS`). Either way, the subroutine then unconditionally `LEAVE`s (single confirmation attempt; no retry loop on delete failure).
- `SHWREC` is reset to the original `SFLRRN` on exit.

### Display (`DSPREC`, [`WWCUSTS.RPGLE:522`](WWCUSTS.RPGLE:522))

- Sets `ACTDSP=' DISPLAY'`, `*IN94='1'` (protected/view-only), `*IN96='0'`, `*IN97='0'`, runs `EXSR OFFIND`, then `EXSR GETREC`.
- No found/error guard around the entry loop (same as Delete).
- Runs only the display/Prompt/Orders portion of the common loop — no `VALID1`, no confirmation screen, no write/update/delete. It is purely read-only; the Exit or Cancel button is the only way out.
- `SHWREC` is reset to the original `SFLRRN` on exit.

### Retrieval (`GETREC`, [`WWCUSTS.RPGLE:573`](WWCUSTS.RPGLE:573))

`XWBCCD CHAIN(N) CUSTS` (result indicators `99`=not-found, `66`=file error). The `(N)` extender means this chain does **not** lock the record — the user can sit on the Change/Delete/Display screen indefinitely without holding a lock on the row.
- **Not found** (`*IN99` on) → message `OES0115`.
- **File error** (`*IN66` on) → if `FILESTS` (the file-status sub-field of `INFDS(FILEDS)`, positions 11–15 of the file-feedback area) equals `1218` (record locked by another job) → message `Y3U9999`; otherwise → generic message `OEM0004`.
- **Otherwise** (record retrieved cleanly): related descriptive values are looked up and cached — salesperson name via `PERSON CHAIN(E) SLMEN`, distributor name via `DSDCDE CHAIN(E) DISTS`, customer-group description via `XWBNCD CHAIN(E) CUSGRP` — then `EXSR MVDBSC` copies all record fields to the screen fields.

Because the initial read is lock-free, the actual row lock is only acquired later, momentarily, by the separate `CHAIN(E) CUSTSR` performed in `CHGREC`/`DELREC` immediately before the `UPDATE`/`DELETE` — i.e. the record is locked only for the instant needed to commit the change, not for the whole time the user is looking at/editing the screen.

### Validation (`VALID1`, [`WWCUSTS.RPGLE:206`](WWCUSTS.RPGLE:206))

Called by both Add and Change. Checks run in this exact order; each failing check sets the general error flag `*IN99` on, a field-specific indicator, builds the message text via `RTNMSGTEXT` (constant `RTNMTX`), and then `LEAVE`s the validation block immediately — so only the first failing rule in a given pass is ever reported:

1. **Customer code required:** `XWBCCD` must not be blank → else `*IN99`, `*IN31` on, message `OEM0002`.
2. **Duplicate-on-add check:** only when `ACTDSP = 'ADDITION'` — `XWBCCD SETLL CUSTS` (result indicator `99`); if `'1'` (a record with that key already exists) → `*IN31` on, message `Y2U0003`.
3. **Customer name required:** `XWG4TX` must not be blank → else `*IN32`, `*IN99` on, message `OEM0012`.
4. **Customer Group must exist:** `XWBNCD CHAIN CUSGRP` (result `99`); if not found → `*IN33` on, message `OES0374`.
5. **Salesperson must exist:** `PERSON CHAIN SLMEN` (result `99`); if not found → `*IN34` on, message `OEM0023`.
6. **Distributor must exist:** `DSDCDE CHAIN DISTS` (result `99`); if not found → `*IN35` on, message `OEM0018`.

All messages are obtained by calling `RTNMSGTEXT` with a 7-character `MSGID` and receiving a 132-character `ERRMSG`, which is then copied into the 78-character displayable `ZMSAGE` field (truncated to 78 characters on the screen).

### Field Prompt Pop-ups (`SRPROM`, [`WWCUSTS.RPGLE:642`](WWCUSTS.RPGLE:642))

Triggered by the Prompt button (only reachable in Add/Change — see Prompt button protection notes above). Dispatches on the cursor-location field `SFIELD`:

| Cursor field (`SFIELD`) | Program called | Parameters passed |
|---|---|---|
| `ZPERSON` | `SLMENSEL` | `ZPERSON`, `PNAME` |
| `ZWBNCD` | `CUSGRSEL` | `ZWBNCD`, `ZWKHTX` |
| `ZDSDCDE` | `DISTSSEL` | `ZDSDCDE`, `DNAME` |
| `ZWBPD0` | `CALENDAR` | `ZWBPD0`, fixed popup line `15`, column `40` |
| `ZWBAD0` | `CALENDAR` | `ZWBAD0`, fixed popup line `15`, column `22` |
| `ZWARDT` | `CALENDAR` | `ZWARDT`, fixed popup line `15`, column `22` |

If the cursor is on any other field, no `WHEN` matches and no prompt program runs — the Prompt button silently does nothing.

### Field Copy Helpers

`MVDBSC` ([`WWCUSTS.RPGLE:742`](WWCUSTS.RPGLE:742)) copies every maintained [`CUSTS.PF`](CUSTS.PF:1) record field (`X`-prefixed) to its corresponding screen field (`Z`-prefixed): `XWBCCD→ZWBCCD`, `XWG4TX→ZWG4TX`, `XWB2CD→ZWB2CD`, `XWB3CD→ZWB3CD`, `XWHITX→ZWHITX`, `XWE0NB→ZWE0NB`, `XWJUN0→ZWJUN0`, `XWDVCD→ZWDVCD`, `XWBNCD→ZWBNCD`, `PERSON→ZPERSON`, `DSDCDE→ZDSDCDE`, `XWBTCD→ZWBTCD`, `XWGIVA→ZWGIVA`, `XWAOCD→ZWAOCD`, `XWBBCD→ZWBBCD`, `XWG4T0→ZWG4T0`, `XWC7ST→ZWC7ST`, `XWDAST→ZWDAST`, `XWBPD0→ZWBPD0`, `XWBAD0→ZWBAD0`, `XWKHTX→ZWKHTX`, plus `zWARDT=XWARDT` (native-date-to-date assignment, not `MOVEL`, since `XWARDT`/`ZWARDT` are both the `L` date type). `MVSCDB` ([`WWCUSTS.RPGLE:767`](WWCUSTS.RPGLE:767)) performs the identical set of copies in reverse (`Z`→`X`) after the user edits the screen, likewise ending with `xWARDT=zWARDT`. All of the statistics/history fields on [`CUSTS.PF`](CUSTS.PF:1) that are not listed above (and not shown on [`ZZFT01`](WCUSTSD.DSPF:88)) are never touched by these helpers — on Change, they simply retain whatever value was already stored in the record before the chain-and-update.

### Indicator Reuse Notes (non-obvious, but not bugs)

- **Indicator `99`** plays three distinct roles in this program: (a) the general "validation/retrieval failed" flag set throughout `VALID1`/`GETREC` and tested by the calling workflow; (b) a conditioning indicator in the mainline (`99 WRITE ZZMC01`) that shows the pending-message subfile; (c) the op-code result indicator wired to the otherwise-unconditional `WRITE ZZCT01` and `WRITE ZZSF01` operations inside `SFLWRT` (it would only turn on there if those specific display-file writes themselves fail — not a normal occurrence). Each workflow calls `EXSR OFFIND` at its start, which clears `*IN99` (and `31`–`37`) before any of these meanings can cross-contaminate between screens.
- **Indicator `35`** is both the `READC ZZSF01` end-of-data result indicator in `ZSELEC` and the "Distributor code invalid" error indicator set by `VALID1` (also conditions `DSPATR(RI)` on `ZDSDCDE` in [`ZZFT01`](WCUSTSD.DSPF:88)). Because `READC` always resets its result indicator deterministically on each call, and `OFFIND` clears `35` again at the start of every Add/Change/Delete/Display invocation, the dual use does not produce incorrect behavior, but it means the same indicator number carries different meaning depending on which screen/subroutine is active at the time.

### Orders Integration (`ZORDER`, [`WWCUSTS.RPGLE:702`](WWCUSTS.RPGLE:702))

Reached from subfile option `8` and from the Orders button on any of the four maintenance screens. The originally-coded check — `XWBCCD CHAIN CONHDRL1` to confirm the customer actually has order headers before proceeding, with message `YYG0012` if none — is entirely commented out. The active code unconditionally calls `WWCONHDR` passing `XWBCCD`, regardless of whether the customer has any orders.

### Disabled / Dead Features

- **Transaction History:** subfile option `9`, the Transaction History action check (`*IN09`) in every workflow's command-key `SELECT`, the `ZHISTO` subroutine, and the intended call to `WWTRNHST` are all commented out. Clicking the Transaction History action or typing `9` has no effect anywhere in this program.
- **`CONHDRL1.LF`** (and base [`CONHDR.PF`](CONHDR.PF:1)) is opened but its only read (the order-existence pre-check in `ZORDER`) is commented out — never actually read.
- **`TRNHSTL3.LF`** (and base [`TRNHST.PF`](TRNHST.PF:1)) is opened but never read — only referenced by the disabled Transaction History feature.
- **`CUSFL3.LF`** (and base [`CUSF.PF`](CUSF.PF:1)) is opened but never read; its field `DSDCDE` is renamed to `XSDCDE` via an I-spec purely to avoid a name clash with the `DSDCDE` field used from [`CUSTS.PF`](CUSTS.PF:1)/[`DISTS.PF`](DISTS.PF:1) — no business logic depends on it.
- **Work field `test8`** in `SFLWRT` is assigned but never subsequently read (the real `YWARDT` computation re-derives its value directly from `xWARDT`).
- **Constant `INIDAT`** (`'0001-01-01'`) is declared but never referenced.
- **Display format `DUMMY`** ([`WCUSTSD.DSPF:215`](WCUSTSD.DSPF:215)) is defined in the display file but never referenced by name in the RPG source.

### Data Model Reference (for reimplementation)

[`CUSTS.PF`](CUSTS.PF:1) record format `CUSTSR`, keyed on `XWBCCD` (11A, unique). Fields shown/editable on [`ZZFT01`](WCUSTSD.DSPF:88): `XWBCCD` (11A, Customer — editable only on Add), `XWG4TX` (40A, Name, required, allows lowercase), `XWB2CD` (11A, Statement Account), `XWB3CD` (11A, Related Account), `XWHITX` (15A, Tax Reg), `XWE0NB` (9P 0, Bank, `EDTCDE(4)`), `XWJUN0` (15P 0, Bank A/c, `EDTCDE(3)`), `XWDVCD` (3A, Forex), `XWBNCD` (2A, Customer Group, must exist in [`CUSGRP.PF`](CUSGRP.PF:1)), `PERSON` (3A, Rep, must exist in [`SLMEN.PF`](SLMEN.PF:1)), `DSDCDE` (2A, Distributor, must exist in [`DISTS.PF`](DISTS.PF:1)), `XWBTCD` (3A, Terms), `XWGIVA` (15P 2, Credit Limit, `EDTCDE(M)`), `XWAOCD` (3A, Settlement Discount), `XWBBCD` (3A, Interest), `XWG4T0` (10A, Credit Guarantee), `XWC7ST` (1A, Back-Order flag), `XWDAST` (1A, Language), `XWBPD0` (date `L`, Date Loaded — defaults to today on Add), `XWBAD0` (date `L`, Chg-Date — forced to today on every Change, regardless of entered value), `XWARDT` (date `L`, Last Sale). Fields present on the file but **not** shown/editable on any screen in this program: `XWF0VA`, `XWASDT`, `XWF0V0`, `XWBQDT`, `XWF1VA`, `XWF1V0`, `XWF2VA`, `XWF3VA`, `XWF4VA`, `XWF6VA`, `XWIDV0`, `XWGAVA`, `XWGBVA`, `XWGCVA`, `XWGDVA`, `XWGEVA`, `XWGFVA`, `XWGGVA` (all `15P 2`, various sales/aging statistics), `CUSNO` (5P 0, Prospect Number) — all zeroed on Add via `CLEAR CUSTSR` and left untouched on Change.

[`CUSGRP.PF`](CUSGRP.PF:1) keyed on `XWBNCD` (2A), holds `XWKHTX` (40A description). [`SLMEN.PF`](SLMEN.PF:1) keyed on `PERSON` (3A), holds `PNAME` (34A). [`DISTS.PF`](DISTS.PF:1) keyed on `DSDCDE` (2A), holds `DNAME` (34A). These three files are read-only lookups for this program (validated in `VALID1`, retrieved for display in `GETREC`).


## Data Value Mappings

### Field: `DSSEL`

Subfile row-selection option code (display file [`WCUSTSD.DSPF:21`](WCUSTSD.DSPF:21), 1 character, input-capable column on the customer list). Interpreted in `ZSELEC` ([`WWCUSTS.RPGLE:168`](WWCUSTS.RPGLE:168)):

- **2** — *Change* — Opens the maintenance screen in edit mode for the selected customer (`EXSR CHGREC`).
- **4** — *Delete* — Opens the maintenance screen (view-only) and prompts to confirm deletion of the selected customer (`EXSR DELREC`).
- **5** — *Display* — Opens the maintenance screen read-only, with no update/delete capability (`EXSR DSPREC`).
- **6** — *Customer Detail Maintenance* — Calls external program `CUSTMNT1` passing the customer code `XWBCCD`, bypassing this program's own maintenance screen entirely.
- **8** — *Work with Orders* — Calls `WWCONHDR` for the selected customer (`EXSR ZORDER`).
- **9** — *Work with Transaction History* — Defined as an intended option in the design, but the corresponding code (`EXSR ZHISTO`) is commented out in source; selecting `9` has no effect.
- *(any other value, e.g. 1, 3, 7)* — No matching `WHEN`/`OTHER` clause exists; the row is silently cleared and rewritten with no error message and no action taken.

### Field: `ACTDSP`

Mode caption shown in reverse image at the top of the maintenance screen [`ZZFT01`](WCUSTSD.DSPF:88) ([`WCUSTSD.DSPF:106`](WCUSTSD.DSPF:106)), 10 characters:

- **`ADDITION`** — *Add mode.* Set at the start of `ADDREC` ([`WWCUSTS.RPGLE:285`](WWCUSTS.RPGLE:285)); also drives the duplicate-key check in `VALID1` (only checked for existing key when `ACTDSP = 'ADDITION'`).
- **`  UPDATE`** (2 leading blanks) — *Change mode.* Set at the start of `CHGREC` ([`WWCUSTS.RPGLE:365`](WWCUSTS.RPGLE:365)).
- **`  DELETE`** (2 leading blanks) — *Delete mode.* Set at the start of `DELREC` ([`WWCUSTS.RPGLE:459`](WWCUSTS.RPGLE:459)).
- **` DISPLAY`** (1 leading blank) — *Display/view-only mode.* Set at the start of `DSPREC` ([`WWCUSTS.RPGLE:529`](WWCUSTS.RPGLE:529)).

### Field: `SFIELD`

Hidden field populated by `RTNCSRLOC(&RECNAM &SFIELD)` ([`WCUSTSD.DSPF:94`](WCUSTSD.DSPF:94)) identifying the field the cursor was on when the Prompt button was clicked on [`ZZFT01`](WCUSTSD.DSPF:88). Interpreted in `SRPROM` ([`WWCUSTS.RPGLE:647`](WWCUSTS.RPGLE:647)):

- **`ZPERSON`** — *Rep field.* Calls `SLMENSEL` to look up/select a salesperson code.
- **`ZWBNCD`** — *Customer Group field.* Calls `CUSGRSEL` to look up/select a customer-group code.
- **`ZDSDCDE`** — *Distributor field.* Calls `DISTSSEL` to look up/select a distributor code.
- **`ZWBPD0`** — *Date Loaded field.* Calls `CALENDAR` date-picker popup positioned at screen row 15, column 40.
- **`ZWBAD0`** — *Chg-Date field.* Calls `CALENDAR` date-picker popup positioned at screen row 15, column 22.
- **`ZWARDT`** — *Last Sale field.* Calls `CALENDAR` date-picker popup positioned at screen row 15, column 22.
- *(any other field)* — No matching `WHEN`; the Prompt button does nothing.

### Field: `FILESTS` (file-status sub-field of `INFDS(FILEDS)`, [`WWCUSTS.RPGLE:23-24`](WWCUSTS.RPGLE:23))

- **1218** — *Record currently locked by another job/user.* Tested in `GETREC` ([`WWCUSTS.RPGLE:590`](WWCUSTS.RPGLE:590)) when a file-error indicator (`*IN66`) is on after the customer `CHAIN`; produces message `Y3U9999` instead of the generic file-error message.
- *(any other non-zero file-status value)* — Produces the generic message `OEM0004`.

### Field: `MSGID` (7-character message identifier passed to `RTNMSGTEXT`)

- **OEM0002** — *Customer code is blank.* Raised in `VALID1` when `XWBCCD` is blank (Add or Change).
- **Y2U0003** — *Duplicate customer code on Add.* Raised in `VALID1` when `XWBCCD` already exists in [`CUSTS.PF`](CUSTS.PF:1) and `ACTDSP = 'ADDITION'`.
- **OEM0012** — *Customer Name is blank.* Raised in `VALID1` when `XWG4TX` is blank.
- **OES0374** — *Customer Group code not found.* Raised in `VALID1` when `XWBNCD` does not exist in [`CUSGRP.PF`](CUSGRP.PF:1).
- **OEM0023** — *Salesperson code not found.* Raised in `VALID1` when `PERSON` does not exist in [`SLMEN.PF`](SLMEN.PF:1).
- **OEM0018** — *Distributor code not found.* Raised in `VALID1` when `DSDCDE` does not exist in [`DISTS.PF`](DISTS.PF:1).
- **OES0115** — *Customer record not found.* Raised in `GETREC` when the keyed `CHAIN(N)` to [`CUSTS.PF`](CUSTS.PF:1) fails to find the record (`*IN99` on).
- **Y3U9999** — *Record locked by another job.* Raised in `GETREC` when a file error occurs and `FILESTS = 1218`.
- **OEM0004** — *Generic file error.* Raised in `GETREC` when a file error occurs and `FILESTS` is anything other than `1218`.
- **Y2U0004** — *Add (WRITE) failed.* Raised in `ADDREC` when `WRITE CUSTSR` fails (e.g. a concurrent duplicate add by another job).
- **Y2U0007** — *Update failed.* Raised in `CHGREC` when `UPDATE CUSTSR` fails.

## Business Constants

- **Message-lookup program name** — `` `RTNMSGTEXT` `` (constant `RTNMTX`, [`WWCUSTS.RPGLE:20`](WWCUSTS.RPGLE:20)) — *Centralizes all displayable error/confirmation text in one external message-text service.* If changed, every validation/error message in this program would fail to resolve text unless the replacement program implements the same calling interface (`MSGID` 7A in / `ERRMSG` 132A out).
- **Record-locked file status code** — `` `1218` `` ([`WWCUSTS.RPGLE:590`](WWCUSTS.RPGLE:590)) — *The fixed IBM i file-status value indicating another job currently holds a lock on the record being chained to.* Used to choose between the specific lock-conflict message `Y3U9999` and the generic file-error message `OEM0004`; if this value were wrong, lock conflicts would be reported with a misleading generic error instead.
- **Calendar popup position for Date Loaded** — `` `line 15, column 40` `` ([`WWCUSTS.RPGLE:660-661`](WWCUSTS.RPGLE:660)) — *Hardcoded screen coordinates so the `CALENDAR` pop-up program displays near the `ZWBPD0` field.* If the screen layout changes, this hardcoded position would need to move with it or the popup would appear in the wrong place.
- **Calendar popup position for Chg-Date / Last Sale** — `` `line 15, column 22` `` ([`WWCUSTS.RPGLE:667-668, 674-675`](WWCUSTS.RPGLE:667)) — *Hardcoded screen coordinates so the `CALENDAR` pop-up displays near `ZWBAD0`/`ZWARDT`.* Same risk as above if the screen layout changes.
- **Unused constant `INIDAT`** — `` `'0001-01-01'` `` ([`WWCUSTS.RPGLE:21`](WWCUSTS.RPGLE:21)) — *Declared but never referenced anywhere in the program.* Changing or removing it has no effect on behavior; included here only because it is a named business-looking constant in the source.
- **Add button definition** — `` `CA06(06 'Add')` `` ([`WCUSTSD.DSPF:32`](WCUSTSD.DSPF:32)) — *The Add button is the fixed control that triggers Add (`EXSR ADDREC`) from the customer list screen.* If remapped, the Add workflow would need to be triggered by whatever control replaces it.
- **Exit/Cancel button definitions** — `` `CA03(03 'Exit')` `` and `` `CA12(12 'Cancel')` `` ([`WCUSTSD.DSPF:13-14`](WCUSTSD.DSPF:13)) — *The Exit and Cancel buttons are the fixed controls recognized throughout every screen in this program as "leave this screen/action without saving."* Both are tested identically (`*IN03` OR `*IN12`) at every exit point; changing one without the other would break the symmetric exit logic.

## Field Constraints

### Field: `XWBCCD` / `ZWBCCD` (Customer code)

- **required** — *Must not be blank.* Enforced in `VALID1` ([`WWCUSTS.RPGLE:212`](WWCUSTS.RPGLE:212)); failing this is the customer's unique identifying key and cannot be left empty.
- **length** — *11 characters, alphanumeric.* Matches the key length of [`CUSTS.PF`](CUSTS.PF:4) (`XWBCCD 11A`), the file's unique key.
- **uniqueness (other)** — *When adding (`ACTDSP = 'ADDITION'`), must not already exist in [`CUSTS.PF`](CUSTS.PF:1)* (checked via `SETLL`); duplicates are rejected with message `Y2U0003` to preserve the file's `UNIQUE` key constraint.
- **other (conditional protection)** — *Editable only when indicator `*IN96` is on (Add mode); protected (`DSPATR(PR)` conditioned on `N96`, [`WCUSTSD.DSPF:110`](WCUSTSD.DSPF:110)) in Change/Delete/Display.* The customer key cannot be changed once a record exists.
- **other (visual error flag)** — *Shown in reverse image (`DSPATR(RI)`) when indicator `31` is on* ([`WCUSTSD.DSPF:109`](WCUSTSD.DSPF:109)), i.e. when this field failed validation.

### Field: `XWG4TX` / `ZWG4TX` (Customer Name)

- **required** — *Must not be blank.* Enforced in `VALID1` ([`WWCUSTS.RPGLE:234`](WWCUSTS.RPGLE:234)) with message `OEM0012`; a customer record must have a name.
- **length** — *40 characters.*
- **format** — *`CHECK(LC)` keyword* ([`WCUSTSD.DSPF:115`](WCUSTSD.DSPF:115), unconditional, no indicator) — *lowercase letters are accepted on entry without forced upper-case translation,* unlike most other alphanumeric fields on this screen which are implicitly upper-cased by default DDS behavior.
- **other (conditional protection)** — *Protected (`DSPATR(PR)`) when indicator `94` is on* ([`WCUSTSD.DSPF:114`](WCUSTSD.DSPF:114)) — editable in Add/Change, view-only in Delete/Display.
- **other (visual error flag)** — *Shown in reverse image when indicator `32` is on* ([`WCUSTSD.DSPF:113`](WCUSTSD.DSPF:113)), i.e. when this field failed validation.

### Field: `XWBNCD` / `ZWBNCD` (Customer Group)

- **referential integrity (other)** — *Must exist as a key in [`CUSGRP.PF`](CUSGRP.PF:1).* Enforced in `VALID1` ([`WWCUSTS.RPGLE:244`](WWCUSTS.RPGLE:244)) via `CHAIN`; failure produces message `OES0374`.
- **length** — *2 characters.*
- **other (conditional protection)** — *Protected when indicator `94` is on* ([`WCUSTSD.DSPF:136`](WCUSTSD.DSPF:136)).
- **other (visual error flag)** — *Shown in reverse image when indicator `33` is on* ([`WCUSTSD.DSPF:137`](WCUSTSD.DSPF:137)).

### Field: `PERSON` / `ZPERSON` (Salesperson / Rep)

- **referential integrity (other)** — *Must exist as a key in [`SLMEN.PF`](SLMEN.PF:1).* Enforced in `VALID1` ([`WWCUSTS.RPGLE:254`](WWCUSTS.RPGLE:254)) via `CHAIN`; failure produces message `OEM0023`.
- **length** — *3 characters.*
- **other (conditional protection)** — *Protected when indicator `94` is on* ([`WCUSTSD.DSPF:140`](WCUSTSD.DSPF:140)).
- **other (visual error flag)** — *Shown in reverse image when indicator `34` is on* ([`WCUSTSD.DSPF:141`](WCUSTSD.DSPF:141)).

### Field: `DSDCDE` / `ZDSDCDE` (Distributor)

- **referential integrity (other)** — *Must exist as a key in [`DISTS.PF`](DISTS.PF:1).* Enforced in `VALID1` ([`WWCUSTS.RPGLE:264`](WWCUSTS.RPGLE:264)) via `CHAIN`; failure produces message `OEM0018`.
- **length** — *2 characters.*
- **other (conditional protection)** — *Protected when indicator `94` is on* ([`WCUSTSD.DSPF:146`](WCUSTSD.DSPF:146)).
- **other (visual error flag)** — *Shown in reverse image when indicator `35` is on* ([`WCUSTSD.DSPF:147`](WCUSTSD.DSPF:147)).

### Field: `XWBPD0` / `ZWBPD0` (Date Loaded)

- **initialization** — *Defaults to today's date via `ZWBPD0 = %date()`* ([`WWCUSTS.RPGLE:293`](WWCUSTS.RPGLE:293)) immediately before the Add screen is first shown; the user may still override it on screen or via the `CALENDAR` prompt — this is a default value only, not an enforced one.
- **other (conditional protection)** — *Protected when indicator `94` is on* ([`WCUSTSD.DSPF:171`](WCUSTSD.DSPF:171)) — editable in Add/Change, view-only in Delete/Display.

### Field: `XWBAD0` / `ZWBAD0` (Chg-Date)

- **initialization (enforced)** — *Unconditionally overwritten with today's date via `XWBAD0 = %date()`* ([`WWCUSTS.RPGLE:426`](WWCUSTS.RPGLE:426)) immediately before every `UPDATE CUSTSR` in `CHGREC`, discarding whatever value the user typed or selected via the `CALENDAR` prompt for this field. The field is unprotected and editable on screen during Change, but any user-entered value is silently replaced with the system date at commit time — this is a true enforced system timestamp, not a genuinely user-editable value, despite its display-file attributes suggesting otherwise.
- **other (conditional protection)** — *Protected when indicator `94` is on* ([`WCUSTSD.DSPF:177`](WCUSTSD.DSPF:177)) — editable in Add/Change, view-only in Delete/Display.

### Field: `XWARDT` / `ZWARDT` (Last Sale)

- **other (conditional protection)** — *Protected when indicator `94` is on* ([`WCUSTSD.DSPF:177`](WCUSTSD.DSPF:177) area — note: same indicator `94` block governs this and `XWBAD0`; see source for exact line) — editable in Add/Change, view-only in Delete/Display, though this program does not actually set this field's value anywhere outside of screen-to-record copy helpers.
- **other (field copy mechanism)** — *Copied via direct date-to-date assignment (`zWARDT=XWARDT` / `xWARDT=zWARDT`)* in `MVDBSC`/`MVSCDB` rather than `MOVEL`, because `XWARDT`/`ZWARDT` are both native date (`L`) data type fields — any reimplementation must preserve true date semantics (not character/numeric) for this field.

### Field: `YWGIVA` (subfile display column for Credit Limit)

- **range/length (truncation risk)** — *Declared `9Y 2` (7 integer digits + 2 decimal) in the subfile record [`ZZSF01`](WCUSTSD.DSPF:24), populated via straight `Z-ADD` from `XWGIVA`* ([`CUSTS.PF:30`](CUSTS.PF:30), declared `15P 2` — 13 integer digits + 2 decimal) *with no range check.* A stored credit limit with more than 7 integer digits would overflow/truncate when displayed in the subfile list column (the maintenance screen field `ZWGIVA` itself, by contrast, uses `REFFLD(XWGIVA DMTRAIN/CUSTS)` and so inherits the full `15P 2` size with no truncation).

### Field: `YWARDT` (subfile display column for Last Sale date)

- **format (transform)** — *Declared `8 0` numeric in the subfile record [`ZZSF01`](WCUSTSD.DSPF:25), computed as `%dec(%char(xWARDT:*iso0):8:0)`* from `XWARDT` (native date `L`), producing an 8-digit `YYYYMMDD` numeric value for display with `EDTWRD('    /  /  ')` ([`WCUSTSD.DSPF:25`](WCUSTSD.DSPF:25)). No precision is lost in this specific transform since a native date converted to ISO format and then to an 8-digit number exactly represents year/month/day.

### Field: `DSSEL` (subfile option entry column)

- **length** — *1 character,* input-capable (`B`) on [`ZZSF01`](WCUSTSD.DSPF:21); holds exactly one of the coded option values described in Data Value Mappings above, or is left blank for "no action this row."
- **initialization** — *Blanked for every row as it is loaded into the subfile* (`MOVE *BLANKS DSSEL`, [`WWCUSTS.RPGLE:118`](WWCUSTS.RPGLE:118)) and again after each row's selection is processed ([`WWCUSTS.RPGLE:190`](WWCUSTS.RPGLE:190)), so a prior option code never lingers on redisplay.

### Field: `LOCATE` (Search field)

- **length** — *11 characters,* matching the customer key length ([`CUSTS.PF:4`](CUSTS.PF:4)), used to search/filter the subfile by key (exact match first, then prefix matches) when non-blank.
- **initialization** — *Blanked at the top of every mainline loop iteration* ([`WWCUSTS.RPGLE:53`](WWCUSTS.RPGLE:53)) so a previously-entered search value is never silently re-applied on a later screen cycle.


## User Interface

### Customer List Screen (Work with Customers)

**Type:** subfile. **Category:** standalone (reached directly from the `CUSTMENU` menu program with no incoming key/filter parameter — this program always starts positioned at the top of the customer list).

**Record formats used:** [`ZZSF01`](WCUSTSD.DSPF:19) (subfile detail — one row per customer), [`ZZCT01`](WCUSTSD.DSPF:29) (subfile control, shown via `EXFMT`), [`ZZTR01`](WCUSTSD.DSPF:74) (trailer — message line).

This is the program's main/home screen. It lists customers with columns for Customer Reference (`XWG4TX`), Customer code (`XWBCCD`), Credit Limit (`YWGIVA`), and Last Sale date (`YWARDT`). Each row provides Change Customer, Delete Customer (with confirmation), Display Customer, Customer Detail Maintenance, and Work with Orders buttons for that customer (the underlying option codes and the inert Transaction History option are documented in Data Value Mappings and Field Constraints). A Search field (`LOCATE`) lets the user type a customer code to filter the list to matching customers — exact match first, then other customers whose code starts with the typed text. A pagination feature lets the user load additional customer rows when more remain past the current page.

Users navigate here initially from `CUSTMENU`. From here: the Change Customer, Delete Customer, and Display Customer buttons open the Customer Maintenance Screen in Change/Delete/Display mode respectively for that row's customer; the Customer Detail Maintenance button calls the separate program `CUSTMNT1` (passing the customer code) instead of this program's own maintenance screen; the Work with Orders button calls `WWCONHDR` for that customer. Clicking the Add button opens the Customer Maintenance Screen in Add mode. Clicking the Exit or Cancel button ends the program. Any change made while on a maintenance screen causes this list to be fully reloaded and repositioned to the top row on return (except Change/Delete/Display, which restore the cursor to the originating row).

### Customer Maintenance Screen (Add / Change / Delete / Display)

**Type:** maintain. **Category:** standalone — this is normal list-to-detail navigation from the Customer List Screen's Change Customer, Delete Customer, and Display Customer buttons and the Add button; it edits/views exactly the one customer record it was given and never itself presents a list to choose among, per the maintain classification.

**Record formats used:** [`ZZFT01`](WCUSTSD.DSPF:88) (the single data-entry/view format shared by all four modes).

One screen format serves four modes, distinguished by the caption field `ACTDSP` (`ADDITION`, `  UPDATE`, `  DELETE`, ` DISPLAY`) and by which fields are editable versus protected (editability per field/mode is documented in the Field Constraints section of [`summary_part3.md`](summary_part3.md) — not restated here). It shows the full set of customer attributes: code, name, statement/related account, tax registration, bank/bank A/C, forex, customer group, rep (salesperson), distributor, terms, credit limit, settlement discount, interest, credit guarantee, back-order flag, language, date loaded, change-date, and last-sale date, plus looked-up description fields (`PNAME` for rep, `DNAME` for distributor, `ZWKHTX` for customer group) shown alongside their codes.

In Add and Change modes the data fields are editable; the user fills in or amends values and clicks the Save button, which triggers field validation (invalid/missing values re-display the screen with an error message and the offending field shown in reverse image); once validation passes, a confirmation screen is shown before the write/update is committed. Delete and Display modes show all fields protected (view-only); Delete additionally shows a confirmation screen before removing the record, while Display has no confirmation and no database effect — it is purely read-only.

Available actions: the Exit button and Cancel button abandon the current action and return to the Customer List Screen without saving. The Prompt button — only active in Add/Change — opens a lookup pop-up relevant to whichever field the cursor is on: `SLMENSEL` for the Rep field, `CUSGRSEL` for the Customer Group field, `DISTSSEL` for the Distributor field, or `CALENDAR` for any of the three date fields (Date Loaded, Chg-Date, Last Sale); selecting a value in the pop-up returns it to the corresponding field on this screen. The Orders button is active in all four modes and calls `WWCONHDR` for the current customer without leaving this screen. The Transaction History action is shown as inert — clicking it has no effect (see Error Handling / dead-feature notes).

### Confirmation Dialog

**Type:** confirmation. **Category:** standalone (it is not reached on its own — it is always shown as the final step of the Add/Change/Delete flow on the Customer Maintenance Screen, but it does not fit the lookup/drilldown pattern since it is not invoked by a separate caller with an incoming key — it is simply the next step in the same program's own workflow).

**Record formats used:** [`ZZCNF1`](WCUSTSD.DSPF:221).

Shown after the user's entered Add/Change data passes validation, or when Delete is requested, this is a read-only recap of all the customer's field values (all fields output-only on this format — no editing occurs here) with the caption "CONFIRMATION" in reverse image and a Confirm button. Clicking Confirm proceeds with the actual database write/update/delete. Clicking the Exit or Cancel button cancels the entire action in one step — no database change is made, and control returns directly to the Customer List Screen without redisplaying the Customer Maintenance Screen again. There is no Prompt/Orders/Transaction History handling on this format — it only recognizes Confirm versus Exit/Cancel.

## Error Handling

- `OEM0002` — *Customer code is blank.* Caused when the user leaves the Customer No. field (`XWBCCD`) blank while adding or changing a customer. Resolution: the user must enter a non-blank customer code; the maintenance screen re-displays with this message until corrected.
- `Y2U0003` — *Duplicate customer code on Add.* Caused when the customer code entered on Add already exists in [`CUSTS.PF`](CUSTS.PF:1) (checked via `SETLL`). Resolution: the user must enter a different, not-yet-used customer code.
- `OEM0012` — *Customer Name is blank.* Caused when the Customer Name field (`XWG4TX`) is left blank on Add or Change. Resolution: the user must enter a name.
- `OES0374` — *Customer Group code not found.* Caused when the entered Customer Group code (`XWBNCD`) does not exist in [`CUSGRP.PF`](CUSGRP.PF:1). Resolution: the user must enter a valid existing Customer Group code, optionally using the F4 prompt (`CUSGRSEL`) to select one.
- `OEM0023` — *Salesperson code not found.* Caused when the entered Rep/Salesperson code (`PERSON`) does not exist in [`SLMEN.PF`](SLMEN.PF:1). Resolution: the user must enter a valid existing salesperson code, optionally using the F4 prompt (`SLMENSEL`).
- `OEM0018` — *Distributor code not found.* Caused when the entered Distributor code (`DSDCDE`) does not exist in [`DISTS.PF`](DISTS.PF:1). Resolution: the user must enter a valid existing distributor code, optionally using the F4 prompt (`DISTSSEL`).
- `OES0115` — *Customer record not found.* Raised in `GETREC` ([`WWCUSTS.RPGLE:573`](WWCUSTS.RPGLE:573)) when the keyed `CHAIN(N)` for Change/Delete/Display fails to find the customer — e.g. the row was deleted by another job between the list being displayed and the option being selected. Resolution: the user returns to the list (which is reloaded on any change) and retries against current data.
- `Y3U9999` — *Record locked by another job.* Raised in `GETREC` when the `CHAIN` fails with file-status `FILESTS = 1218` (IBM i's "record currently locked by another job" status). Resolution: the user must wait for the other job to release the lock and retry.
- `OEM0004` — *Generic file error.* Raised in `GETREC` when the `CHAIN` fails with any file-status value other than `1218`. Resolution: this indicates an unexpected file condition; the user should retry, and if persistent, the issue should be investigated at the file/system level (not resolvable from the screen alone).
- `Y2U0004` — *Add (WRITE) failed.* Raised in `ADDREC` ([`WWCUSTS.RPGLE:278`](WWCUSTS.RPGLE:278)) when `WRITE CUSTSR` fails after validation already passed — e.g. a duplicate key added concurrently by another job in the window between validation and the write. Resolution: the user is shown the error and the Add screen re-displays for them to retry or change the key.
- `Y2U0007` — *Update failed.* Raised in `CHGREC` ([`WWCUSTS.RPGLE:361`](WWCUSTS.RPGLE:361)) when `UPDATE CUSTSR` fails. Resolution: the user is shown the error and the Change screen re-displays for them to retry.

**Unmonitored / silently-absorbed failure paths** (no message is ever shown for these — the program's own logic treats them as if nothing went wrong):

- In `DELREC` ([`WWCUSTS.RPGLE:506`](WWCUSTS.RPGLE:506)), `DELETE(E) CUSTSR` uses the `(E)` error extender to suppress a program exception on failure, but the program never checks `%error()` afterward. If the delete operation itself fails (e.g. an I/O error at the moment of deletion), the failure is silently absorbed: no error message is shown, and the subroutine proceeds to `LEAVE` exactly as it would on success, returning the user to the list believing the customer was deleted when it may not have been.
- In `CHGREC`/`DELREC`, the record is re-fetched immediately before commit via `xwbccd CHAIN(E) custsr` ([`WWCUSTS.RPGLE:423`](WWCUSTS.RPGLE:423), [`WWCUSTS.RPGLE:504`](WWCUSTS.RPGLE:504)). The `(E)` extender is used so a genuine I/O error on this chain does not abort the program, but the subsequent logic only tests `%found(custs)` — it cannot distinguish "record not found because it was deleted" from "record not found because the chain failed for some other I/O reason." Either case takes the same `UNLOCK`-and-`LEAVE` path with no error message shown to the user, so a true I/O error at this point is indistinguishable on screen from a harmless "already deleted by someone else."
- No `CALL` statement in this program (`XBCCLMSG`, `RTNMSGTEXT`, `CUSTMNT1`, `WWCONHDR`, `SLMENSEL`, `CUSGRSEL`, `DISTSSEL`, `CALENDAR`) carries any result indicator or error monitoring. If any called program fails to run, is not found, or sends an unhandled escape message, that failure propagates up the IBM i call stack by default (standard *ESCAPE message behavior) — it would surface as an unhandled exception/job-log entry and could end `WWCUSTS` itself abnormally, rather than being caught and reported through this program's own `ZMSAGE`/message-subfile mechanism.
- The workstation file operations (`EXFMT`/`WRITE`/`READC` against [`WCUSTSD.DSPF`](WCUSTSD.DSPF:1)) carry no explicit error monitoring beyond the specific op-code result indicators already described (e.g. indicator `99` wired to some writes). A device-level failure (e.g. the display device dropping) on an unmonitored operation would similarly result in an unhandled program exception ending the job, since there is no `INFSR`/general device-error handling coded anywhere in this program.