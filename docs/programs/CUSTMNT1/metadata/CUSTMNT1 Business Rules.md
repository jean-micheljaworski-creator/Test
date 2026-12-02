## Program Overview

### Purpose and business context

[`CUSTMNT1.RPGLE`](CUSTMNT1.RPGLE:1) implements the **Customer Detail Maintenance** screen. Its job is to let an operator view and update a single customer record on the `CUSTS` file through a two-panel ("flat") data-entry screen. It is not a list/browse program — it works on exactly one customer at a time, identified by a customer code passed in as a parameter.

The program is called by **Work with Customers (`WWCUSTS`)**, which presumably lets the user select a customer from a list and then invokes this program to view/maintain that customer's details. `CUSTMNT1` itself calls out to several other selection/lookup programs to resolve codes to descriptions and to let the user pick values via prompt windows.

### Invocation

The program has a single entry parameter, defined on the `*ENTRY` parameter list at [`CUSTMNT1.RPGLE:41-42`](CUSTMNT1.RPGLE:41):

- `KWBCCD` — 11-character customer code. This is the key of the customer record to maintain. It is moved into the working field `SWBCCD` at [`CUSTMNT1.RPGLE:46`](CUSTMNT1.RPGLE:46) and used throughout to identify the record.

There is no return value; the program sets `*INLR` on and returns ([`CUSTMNT1.RPGLE:60-61`](CUSTMNT1.RPGLE:60)).

### Major processing steps (in order)

1. **Initialize.** Indicator `*IN82` is turned on (message-subfile/error-display initialization flag), and the passed-in customer code `KWBCCD` is copied into the working field `SWBCCD` ([`CUSTMNT1.RPGLE:44-46`](CUSTMNT1.RPGLE:44)).
2. **Retrieve the customer record** by calling subroutine `GETREC` ([`CUSTMNT1.RPGLE:47`](CUSTMNT1.RPGLE:47), subroutine at [`CUSTMNT1.RPGLE:207`](CUSTMNT1.RPGLE:207)). This reads the `CUSTS` record for `SWBCCD` and copies every database field (`X`-prefixed field names from the `CUSTSR` record format) into corresponding screen working fields (`S`-prefixed names), then calls `ZGETNAMES` to resolve the customer's group, salesperson and distributor codes into their descriptions.
3. **Display and validate screen 1** via subroutine `SCR1` ([`CUSTMNT1.RPGLE:55`](CUSTMNT1.RPGLE:55), subroutine at [`CUSTMNT1.RPGLE:65`](CUSTMNT1.RPGLE:65)):
   - Repeatedly `EXFMT` format `ZZFT01` until there are no validation errors (`*IN99` off) or the user clicks the Exit button (`*IN03`).
   - If the user clicks the Prompt button (`*IN04`), subroutine `SRPROM` is run to open a prompt/selection window for the field the cursor is on, and the loop is forced to redisplay (`*IN99` is set on unconditionally after a prompt, regardless of which field was prompted).
   - Otherwise subroutine `VALID1` validates the screen-1 fields (customer code, customer name, customer group, salesperson, distributor).
4. **If the user did not click the Exit button or the Cancel button on screen 1** (`*IN03`=0 AND `*IN12`=0, tested at [`CUSTMNT1.RPGLE:56-57`](CUSTMNT1.RPGLE:56)), **display and validate screen 2** via subroutine `SCR2` ([`CUSTMNT1.RPGLE:58`](CUSTMNT1.RPGLE:58), subroutine at [`CUSTMNT1.RPGLE:80`](CUSTMNT1.RPGLE:80)):
   - Repeatedly `EXFMT` format `ZZFT02` until there are no validation errors (`*IN99` off) or the user clicks the Exit button.
   - Clicking the Prompt button on this screen likewise triggers `SRPROM` and forces a redisplay.
   - Otherwise subroutine `VALID2` validates the screen-2 fields (balance vs. credit limit, linked prospect/customer number).
   - After the display loop ends, if the user did **not** click the Exit button (`*IN03`<>1), subroutine `UPDREC` is run to write the changes back to `CUSTS` ([`CUSTMNT1.RPGLE:93-96`](CUSTMNT1.RPGLE:93)). Note: only `*IN03` (the Exit button) is tested here to decide whether to update; whether the Cancel button is wired to any action on format `ZZFT02` in the display file, and whether it would also skip the update, **cannot be determined from provided code** because the display file DDS source (`CUSTMNT1FMCF`) was not included in the provided files.
5. **End of program.** `*INLR` is set on and the program returns ([`CUSTMNT1.RPGLE:60-61`](CUSTMNT1.RPGLE:60)).

If the user clicks the Exit button on screen 1, `SCR2` is skipped entirely and the program ends without any update — screen-1-only exit discards any screen-1 changes (nothing is written since `UPDREC` is only reachable from inside the screen-2 path).

### Files, data sources, and access

| File | Type | Access mode | Key fields | Notes |
|---|---|---|---|---|
| `CUSTMNT1FMCF` | Workstation display file (externally described) | Read/write (interactive, `EXFMT`) | n/a | Declared at [`CUSTMNT1.RPGLE:5`](CUSTMNT1.RPGLE:5). Two record formats are used: `ZZFT01` (screen 1) and `ZZFT02` (screen 2). **The DDS source for this file was not provided**, so exact screen layout, field attributes, and which actions (buttons) are active on each format cannot be fully verified from source alone; behavior is inferred from the indicators tested in the RPG (`*IN03`=Exit button, `*IN04`=Prompt button, `*IN12`=Cancel button, `*IN31`-`*IN37`=field-level error indicators, `*IN99`=general error/redisplay flag, `*IN82`=message-subfile init). |
| [`CUSTS.PF`](CUSTS.PF:1) | Physical file, record format `CUSTSR` | Update, Add, keyed (`UF A E K DISK`, [`CUSTMNT1.RPGLE:6`](CUSTMNT1.RPGLE:6)) | `XWBCCD` (customer code) | The core customer master file being maintained. Read without lock in `GETREC` via `CHAIN(N)` ([`CUSTMNT1.RPGLE:211`](CUSTMNT1.RPGLE:211)), re-read with lock and updated in `UPDREC` via `CHAIN`/`UPDATE` ([`CUSTMNT1.RPGLE:264-307`](CUSTMNT1.RPGLE:264)). |
| [`SLMEN.PF`](SLMEN.PF:1) | Physical file, record format `RSLMEN` | Input only, keyed (`IF E K DISK`, [`CUSTMNT1.RPGLE:7`](CUSTMNT1.RPGLE:7)) | `PERSON` (salesperson code) | Validated by `CHAIN` in `VALID1` ([`CUSTMNT1.RPGLE:145`](CUSTMNT1.RPGLE:145)) to confirm the salesperson code exists; re-chained with `CHAIN(E)` in `ZGETNAMES` ([`CUSTMNT1.RPGLE:378`](CUSTMNT1.RPGLE:378)) to fetch the salesperson's name (`PNAME`) for display. |
| [`CUSFL3.LF`](CUSFL3.LF:1) | Logical file over [`CUSF.PF`](CUSF.PF:1), record format `RCUSF`, unique key | Input only, keyed (`IF E K DISK`, [`CUSTMNT1.RPGLE:8`](CUSTMNT1.RPGLE:8)) | `CUSNO` (prospect/customer number) | Validated by `CHAIN` in `VALID2` ([`CUSTMNT1.RPGLE:195`](CUSTMNT1.RPGLE:195)) to confirm the linked prospect/customer number `XUSNO` exists in `CUSF`. The I-spec at [`CUSTMNT1.RPGLE:34-35`](CUSTMNT1.RPGLE:34) renames the `DSDCDE` field coming from this record format to `XSDCDE` to avoid a name collision with `CUSTS`'s own `DSDCDE` field; `XSDCDE` is not referenced anywhere else in the program and appears to be dead/unused. |
| [`CUSGRP.PF`](CUSGRP.PF:1) | Physical file, record format `CUSGRPR`, unique key | Input only, keyed (`IF E K DISK`, [`CUSTMNT1.RPGLE:9`](CUSTMNT1.RPGLE:9)) | `XWBNCD` (customer group code) | Existence of a non-blank group code is checked with `SETLL`/`READE` in `VALID1` ([`CUSTMNT1.RPGLE:132-143`](CUSTMNT1.RPGLE:132)); description field `XWKHTX` is fetched into `SWKHTX` both there and via `CHAIN(E)` in `ZGETNAMES` ([`CUSTMNT1.RPGLE:376-377`](CUSTMNT1.RPGLE:376)). |
| [`DISTS.PF`](DISTS.PF:1) | Physical file, record format `RPRODS` | Input only, keyed (`IF E K DISK`, [`CUSTMNT1.RPGLE:10`](CUSTMNT1.RPGLE:10)) | `DSDCDE` (distributor code) | Validated by `CHAIN` in `VALID1` ([`CUSTMNT1.RPGLE:154`](CUSTMNT1.RPGLE:154)) to confirm the distributor code exists; re-chained with `CHAIN(E)` in `ZGETNAMES` ([`CUSTMNT1.RPGLE:379`](CUSTMNT1.RPGLE:379)) to fetch the distributor's name (`DNAME`) for display. |
| [`CONHDRL1.LF`](CONHDRL1.LF:1) | Logical file over [`CONHDR.PF`](CONHDR.PF:1), record format `CONHDRR` | Declared only (`IF E K DISK`, [`CUSTMNT1.RPGLE:11`](CUSTMNT1.RPGLE:11)) | `XWBCCD`, `XWORDN` | **Declared in the F-specs but never read, chained, or otherwise referenced anywhere in the program's calculation logic.** It is effectively unused/dead in this program despite being mentioned in the program description as a data source. |
| [`TRNHSTL3.LF`](TRNHSTL3.LF:1) | Logical file over [`TRNHST.PF`](TRNHST.PF:1), record format `TRNHSTR` | Declared only (`IF E K DISK`, [`CUSTMNT1.RPGLE:12`](CUSTMNT1.RPGLE:12)) | `XWBCCD`, `XWE4NB`, `XWRICD` | **Declared in the F-specs but never read, chained, or otherwise referenced anywhere in the program's calculation logic.** It is effectively unused/dead in this program despite being mentioned in the program description as a data source. |

### Other programs called

| Program | How it's called | Parameters passed | Purpose |
|---|---|---|---|
| `RTNMSGTEXT` (constant `RTNMTX`, [`CUSTMNT1.RPGLE:18`](CUSTMNT1.RPGLE:18)) | `CALL` — invoked repeatedly, once per validation failure, from `VALID1`/`VALID2` (e.g. [`CUSTMNT1.RPGLE:116-119`](CUSTMNT1.RPGLE:116)) | Input: `MSGID` (7-char message identifier, e.g. `'OEM0002'`, `'OEM0012'`, `'OES0374'`, `'OEM0023'`, `'OEM0018'`, `'OES0373'`, `'CNP0008'`, `'CNP0002'`). Output: `ERRMSG` (132-char message text). | Resolves a message ID into its display text; the resulting `ERRMSG` is moved into `ZMSAGE` for display on the error line of the screen. |
| `SLMENSEL` | `CALL`, from `SRPROM` when cursor field is `'SPERSON'` ([`CUSTMNT1.RPGLE:317-319`](CUSTMNT1.RPGLE:317)) | In/out: `SPERSON` (salesperson code), `PNAME` (salesperson name) | Lets the user pick a salesperson from a selection list (Prompt action on the salesperson field). |
| `CUSFSEL` | `CALL`, from `SRPROM` when cursor field is `'XUSNO'` ([`CUSTMNT1.RPGLE:320-325`](CUSTMNT1.RPGLE:320)) | Input: `*ZEROS`. Output: `CUSPRM` (5,0 numeric). If `CUSPRM` comes back non-zero it is moved into `XUSNO`. | "Work with Items"/customer selection — lets the user pick a prospect/customer number to link to this customer record. |
| `CUSGRSEL` | `CALL`, from `SRPROM` when cursor field is `'SWBNCD'` ([`CUSTMNT1.RPGLE:326-329`](CUSTMNT1.RPGLE:326)) | In/out: `SWBNCD` (customer group code), `SWKHTX` (group description) | Customer Group Selection — lets the user pick a customer group code. |
| `DISTSSEL` | `CALL`, from `SRPROM` when cursor field is `'SDSDCDE'` ([`CUSTMNT1.RPGLE:330-333`](CUSTMNT1.RPGLE:330)) | In/out: `SDSDCDE` (distributor code), `DNAME` (distributor name) | Distributor Selection — lets the user pick a distributor code. |
| `CALENDAR` | `CALL`, from `SRPROM`, once for each of five date fields: `'SWBPD0'` ([`CUSTMNT1.RPGLE:334-340`](CUSTMNT1.RPGLE:334)), `'SWBAD0'` ([`CUSTMNT1.RPGLE:341-347`](CUSTMNT1.RPGLE:341)), `'SWARDT'` ([`CUSTMNT1.RPGLE:348-354`](CUSTMNT1.RPGLE:348)), `'SWASDT'` ([`CUSTMNT1.RPGLE:355-361`](CUSTMNT1.RPGLE:355)), `'SWBQDT'` ([`CUSTMNT1.RPGLE:362-368`](CUSTMNT1.RPGLE:362)) | In/out: the date field itself, plus `sline`/`spost` (2P0 screen row/column used to position the popup — `sline`=15 in all five cases; `spost`=40 for `SWBPD0`, `spost`=22 for the other four) | Opens a calendar/date-picker popup positioned at the given screen row/column so the user can select a date visually. |

`CUSTMNT1` is itself invoked by **Work with Customers (`WWCUSTS`)**, per the program description, though `WWCUSTS`'s own source was not provided and its internal logic cannot be determined from the given files.

### Key internal data mapping pattern

The program consistently uses two parallel sets of field names:
- **`X`-prefixed fields** are the physical/external record format fields of `CUSTSR` (the `CUSTS` database record).
- **`S`-prefixed fields** are the corresponding screen working fields displayed/edited on `ZZFT01`/`ZZFT02`.

`GETREC` copies every `X` field into its `S` counterpart (database → screen) after reading `CUSTS`; `UPDREC` copies every `S` field back into its `X` counterpart (screen → database) before issuing `UPDATE`. The field-by-field correspondence is 1:1 by name suffix (e.g. `XWBCCD`↔`SWBCCD`, `XWG4TX`↔`SWG4TX`, `XWGIVA`↔`SWGIVA`, etc.) — see [`CUSTMNT1.RPGLE:213-259`](CUSTMNT1.RPGLE:213) (load) and [`CUSTMNT1.RPGLE:263-309`](CUSTMNT1.RPGLE:263) (save). Two exceptions to the simple `X`/`S` pairing are: the salesperson code, which maps `PERSON` (database) ↔ `SPERSON` (screen); and the distributor code, which maps `DSDCDE` (database) ↔ `SDSDCDE` (screen). The prospect/customer link maps `CUSNO` (database) ↔ `XUSNO` (working field also used for `CUSFL3` validation and the `CUSFSEL` prompt).

One line in `GETREC`, `eval ZMSAGE=ZMSAGE` ([`CUSTMNT1.RPGLE:236`](CUSTMNT1.RPGLE:236)), assigns a field to itself and has no effect — this appears to be dead/leftover code.


## How It Works

### Program start and record retrieval

When [`CUSTMNT1.RPGLE`](CUSTMNT1.RPGLE:1) is called, it receives one parameter, `KWBCCD` (the 11-character customer code to maintain). Processing proceeds as follows:

- **Message-area init:** `*IN82` is turned on ([`CUSTMNT1.RPGLE:44`](CUSTMNT1.RPGLE:44)). This appears to feed a shared message/error-display mechanism; its exact effect cannot be determined from the provided source because the display file DDS (`CUSTMNT1FMCF`) was not supplied.
- **Working key set:** `SWBCCD = KWBCCD` ([`CUSTMNT1.RPGLE:46`](CUSTMNT1.RPGLE:46)). `SWBCCD` (the screen's customer-code field) is the working copy of the key used for the rest of the program.
- **Record read — `GETREC`** ([`CUSTMNT1.RPGLE:47`](CUSTMNT1.RPGLE:47), subroutine at [`CUSTMNT1.RPGLE:207-261`](CUSTMNT1.RPGLE:207)):
  - `SWBCCD CHAIN(N) CUSTSR` with combined resulting indicators `9966` ([`CUSTMNT1.RPGLE:211`](CUSTMNT1.RPGLE:211)) reads `CUSTS` **without locking** the record (`(N)` extender), using indicator `99` as the standard "record not found" flag and indicator `66` as the "record locked by another job" flag.
  - **Unconditional field copy — no "found" check:** every `X`-prefixed `CUSTSR` field is copied into its `S`-prefixed screen counterpart with a plain `EVAL` ([`CUSTMNT1.RPGLE:214-258`](CUSTMNT1.RPGLE:214)), with no `IF %FOUND(CUSTS)` guard around it (contrast with `UPDREC`, which *does* guard its field copy with `%FOUND`). **Consequence:** if `KWBCCD` does not match any existing `CUSTS` record, the chain fails, the `X`-fields retain their program-default blank/zero values (since this is the first I/O against `CUSTS` in this invocation), and those blanks/zeros get copied into the `S`-fields — including `SWBCCD` itself (`eval SWBCCD=XWBCCD`, [`CUSTMNT1.RPGLE:214`](CUSTMNT1.RPGLE:214)). This means **the originally-passed `KWBCCD` value is overwritten with blanks** and screen 1 opens showing an empty customer-code field rather than the code the caller asked for, with no error or message shown to the user at this point.
  - `SPERSON = PERSON`, `SDSDCDE = DSDCDE`, and `xusno = cusno` perform the salesperson, distributor, and linked-prospect-number copies, which use different names on screen vs. file ([`CUSTMNT1.RPGLE:223,225,238`](CUSTMNT1.RPGLE:223)).
  - **Shared `CUSNO` field caveat:** `CUSTS` and `CUSF` (accessed via `CUSFL3`) both declare an externally-described field named `CUSNO`, identically typed (5,0), with no rename applied (unlike `DSDCDE`, which *is* renamed to `XSDCDE` for the `CUSF` record format at [`CUSTMNT1.RPGLE:34-35`](CUSTMNT1.RPGLE:34)). Because both files are read in the same program without a rename, the RPG compiler binds them to the **same single global storage location**. The program manages this by explicitly copying `CUSNO → XUSNO` right after reading `CUSTS` ([`CUSTMNT1.RPGLE:238`](CUSTMNT1.RPGLE:238)) and `XUSNO → CUSNO` right before the final `UPDATE` ([`CUSTMNT1.RPGLE:306`](CUSTMNT1.RPGLE:306)), so the shared field is kept in sync deliberately — but any future change to the program must preserve this ordering or data will cross-contaminate between the two files' idea of "customer/prospect number."
  - A leftover no-op line, `eval ZMSAGE=ZMSAGE` ([`CUSTMNT1.RPGLE:236`](CUSTMNT1.RPGLE:236)), assigns a field to itself and has no effect (dead code).
  - `EXSR ZGETNAMES` ([`CUSTMNT1.RPGLE:259`](CUSTMNT1.RPGLE:259), subroutine at [`CUSTMNT1.RPGLE:372-380`](CUSTMNT1.RPGLE:372)) resolves descriptive text for the three coded fields just loaded:
    - `SWBNCD CHAIN(E) CUSGRP` then `MOVEL XWKHTX SWKHTX` — fetches the customer-group description into `SWKHTX` ([`CUSTMNT1.RPGLE:376-377`](CUSTMNT1.RPGLE:376)). `CHAIN(E)` suppresses any not-found exception; if the group code is not found, `SWKHTX` retains whatever value was previously in the `CUSGRP` record buffer (stale/undefined on a fresh call), since no error is raised and no fallback blanking occurs.
    - `SPERSON CHAIN(E) SLMEN` — on success, the salesperson's name is automatically available in the global `PNAME` field (the `RSLMEN` record format field), because no rename is used ([`CUSTMNT1.RPGLE:378`](CUSTMNT1.RPGLE:378)).
    - `SDSDCDE CHAIN(E) DISTS` — on success, the distributor's name is automatically available in the global `DNAME` field, for the same reason ([`CUSTMNT1.RPGLE:379`](CUSTMNT1.RPGLE:379)).
- The constant `INIDAT` (`'0001-01-01'`, [`CUSTMNT1.RPGLE:19`](CUSTMNT1.RPGLE:19)) is declared but never referenced anywhere in the program — dead/vestigial.

### Screen 1 (`ZZFT01`) — identification panel

Controlled by subroutine `SCR1` ([`CUSTMNT1.RPGLE:65-78`](CUSTMNT1.RPGLE:65)):

- **Display/edit loop:** `DOU (*IN99 = '0' OR *IN03 = '1')` — the loop body always runs at least once, then repeats as long as there is an outstanding validation error (`*IN99` on) **and** the user has not clicked the Exit button (`*IN03` off); it stops as soon as either there is no error or the Exit button was clicked ([`CUSTMNT1.RPGLE:67-68`](CUSTMNT1.RPGLE:67)).
- Each pass: `EXFMT ZZFT01` displays the record (or redisplays with error messages/field indicators from the previous pass) and waits for input.
- **Prompt button branch:** if `*IN04 = '1'`, subroutine `SRPROM` is run (see "Field prompting" below) and `*IN99` is then forced on unconditionally ([`CUSTMNT1.RPGLE:71-73`](CUSTMNT1.RPGLE:71)), guaranteeing the loop redisplays screen 1 after any prompt, regardless of what was picked.
- **Otherwise (Enter, the Exit button, the Cancel button, or any action other than Prompt):** subroutine `VALID1` is run ([`CUSTMNT1.RPGLE:75`](CUSTMNT1.RPGLE:75)). **Notably, this includes clicking the Exit or Cancel button** — the ELSE branch is not conditioned on "no exit action taken," so full field validation (including database chains against `CUSGRP`, `SLMEN`, `DISTS`) runs even when the user is exiting. Because `*IN03 = '1'` alone already satisfies the loop's OR-exit condition, this extra validation work has no effect on program flow when exiting, but it does perform the chains and may call `RTNMSGTEXT` needlessly.

#### `VALID1` validation rules ([`CUSTMNT1.RPGLE:100-164`](CUSTMNT1.RPGLE:100))

At entry, `*IN99`, `*IN31`–`*IN35` are reset off and `errmsg` is blanked ([`CUSTMNT1.RPGLE:104-110`](CUSTMNT1.RPGLE:104)). Each rule below runs **unconditionally and independently** (not an if/elseif chain), so more than one can fire in the same pass:

- **Customer code required:** if `SWBCCD = *BLANKS`, set `*IN99` on, `*IN31` on, call `RTNMSGTEXT` with `MSGID = 'OEM0002'` into `ERRMSG` ([`CUSTMNT1.RPGLE:113-120`](CUSTMNT1.RPGLE:113)).
- **Customer name required:** if `SWG4TX = *BLANKS`, set `*IN99` on, `*IN32` on, call `RTNMSGTEXT` with `MSGID = 'OEM0012'` ([`CUSTMNT1.RPGLE:123-130`](CUSTMNT1.RPGLE:123)).
- **Customer group existence check:** `SETLL CUSGRP` then `READE CUSGRP` keyed on `SWBNCD` ([`CUSTMNT1.RPGLE:132-133`](CUSTMNT1.RPGLE:132)). `IF %EOF AND SWBNCD <> *BLANKS` (both conditions required): set `*IN33` on, call `RTNMSGTEXT` with `MSGID = 'OES0374'` ([`CUSTMNT1.RPGLE:134-140`](CUSTMNT1.RPGLE:134)). **Else** (group found, or group code left blank): `MOVEL XWKHTX SWKHTX` copies the group description into the screen field ([`CUSTMNT1.RPGLE:142`](CUSTMNT1.RPGLE:142)) — if the code was blank and no record was read, `SWKHTX` is set from whatever stale value is in the `XWKHTX` buffer rather than being cleared.
- **Salesperson existence check:** `SPERSON CHAIN SLMEN` with resulting indicator `99` ([`CUSTMNT1.RPGLE:145`](CUSTMNT1.RPGLE:145)) — this CHAIN **unconditionally overwrites `*IN99`** with its own found/not-found result. If not found, `IF *IN99 = '1'`: set `*IN34` on, call `RTNMSGTEXT` with `MSGID = 'OEM0023'` ([`CUSTMNT1.RPGLE:146-152`](CUSTMNT1.RPGLE:146)).
- **Distributor existence check:** `SDSDCDE CHAIN DISTS` with resulting indicator `99` ([`CUSTMNT1.RPGLE:154`](CUSTMNT1.RPGLE:154)) — this CHAIN **also unconditionally overwrites `*IN99`** with its own found/not-found result. If not found, `IF *IN99 = '1'`: set `*IN35` on, call `RTNMSGTEXT` with `MSGID = 'OEM0018'` ([`CUSTMNT1.RPGLE:155-161`](CUSTMNT1.RPGLE:155)).
- **Message display:** `MOVEL ERRMSG ZMSAGE` ([`CUSTMNT1.RPGLE:162`](CUSTMNT1.RPGLE:162)) runs once at the end, copying whatever `ERRMSG` currently holds (i.e. the text from the **last** `RTNMSGTEXT` call that executed) into the screen's message field.

**Important consequence of indicator reuse (`*IN99`):** the customer-code-blank and customer-name-blank checks set `*IN99` on via a direct `MOVE`, but the salesperson chain and then the distributor chain **each unconditionally re-run and overwrite `*IN99`** based solely on their own found/not-found outcome — whichever runs last (the distributor chain) determines the final value of `*IN99` for the whole subroutine. Concretely:
- The field-level indicators `*IN31`–`*IN35` remain set correctly for whichever individual checks failed (so the screen can still highlight the right fields, DDS permitting).
- But whether the `SCR1` loop treats the pass as "has an error" (and keeps redisplaying) depends **only on whether the distributor code was found in `DISTS`** — not on the blank-code, blank-name, or salesperson checks. For example, a blank customer name combined with a valid distributor code would leave `*IN99` off at the end of `VALID1`, letting the loop exit and the program proceed toward `SCR2`/`UPDREC` even though the name is blank and `*IN32` is on.
- Likewise, an invalid salesperson code followed by a **valid** distributor code would silently clear the salesperson error for flow-control purposes, potentially allowing an invalid `SPERSON` to be saved.
- Only the text of the **last-executed** `RTNMSGTEXT` call is shown in `ZMSAGE`; earlier error message text for other failed fields is generated but then overwritten and never displayed.
- This is very likely an unintended side effect of reusing indicator `99` as both the general "has error" flag and the CHAIN "not found" result indicator for two different CHAIN operations in the same subroutine, rather than deliberate business logic — but it is what the compiled behavior actually does, and should be reproduced or deliberately corrected (not silently "fixed" without sign-off) when modernizing.

### Field prompting — `SRPROM` (shared by both screens)

Triggered whenever `*IN04` (Prompt button) is on, from either `SCR1` or `SCR2` ([`CUSTMNT1.RPGLE:311-370`](CUSTMNT1.RPGLE:311)). The subroutine branches on `SFIELD` — presumably a display-file field identifying which input field the cursor was on (its exact source/mechanism cannot be determined without the DDS source for `CUSTMNT1FMCF`):

- **`'SPERSON'`:** `CALL 'SLMENSEL'` passing `SPERSON`/`PNAME` in/out — lets the user pick a salesperson ([`CUSTMNT1.RPGLE:316-319`](CUSTMNT1.RPGLE:316)).
- **`'XUSNO'`:** `CALL 'CUSFSEL'` passing `*ZEROS` into a new 5,0 field `CUSPRM` ([`CUSTMNT1.RPGLE:320-322`](CUSTMNT1.RPGLE:320)). `CUSPRM` is initialized to zero before the call. If `CUSFSEL` returns a non-zero `CUSPRM`, it is moved into `XUSNO` ([`CUSTMNT1.RPGLE:323-325`](CUSTMNT1.RPGLE:323)); if the user cancels the selection (result stays zero), `XUSNO` is left unchanged.
- **`'SWBNCD'`:** `CALL 'CUSGRSEL'` passing `SWBNCD`/`SWKHTX` in/out — lets the user pick a customer group ([`CUSTMNT1.RPGLE:326-329`](CUSTMNT1.RPGLE:326)).
- **`'SDSDCDE'`:** `CALL 'DISTSSEL'` passing `SDSDCDE`/`DNAME` in/out — lets the user pick a distributor ([`CUSTMNT1.RPGLE:330-333`](CUSTMNT1.RPGLE:330)).
- **Date fields — `'SWBPD0'`, `'SWBAD0'`, `'SWARDT'`, `'SWASDT'`, `'SWBQDT'`:** each calls `'CALENDAR'` passing the date field plus a screen row/column (`sline`/`spost`, both 2P0) used to position the popup window ([`CUSTMNT1.RPGLE:334-368`](CUSTMNT1.RPGLE:334)). `sline` is `15` in every case. `spost` is `40` for `SWBPD0` and `22` for the other four — implying `SWBPD0` sits in a different screen column than the other four date fields (exact screen layout cannot be confirmed without the DDS source).
- **Any other cursor field:** no case matches (`ENDSL` with no `OTHER`), so `SRPROM` does nothing — the calling screen subroutine still forces a redisplay (`*IN99 = *ON`) regardless.

### Screen 2 (`ZZFT02`) — balance / sales panel

Only reached if the user did **not** click the Exit button or the Cancel button on screen 1 (`*IN03 = '0' AND *IN12 = '0'`, tested at [`CUSTMNT1.RPGLE:56-57`](CUSTMNT1.RPGLE:56)). Controlled by subroutine `SCR2` ([`CUSTMNT1.RPGLE:80-98`](CUSTMNT1.RPGLE:80)):

- Same loop structure as `SCR1`: `DOU (*IN99 = '0' OR *IN03 = '1')`, `EXFMT ZZFT02` each pass ([`CUSTMNT1.RPGLE:82-84`](CUSTMNT1.RPGLE:82)).
- **Prompt button branch:** runs `SRPROM`, then forces `*IN99` on to redisplay ([`CUSTMNT1.RPGLE:86-88`](CUSTMNT1.RPGLE:86)).
- **Otherwise (including the Exit and Cancel buttons):** runs `VALID2` ([`CUSTMNT1.RPGLE:90`](CUSTMNT1.RPGLE:90)) — again, this means clicking the Exit button on screen 2 still executes `VALID2`'s database chain before the loop exits on the `*IN03 = '1'` condition.
- **After the loop:** `IF *IN03 <> '1'` (i.e. the user did not click the Exit button): `EXSR UPDREC` ([`CUSTMNT1.RPGLE:93-96`](CUSTMNT1.RPGLE:93)). **Only the Exit button indicator (`*IN03`) is checked here** — `*IN12` (the Cancel button) is never tested inside `SCR2` or in this post-loop check. If the display file enables the Cancel button as a valid action on `ZZFT02` (this cannot be confirmed without its DDS source), clicking the Cancel button on screen 2 would **not** skip the update the way it does on screen 1 for the step into `SCR2`: it would fall through to the `VALID2`-running ELSE branch like Enter does, and if validation ends with `*IN99` off, the loop would exit via the `*IN99 = '0'` condition and `UPDREC` would still run, saving the record — a behavior a developer would not expect from a "Cancel"-style action.

#### `VALID2` validation rules ([`CUSTMNT1.RPGLE:168-205`](CUSTMNT1.RPGLE:168))

Only `*IN99` is reset to off at entry ([`CUSTMNT1.RPGLE:172`](CUSTMNT1.RPGLE:172)) — **unlike `VALID1`, the field-level indicators `*IN36`/`*IN37` are not reset here**, so if either was turned on in a previous pass and the corresponding condition no longer applies, there is no code path in this subroutine that turns it back off.

- **Balance vs. credit limit:** `SDIFF (15,2) = SWGIVA (credit limit) − SWIDV0 (balance)` ([`CUSTMNT1.RPGLE:175`](CUSTMNT1.RPGLE:175)). `IF SDIFF < *ZERO` (balance exceeds credit limit): set `*IN99` on, `*IN36` on, call `RTNMSGTEXT` with `MSGID = 'OES0373'` ([`CUSTMNT1.RPGLE:176-183`](CUSTMNT1.RPGLE:176)). **`ERRMSG` is not copied to `ZMSAGE` in this block.**
- **Linked prospect/customer number required:** `IF XUSNO = *ZEROS`: set `*IN37` on, `*IN99` on, call `RTNMSGTEXT` with `MSGID = 'CNP0008'` ([`CUSTMNT1.RPGLE:186-193`](CUSTMNT1.RPGLE:186)). **`ERRMSG` is not copied to `ZMSAGE` in this block either.**
- **Linked prospect/customer existence check:** `XUSNO CHAIN CUSFL3` with resulting indicator `99` ([`CUSTMNT1.RPGLE:195`](CUSTMNT1.RPGLE:195)) — this CHAIN **unconditionally overwrites `*IN99`** with its own found/not-found result, regardless of what the two checks above just set. `IF *IN99 = '1'` (not found): set `*IN37` on, call `RTNMSGTEXT` with `MSGID = 'CNP0002'`, **and this is the only point in `VALID2` where `MOVEL ERRMSG ZMSAGE` actually runs** ([`CUSTMNT1.RPGLE:196-203`](CUSTMNT1.RPGLE:196)).

**Important consequence:** because the `XUSNO CHAIN CUSFL3` result is the last thing to touch `*IN99`, the final pass/fail state of the whole screen-2 validation loop is determined **solely by whether `XUSNO` is found in `CUSFL3`**:
- If the credit-limit balance check fails (`OES0373`) but `XUSNO` is a valid, existing prospect/customer number, the chain's successful "found" result resets `*IN99` back off, so the loop treats the pass as error-free and proceeds to `UPDREC` even though the balance exceeds the credit limit. The `*IN36` field indicator is still left on, but no message text is ever placed in `ZMSAGE` for this condition (since that only happens inside the `CUSFL3`-not-found block), so the operator may see no explanation at all.
- The "`XUSNO` cannot be zero" rule only has a lasting effect when it also causes the subsequent `CUSFL3` chain to fail (a zero key would not normally match a record), which is the typical case — so this rule and the existence check usually act together.
- As with `VALID1`, this is very likely an unintended consequence of reusing indicator `99` for both general error status and multiple CHAIN "not found" results in sequence, but it reflects actual current behavior and should be reproduced or explicitly corrected when modernizing.

### Saving the record — `UPDREC` ([`CUSTMNT1.RPGLE:263-309`](CUSTMNT1.RPGLE:263))

Runs only if the user did not click the Exit button on screen 2 (see above):

- `SWBCCD CHAIN CUSTSR` with resulting indicators `9966` ([`CUSTMNT1.RPGLE:264`](CUSTMNT1.RPGLE:264)) — this is a **locking** chain (no `(N)` extender), re-reading the same record to obtain an update lock. Indicator `66` (lock conflict) is set by this op if another job holds the lock, but **it is never tested anywhere afterward** — a lock conflict is not reported to the user or otherwise handled by this program; the only outcome checked is `%FOUND(CUSTS)`.
- `IF %FOUND(CUSTS)`: every `S`-prefixed screen field is copied back into its `X`-prefixed `CUSTSR` counterpart ([`CUSTMNT1.RPGLE:266-303`](CUSTMNT1.RPGLE:266)), `PERSON = SPERSON`, `DSDCDE = SDSDCDE`, `cusno = xusno` ([`CUSTMNT1.RPGLE:304-306`](CUSTMNT1.RPGLE:304)), then `UPDATE CUSTSR` with resulting indicator `99` is issued ([`CUSTMNT1.RPGLE:307`](CUSTMNT1.RPGLE:307)). This indicator is also never tested afterward, so an update failure produces no feedback to the operator.
- **If `%FOUND(CUSTS)` is false** (the record no longer exists — including the case where the customer code was never valid in the first place, see "Program start" above, or was deleted by another process between `GETREC` and `UPDREC`), the entire `ENDIF` block is skipped: **no update and no add occurs**, and the program ends normally with no error message. All data entered across both screens is silently discarded.
- **No `WRITE` operation exists anywhere in the program.** Although `CUSTS` is declared with add capability (`UF A E`, [`CUSTMNT1.RPGLE:6`](CUSTMNT1.RPGLE:6)), `UPDREC` only ever issues `UPDATE`, gated on the record already existing. Combined with the blank-key behavior described under "Program start," this means **`CUSTMNT1` can never create a new `CUSTS` record** — even if an operator is shown a blank screen (because the originally-requested customer code wasn't found), fills it in, and passes all validations, the final `UPDREC` chain on the (newly typed) code will also fail to find a match and the record will not be saved. A developer relying on the "obvious" happy path (fill in a blank form, press Enter twice, expect it to be created) would be surprised that nothing is persisted.

### Program end

After `SCR1` (if the Exit button or the Cancel button was clicked on screen 1) or after `SCR2`/`UPDREC` complete, the mainline sets `*INLR = '1'` and issues `RETURN` ([`CUSTMNT1.RPGLE:60-61`](CUSTMNT1.RPGLE:60)). There is no explicit "record saved" or "changes discarded" confirmation message shown to the operator in either case, based on the provided source.

### Fields never validated by this program

Only customer code, customer name, customer group, salesperson, and distributor (screen 1) and balance-vs-credit-limit and the linked prospect/customer number (screen 2) are checked. All other `CUSTS` fields handled by this program — statement account (`XWB2CD`), related account (`XWB3CD`), tax registration (`XWHITX`), bank transit/account (`XWE0NB`/`XWJUN0`), forex code (`XWDVCD`), terms (`XWBTCD`), settlement discount (`XWAOCD`), interest code (`XWBBCD`), credit-guarantee text (`XWG4T0`), backorder flag (`XWC7ST`), language (`XWDAST`), the five date fields, and all sales/aging amounts (`XWF0VA` through `XWGGVA`) — are copied screen-to-file by `UPDREC` with no validation at all. Whether any of these are actually protected/output-only on the `ZZFT02` display format (preventing operator entry) cannot be determined without the `CUSTMNT1FMCF` DDS source; if they are input-capable, this program would allow an operator to directly overwrite system-maintained sales history/aging figures with no checks.

### What cannot be determined from the provided source

- The DDS source for the workstation display file `CUSTMNT1FMCF` (formats `ZZFT01`/`ZZFT02`) was not provided, so exact screen layout, which actions (buttons) are active on each format, field attributes such as `DSPATR(MDT)`/`CHECK(AB)`/conditioning indicators, and field sizes for screen-only fields (e.g. `SFIELD`, `ZMSAGE`, `PNAME`, `DNAME` as declared on the display file) cannot be confirmed.
- The exact text returned by `RTNMSGTEXT` for message IDs `OEM0002`, `OEM0012`, `OES0374`, `OEM0023`, `OEM0018`, `OES0373`, `CNP0008`, `CNP0002` is not available (program `RTNMSGTEXT` source not provided); only the triggering condition for each is known from this program.
- `CONHDRL1.LF` and `TRNHSTL3.LF` (and their underlying physical files `CONHDR.PF`/`TRNHST.PF`) are declared in the F-specs but never referenced in any calculation logic in this program — they are effectively unused here despite being named as data sources in the program description.
- The internal logic of called programs `SLMENSEL`, `CUSFSEL`, `CUSGRSEL`, `DISTSSEL`, `CALENDAR`, and `RTNMSGTEXT` was not provided; only the parameters passed to/from them (as used by `CUSTMNT1`) are documented above.


## Data Value Mappings

> **Note on scope:** The display-file DDS source for `CUSTMNT1FMCF` (formats `ZZFT01`/`ZZFT02`) was not provided. Any coded values that the display file itself might define (e.g. value lists, `DSPATR` conditioning combinations, or field edit keywords) cannot be verified and are not included below. The mappings documented here come entirely from literals and conditional logic present in [`CUSTMNT1.RPGLE`](CUSTMNT1.RPGLE:1).

### Field: `MSGID`

`MSGID` is a 7-character working field set immediately before each call to `RTNMSGTEXT` ([`CUSTMNT1.RPGLE:18`](CUSTMNT1.RPGLE:18)). Each literal value identifies one specific validation failure:

- **`OEM0002`** — *Customer code is blank.*
  Set when `SWBCCD = *BLANKS` on screen 1 ([`CUSTMNT1.RPGLE:113-117`](CUSTMNT1.RPGLE:113)).
- **`OEM0012`** — *Customer name is blank.*
  Set when `SWG4TX = *BLANKS` on screen 1 ([`CUSTMNT1.RPGLE:123-127`](CUSTMNT1.RPGLE:123)).
- **`OES0374`** — *Customer group code was entered but does not exist in `CUSGRP`.*
  Set when `SWBNCD` is non-blank and the `SETLL`/`READE` against `CUSGRP` reaches end-of-file ([`CUSTMNT1.RPGLE:132-138`](CUSTMNT1.RPGLE:132)).
- **`OEM0023`** — *Salesperson code does not exist in `SLMEN`.*
  Set when `SPERSON CHAIN SLMEN` fails to find a match ([`CUSTMNT1.RPGLE:145-149`](CUSTMNT1.RPGLE:145)).
- **`OEM0018`** — *Distributor code does not exist in `DISTS`.*
  Set when `SDSDCDE CHAIN DISTS` fails to find a match ([`CUSTMNT1.RPGLE:154-158`](CUSTMNT1.RPGLE:154)).
- **`OES0373`** — *Customer's balance exceeds their credit limit.*
  Set when `SWGIVA (credit limit) − SWIDV0 (balance) < 0` on screen 2 ([`CUSTMNT1.RPGLE:175-180`](CUSTMNT1.RPGLE:175)).
- **`CNP0008`** — *Linked prospect/customer number (`XUSNO`) is zero.*
  Set when `XUSNO = *ZEROS` on screen 2 ([`CUSTMNT1.RPGLE:186-190`](CUSTMNT1.RPGLE:186)).
- **`CNP0002`** — *Linked prospect/customer number (`XUSNO`) does not exist in `CUSFL3`.*
  Set when `XUSNO CHAIN CUSFL3` fails to find a match ([`CUSTMNT1.RPGLE:195-199`](CUSTMNT1.RPGLE:195)).

### Field: `SFIELD`

`SFIELD` identifies which screen input field the cursor was positioned on when the Prompt button was clicked; it drives the `SELECT`/`WHENEQ` branching in subroutine `SRPROM` ([`CUSTMNT1.RPGLE:315-369`](CUSTMNT1.RPGLE:315)). Its exact population mechanism (presumably a display-file attribute tied to cursor location) cannot be determined without the DDS source, but the values the program reacts to are:

- **`SPERSON`** — *Cursor is on the salesperson field.*
  Triggers `CALL 'SLMENSEL'` to let the user pick a salesperson ([`CUSTMNT1.RPGLE:316-319`](CUSTMNT1.RPGLE:316)).
- **`XUSNO`** — *Cursor is on the linked prospect/customer number field.*
  Triggers `CALL 'CUSFSEL'` to let the user pick a prospect/customer ([`CUSTMNT1.RPGLE:320-325`](CUSTMNT1.RPGLE:320)).
- **`SWBNCD`** — *Cursor is on the customer group field.*
  Triggers `CALL 'CUSGRSEL'` to let the user pick a customer group ([`CUSTMNT1.RPGLE:326-329`](CUSTMNT1.RPGLE:326)).
- **`SDSDCDE`** — *Cursor is on the distributor field.*
  Triggers `CALL 'DISTSSEL'` to let the user pick a distributor ([`CUSTMNT1.RPGLE:330-333`](CUSTMNT1.RPGLE:330)).
- **`SWBPD0`** — *Cursor is on the "Date Loaded" field.*
  Triggers `CALL 'CALENDAR'` positioned at row 15, column 40 ([`CUSTMNT1.RPGLE:334-340`](CUSTMNT1.RPGLE:334)).
- **`SWBAD0`** — *Cursor is on the "Chg-Date" field.*
  Triggers `CALL 'CALENDAR'` positioned at row 15, column 22 ([`CUSTMNT1.RPGLE:341-347`](CUSTMNT1.RPGLE:341)).
- **`SWARDT`** — *Cursor is on the "Last Sale" date field.*
  Triggers `CALL 'CALENDAR'` positioned at row 15, column 22 ([`CUSTMNT1.RPGLE:348-354`](CUSTMNT1.RPGLE:348)).
- **`SWASDT`** — *Cursor is on the "Date Last Pay" field.*
  Triggers `CALL 'CALENDAR'` positioned at row 15, column 22 ([`CUSTMNT1.RPGLE:355-361`](CUSTMNT1.RPGLE:355)).
- **`SWBQDT`** — *Cursor is on the "Date Last Stmt" field.*
  Triggers `CALL 'CALENDAR'` positioned at row 15, column 22 ([`CUSTMNT1.RPGLE:362-368`](CUSTMNT1.RPGLE:362)).
- **Any other value** — *Cursor is on a field with no prompt support.*
  No case matches; `SRPROM` does nothing, but the calling screen subroutine still forces a redisplay ([`CUSTMNT1.RPGLE:369`](CUSTMNT1.RPGLE:369)).

### Field: `*IN03` (Exit button)

- **`'1'`** — *Operator clicked the Exit button.*
  Ends the current screen's display loop immediately ([`CUSTMNT1.RPGLE:67-68`](CUSTMNT1.RPGLE:67), [`CUSTMNT1.RPGLE:82-83`](CUSTMNT1.RPGLE:82)); when on at screen 1, `SCR2` is skipped entirely ([`CUSTMNT1.RPGLE:56-57`](CUSTMNT1.RPGLE:56)); when on at screen 2, `UPDREC` is skipped ([`CUSTMNT1.RPGLE:94`](CUSTMNT1.RPGLE:94)).
- **`'0'`** — *The Exit button was not clicked on this pass.*
  Normal validation/continue processing proceeds.

### Field: `*IN04` (Prompt button)

- **`'1'`** — *Operator clicked the Prompt button.*
  Runs `SRPROM` and then unconditionally forces `*IN99` on to force redisplay of the current screen ([`CUSTMNT1.RPGLE:71-73`](CUSTMNT1.RPGLE:71), [`CUSTMNT1.RPGLE:86-88`](CUSTMNT1.RPGLE:86)).
- **`'0'`** — *The Prompt button was not clicked.*
  The normal `VALID1`/`VALID2` validation branch runs instead.

### Field: `*IN12` (Cancel button)

- **`'1'`** — *Operator clicked the Cancel button on screen 1.*
  Combined with `*IN03 = '0'` in the mainline check, prevents `SCR2` from running ([`CUSTMNT1.RPGLE:56-57`](CUSTMNT1.RPGLE:56)). The Cancel button is never separately tested inside `SCR2`/after `SCR2`, so on screen 2 it has no distinct effect from pressing Enter — it falls into the `VALID2` branch and, if validation passes, `UPDREC` still runs.
- **`'0'`** — *The Cancel button was not clicked.*
  No special effect.

### Field: Validation indicators `*IN31`–`*IN37`

Each is a field-level error flag reset at the start of the relevant validation subroutine and set on by exactly one specific rule:

- **`*IN31`** — *Customer code (`SWBCCD`) is blank* ([`CUSTMNT1.RPGLE:114-115`](CUSTMNT1.RPGLE:114)).
- **`*IN32`** — *Customer name (`SWG4TX`) is blank* ([`CUSTMNT1.RPGLE:124-125`](CUSTMNT1.RPGLE:124)).
- **`*IN33`** — *Customer group (`SWBNCD`) entered but not found in `CUSGRP`* ([`CUSTMNT1.RPGLE:136-137`](CUSTMNT1.RPGLE:136)).
- **`*IN34`** — *Salesperson (`SPERSON`) not found in `SLMEN`* ([`CUSTMNT1.RPGLE:147-148`](CUSTMNT1.RPGLE:147)).
- **`*IN35`** — *Distributor (`SDSDCDE`) not found in `DISTS`* ([`CUSTMNT1.RPGLE:156-157`](CUSTMNT1.RPGLE:156)).
- **`*IN36`** — *Balance (`SWIDV0`) exceeds credit limit (`SWGIVA`)* ([`CUSTMNT1.RPGLE:178`](CUSTMNT1.RPGLE:178)). Not reset at the start of `VALID2`, so once set it can remain on in subsequent passes even if the condition no longer applies.
- **`*IN37`** — *Linked prospect/customer number (`XUSNO`) is zero, or not found in `CUSFL3`* ([`CUSTMNT1.RPGLE:187,197`](CUSTMNT1.RPGLE:187)). Also not reset at the start of `VALID2`.

### Field: `*IN99` (general error / redisplay flag)

- **`'1'`** — *At least one validation rule failed on the current pass (or the pass should be forced to redisplay after a prompt).* Keeps the `SCR1`/`SCR2` display loop running (`DOU *IN99='0' OR *IN03='1'`, [`CUSTMNT1.RPGLE:67,82`](CUSTMNT1.RPGLE:67)). **Caveat:** in `VALID1`, the salesperson `CHAIN SLMEN` and distributor `CHAIN DISTS` operations both use `*IN99` as their own found/not-found resulting indicator, unconditionally overwriting any value set by earlier rules in the same pass; whichever chain runs last (distributor) determines the final value. The same pattern occurs in `VALID2`, where the final `XUSNO CHAIN CUSFL3` overwrites whatever the balance-check or zero-check set.
- **`'0'`** — *No outstanding validation error (or not yet evaluated this pass).* Allows the display loop to exit if the Exit button was not clicked.

### Field: `*IN82`

- **`'1'`** — *Message-subfile/error-display area is initialized.* Set unconditionally once at program start ([`CUSTMNT1.RPGLE:44`](CUSTMNT1.RPGLE:44)) and never turned off; its exact effect on the display file cannot be determined without the `CUSTMNT1FMCF` DDS source.

### Field: Combined resulting indicators `9966` (used on `CUSTS` CHAIN operations)

- **`99` = `'1'`** — *Record not found* for the keyed `CUSTS` read. In `GETREC` ([`CUSTMNT1.RPGLE:211`](CUSTMNT1.RPGLE:211)) this is never tested, so a not-found condition is silently ignored. In `UPDREC` ([`CUSTMNT1.RPGLE:264`](CUSTMNT1.RPGLE:264)) it is effectively tested via `%FOUND(CUSTS)` rather than the indicator itself.
- **`66` = `'1'`** — *Record is locked by another job.* Set by the CHAIN operations at [`CUSTMNT1.RPGLE:211`](CUSTMNT1.RPGLE:211) and [`CUSTMNT1.RPGLE:264`](CUSTMNT1.RPGLE:264), but never tested anywhere in the program — a lock conflict produces no error message or special handling.

## Business Constants

- **Message-text lookup program** — `RTNMSGTEXT` (constant `RTNMTX`, [`CUSTMNT1.RPGLE:18`](CUSTMNT1.RPGLE:18)) — *All validation error text is centralized in one external program keyed by `MSGID`, rather than being hardcoded in this program.*
  If this value changed, every `RTNMSGTEXT` call in the program would route to a different (and likely incompatible) message-resolution program.
- **Unused "null date" sentinel** — `INIDAT` = `'0001-01-01'` ([`CUSTMNT1.RPGLE:19`](CUSTMNT1.RPGLE:19)) — *Appears intended as a reusable placeholder for an "empty"/uninitialized date, but is declared and never referenced anywhere in this program's logic.*
  Changing or removing this constant has no effect on current program behavior since it is dead code.
- **Calendar popup row position** — `sline` = `15` ([`CUSTMNT1.RPGLE:335,342,349,356,363`](CUSTMNT1.RPGLE:335)) — *Every date-field prompt (`SWBPD0`, `SWBAD0`, `SWARDT`, `SWASDT`, `SWBQDT`) opens the `CALENDAR` pop-up at the same fixed screen row.*
  If changed, the pop-up calendar would appear on a different row, potentially overlapping other screen content.
- **Calendar popup column — "Date Loaded" field (`SWBPD0`)** — `spost` = `40` ([`CUSTMNT1.RPGLE:336`](CUSTMNT1.RPGLE:336)) — *Positions the pop-up directly beneath this field's specific screen column, which differs from the other four date fields.*
  Changing this value would misalign the pop-up relative to the `SWBPD0` field on screen.
- **Calendar popup column — other four date fields** — `spost` = `22` ([`CUSTMNT1.RPGLE:343,350,357,364`](CUSTMNT1.RPGLE:343)) — *`SWBAD0`, `SWARDT`, `SWASDT`, and `SWBQDT` share the same screen column, so one fixed value works for all four.*
  Changing this value would misalign the pop-up for all four of these fields simultaneously.
- **"No selection made" sentinel for prospect/customer picker** — `*ZEROS` passed into `CUSPRM` before `CALL 'CUSFSEL'` ([`CUSTMNT1.RPGLE:321-322`](CUSTMNT1.RPGLE:321)) — *A returned `CUSPRM` value of zero is interpreted as "the operator cancelled the selection list" rather than a valid prospect/customer number, so `XUSNO` is only updated when `CUSPRM` is non-zero* ([`CUSTMNT1.RPGLE:323-325`](CUSTMNT1.RPGLE:323)).
  If `CUSFSEL` could legitimately return zero as a real prospect/customer number, this convention would cause that selection to be silently discarded.

## Field Constraints

> **Note on scope:** The display-file DDS source for `CUSTMNT1FMCF` was not provided, so no `DSPATR(MDT)`/`CHECK(AB)`-style screen attributes can be confirmed. All constraints below are derived from validation logic actually executed in the RPG source, plus field sizes declared in the physical/logical file DDS the program reads.

### Field: `SWBCCD` (customer code, screen working field for `XWBCCD`)

- **required** — *Must not be blank; blank triggers message `OEM0002` and sets `*IN31`/`*IN99`* ([`CUSTMNT1.RPGLE:113-117`](CUSTMNT1.RPGLE:113)).
  The customer code is the key to the `CUSTS` record being maintained, so it cannot be left empty.
- **length** — *Declared as 11 alphanumeric characters (`XWBCCD` 11A in [`CUSTS.PF:4`](CUSTS.PF:4), matching `XWBCCD` 11A in [`CONHDRL1.LF:4`](CONHDRL1.LF:4) and [`TRNHSTL3.LF:4`](TRNHSTL3.LF:4)).*
  A modern implementation must preserve this maximum length to remain compatible with keyed access from other files using the same customer code.

### Field: `SWG4TX` (customer name, screen working field for `XWG4TX`)

- **required** — *Must not be blank; blank triggers message `OEM0012` and sets `*IN32`/`*IN99`* ([`CUSTMNT1.RPGLE:123-127`](CUSTMNT1.RPGLE:123)).
  A customer record without a name is not considered valid data for this screen.
- **length** — *Declared as 40 alphanumeric characters (`XWG4TX` 40A, [`CUSTS.PF:6`](CUSTS.PF:6)).*
  The field must accommodate names up to this length without truncation.

### Field: `SWBNCD` (customer group code, screen working field for `XWBNCD`)

- **allow-blank** — *A blank group code is accepted with no error; the existence check is only performed `IF %EOF AND SWBNCD <> *BLANKS`* ([`CUSTMNT1.RPGLE:134-135`](CUSTMNT1.RPGLE:134)).
  Not every customer is required to belong to a customer group.
- **format (referential existence)** — *If non-blank, the code must exist as a key in `CUSGRP`; otherwise message `OES0374` is raised and `*IN33` is set* ([`CUSTMNT1.RPGLE:132-140`](CUSTMNT1.RPGLE:132)).
  Only recognized customer groups should be assignable to a customer.
- **length** — *Declared as 2 alphanumeric characters (`XWBNCD` 2A, [`CUSTGRP.PF:3`](CUSGRP.PF:3) and [`CUSTS.PF:22`](CUSTS.PF:22)).*
  The code must match the 2-character group-code domain defined in `CUSGRP`.

### Field: `SPERSON` (salesperson code, screen working field for database field `PERSON`)

- **format (referential existence)** — *Must match an existing `PERSON` key in `SLMEN`; if the `CHAIN` fails, message `OEM0023` is raised and `*IN34` is set* ([`CUSTMNT1.RPGLE:145-152`](CUSTMNT1.RPGLE:145)).
  Every customer's assigned salesperson must be a recognized salesperson record. Note: unlike the customer group, there is no separate blank-bypass check here — a blank `SPERSON` is validated by the same `CHAIN` as any other value, so whether blank is accepted depends entirely on whether `SLMEN` contains a blank-keyed record (cannot be determined from provided data).
- **length** — *Declared as 3 alphanumeric characters (`PERSON` 3A, [`SLMEN.PF:2`](SLMEN.PF:2) and [`CUSTS.PF:24`](CUSTS.PF:24)).*
  The code must match the 3-character salesperson-code domain defined in `SLMEN`.

### Field: `SDSDCDE` (distributor code, screen working field for database field `DSDCDE`)

- **format (referential existence)** — *Must match an existing `DSDCDE` key in `DISTS`; if the `CHAIN` fails, message `OEM0018` is raised and `*IN35` is set* ([`CUSTMNT1.RPGLE:154-161`](CUSTMNT1.RPGLE:154)).
  Every customer's assigned distributor must be a recognized distributor record. As with `SPERSON`, there is no explicit blank-bypass, so blank-acceptance depends on whether `DISTS` has a blank-keyed record (cannot be determined from provided data).
- **length** — *Declared as 2 alphanumeric characters (`DSDCDE` 2A, [`DISTS.PF:2`](DISTS.PF:2) and [`CUSTS.PF:26`](CUSTS.PF:26)).*
  The code must match the 2-character distributor-code domain defined in `DISTS`.

### Field: `XUSNO` (linked prospect/customer number, working field for database field `CUSNO`)

- **required** — *Must not be zero; `IF XUSNO = *ZEROS` raises message `CNP0008` and sets `*IN37`/`*IN99`* ([`CUSTMNT1.RPGLE:186-193`](CUSTMNT1.RPGLE:186)).
  Every customer maintained by this screen must be linked to a prospect/customer record — it cannot stand alone with no link.
- **format (referential existence)** — *Must match an existing `CUSNO` key in `CUSFL3`/`CUSF`; if the subsequent `CHAIN` fails, message `CNP0002` is raised and `*IN37` is set* ([`CUSTMNT1.RPGLE:195-203`](CUSTMNT1.RPGLE:195)).
  The link must point to a real prospect/customer record, not an arbitrary number.
- **length/range** — *Declared as 5 digits, zero decimals (`CUSNO` 5P 0, [`CUSF.PF:26`](CUSF.PF:26) and [`CUSTS.PF:101`](CUSTS.PF:101)), giving a valid range of 0–99999, with 0 specifically excluded by the required-field rule above.*
  The modernized field must preserve this 5-digit numeric domain to stay compatible with `CUSF`'s key.

### Field: `XWIDV0` (balance) relative to `XWGIVA` (credit limit)

- **range** — *The customer's balance (`SWIDV0`) must not exceed their credit limit (`SWGIVA`); computed as `SDIFF = SWGIVA − SWIDV0` and `IF SDIFF < *ZERO` raises message `OES0373` and sets `*IN36`/`*IN99`* ([`CUSTMNT1.RPGLE:175-183`](CUSTMNT1.RPGLE:175)).
  This enforces a basic credit-control rule: customers should not be allowed to carry a balance beyond their approved credit limit.
- **precision (no truncation in comparison)** — *Both source fields are declared 15 digits with 2 decimals (`XWGIVA` 15P 2 and `XWIDV0` 15P 2, [`CUSTS.PF:30,77`](CUSTS.PF:30)), and the computed difference `SDIFF` is also declared 15,2 ([`CUSTMNT1.RPGLE:175`](CUSTMNT1.RPGLE:175)).*
  Because all three fields share identical size and precision, the subtraction used for the credit-limit check loses no digits and introduces no rounding — the comparison is exact.


## User Interface

> **Note on scope:** The DDS source for the workstation display file `CUSTMNT1FMCF` (which owns record formats `ZZFT01` and `ZZFT02`) was not included among the provided workspace files. Screen layout, exact field positions, which actions are enabled on each format, and field-level attributes such as `DSPATR(MDT)`/`CHECK(AB)`/protect-conditioning indicators cannot be confirmed. Everything below is inferred from the indicators, field names, and `EXFMT` operations actually coded in [`CUSTMNT1.RPGLE`](CUSTMNT1.RPGLE:1); where the DDS would be needed to go further, this is stated explicitly rather than guessed.

### Screen 1 — Customer Identification (`ZZFT01`)

**Type: maintain.** **Category: standalone.** This is a single-record data-entry panel for the identification portion of one `CUSTS` customer record — it is not a list/browse: the program is handed exactly one customer code (`KWBCCD`, see "Invocation" in `summary_part1.md`) by its caller, `WWCUSTS`, and this screen edits that one record directly rather than presenting any list to choose from, so it is classified as "standalone" rather than "lookup"/"drilldown" even though it was reached with an incoming key.

It is built from record format `ZZFT01`, displayed via `EXFMT ZZFT01` inside subroutine `SCR1` ([`CUSTMNT1.RPGLE:65-78`](CUSTMNT1.RPGLE:65)). The screen is populated by subroutine `GETREC` before the first display, showing the customer code (`SWBCCD`), customer name (`SWG4TX`), statement account (`SWB2CD`), related account (`SWB3CD`), tax registration (`SWHITX`), bank transit number (`SWE0NB`), bank account number (`SWJUN0`), forex code (`SWDVCD`), customer group code and its resolved description (`SWBNCD`/`SWKHTX`), salesperson code (`SPERSON`, with its name `PNAME` resolved behind the scenes), and distributor code (`SDSDCDE`, with its name `DNAME` resolved behind the scenes). An error-message field `ZMSAGE` is available for showing validation failures.

The operator enters or changes values and presses Enter, which runs validation subroutine `VALID1` (customer code required, customer name required, customer group must exist in `CUSGRP` if entered, salesperson must exist in `SLMEN`, distributor must exist in `DISTS`). As long as a validation failure is outstanding, the same screen keeps redisplaying with an error message in `ZMSAGE`. Clicking the Prompt button while the cursor is on `SWBNCD`, `SPERSON`, or `SDSDCDE` opens a selection window (`CUSGRSEL`, `SLMENSEL`, or `DISTSSEL` respectively, run through shared subroutine `SRPROM`) so the operator can pick a value instead of typing a code directly; after any Prompt action the screen is unconditionally redisplayed regardless of what was picked. The Prompt button has no effect on any other field.

Navigation: the operator reaches this screen automatically when the program starts (there is no menu entry for it directly — it is reached only via `WWCUSTS` calling `CUSTMNT1`). Pressing Enter with no outstanding validation error advances to Screen 2 (`ZZFT02`). Clicking the Exit button or the Cancel button ends the whole program immediately without displaying Screen 2 and without saving any changes (no `WRITE`/`UPDATE` is ever reached on this path).

The fields validated by this screen (`SWBCCD`, `SWG4TX`, `SWBNCD`, `SPERSON`, `SDSDCDE`) are necessarily operator-enterable input fields, since the program chains/validates whatever the operator typed into them. Whether the remaining displayed fields (`SWB2CD`, `SWB3CD`, `SWHITX`, `SWE0NB`, `SWJUN0`, `SWDVCD`, and the resolved `SWKHTX`/`PNAME`/`DNAME` description fields) are protected/output-only or operator-enterable on the real screen cannot be determined from provided code, since no field-attribute DDS was supplied.

### Screen 2 — Balance / Sales (`ZZFT02`)

**Type: maintain.** **Category: standalone.** This is the second panel of the same single-record maintenance transaction begun on Screen 1 — it edits the remaining fields of the same `CUSTS` record and is where the final save is committed; it does not present any list of records to choose among.

It is built from record format `ZZFT02`, displayed via `EXFMT ZZFT02` inside subroutine `SCR2` ([`CUSTMNT1.RPGLE:80-98`](CUSTMNT1.RPGLE:80)). Fields shown/editable here include terms (`SWBTCD`), credit limit (`SWGIVA`), settlement discount (`SWAOCD`), interest code (`SWBBCD`), credit-guarantee text (`SWG4T0`), backorder flag (`SWC7ST`), language (`SWDAST`), five date fields — date loaded (`SWBPD0`), change date (`SWBAD0`), last-sale date (`SWARDT`), date last paid (`SWASDT`), date of last statement (`SWBQDT`) — current balance (`SWIDV0`), the linked prospect/customer number (`XUSNO`), and a block of sales/aging amounts (`SWF0VA` through `SWGGVA`, e.g. amount of last sale, last payment, current-period pay/claim/sales/cost, year-to-date sales, prior-year sales, and the 30/60/90/120/150/180-day aging buckets). The same `ZMSAGE` error-message field is used for validation feedback.

The operator presses Enter, which runs validation subroutine `VALID2` (balance `SWIDV0` must not exceed credit limit `SWGIVA`; linked prospect/customer number `XUSNO` must be non-zero and must exist in `CUSFL3`). As long as a validation failure is outstanding, the screen keeps redisplaying. Clicking the Prompt button while the cursor is on one of the five date fields opens a `CALENDAR` date-picker popup positioned at the field's screen location; clicking the Prompt button while the cursor is on `XUSNO` opens the `CUSFSEL` prospect/customer picker. As on Screen 1, any Prompt action forces the screen to redisplay afterward regardless of the outcome.

Navigation: this screen is only reached if the operator did **not** click the Exit button or the Cancel button on Screen 1. Pressing Enter with no outstanding validation error, or clicking the Exit button or the Cancel button while no error is outstanding, ends the input loop; in every case other than a prior click of the Exit button, subroutine `UPDREC` then runs and commits all changes made across both screens to `CUSTS`. Clicking the Exit button on this screen ends the loop and skips `UPDREC` entirely, so the transaction is **cancelled and nothing is saved**, discarding any edits made on both Screen 1 and Screen 2. There is no explicit "record saved" or "changes cancelled" confirmation message shown to the operator on exit either way. After this screen's loop ends (with or without a save), the program terminates — there is no path back to Screen 1 once Screen 2 has been reached.

Field-level validation applies to `SWIDV0`/`SWGIVA` (as a pair) and `XUSNO`; whether these or any of the remaining displayed fields are protected/output-only versus operator-enterable on the real screen cannot be determined from provided code, since no field-attribute DDS was supplied. Based on the validation logic alone, every field other than `XUSNO` on this screen could be typed over with no business-rule check at all if the display file permits input into it.

## Error Handling

- `OEM0002` — *Customer code is blank.*
  Caused when the operator clears or never fills in the customer code (`SWBCCD`) on Screen 1 ([`CUSTMNT1.RPGLE:113-117`](CUSTMNT1.RPGLE:113)).
  The operator must enter a non-blank customer code before the screen will accept the record; the message stays on screen (via `ZMSAGE`) until corrected or the operator exits by clicking the Exit button or the Cancel button.

- `OEM0012` — *Customer name is blank.*
  Caused when the customer name (`SWG4TX`) is blank on Screen 1 ([`CUSTMNT1.RPGLE:123-127`](CUSTMNT1.RPGLE:123)).
  The operator must supply a name to proceed; as documented in `summary_part2.md`, this check can be masked by the subsequent distributor-existence check overwriting the shared `*IN99` flag, so the screen may in some cases advance even while this message was generated — this is an existing quirk of the indicator reuse, not a separate design.

- `OES0374` — *Customer group code was entered but does not exist in `CUSGRP`.*
  Caused when a non-blank customer group code (`SWBNCD`) does not match any key in `CUSGRP` via the `SETLL`/`READE` check ([`CUSTMNT1.RPGLE:132-140`](CUSTMNT1.RPGLE:132)).
  The operator must either clear the field (blank is allowed) or enter/select (via the Prompt button → `CUSGRSEL`) a customer group code that actually exists in `CUSGRP`.

- `OEM0023` — *Salesperson code does not exist in `SLMEN`.*
  Caused when `SPERSON` does not match any key in `SLMEN` ([`CUSTMNT1.RPGLE:145-152`](CUSTMNT1.RPGLE:145)).
  The operator must enter or select (via the Prompt button → `SLMENSEL`) a valid salesperson code.

- `OEM0018` — *Distributor code does not exist in `DISTS`.*
  Caused when `SDSDCDE` does not match any key in `DISTS` ([`CUSTMNT1.RPGLE:154-161`](CUSTMNT1.RPGLE:154)).
  The operator must enter or select (via the Prompt button → `DISTSSEL`) a valid distributor code. Because this is the last check in `VALID1` and uses the shared `*IN99` indicator, its outcome ends up determining whether Screen 1 as a whole is treated as "in error" for that pass, overriding the blank-code/blank-name/salesperson results from the same pass (see `summary_part2.md` for the full mechanism).

- `OES0373` — *Customer's balance exceeds their credit limit.*
  Caused when `SWGIVA` (credit limit) minus `SWIDV0` (balance) is negative on Screen 2 ([`CUSTMNT1.RPGLE:175-183`](CUSTMNT1.RPGLE:175)).
  Intended resolution is for the operator to reduce the balance or raise the credit limit before saving; however, because the subsequent `XUSNO`/`CUSFL3` existence check unconditionally overwrites the same `*IN99` indicator, a valid `XUSNO` can cause this error to be silently bypassed (the record saves anyway) with no message text ever reaching `ZMSAGE` for this condition — this is an existing defect in the indicator logic, not an intended override path.

- `CNP0008` — *Linked prospect/customer number (`XUSNO`) is zero.*
  Caused when `XUSNO` is zero on Screen 2 — i.e. no prospect/customer link has been set ([`CUSTMNT1.RPGLE:186-193`](CUSTMNT1.RPGLE:186)).
  The operator must enter or select (via the Prompt button → `CUSFSEL`) a non-zero prospect/customer number. No message text is placed in `ZMSAGE` for this specific condition (see `summary_part2.md`); the operator may see no on-screen explanation even though `*IN37`/`*IN99` are set.

- `CNP0002` — *Linked prospect/customer number (`XUSNO`) does not exist in `CUSFL3`.*
  Caused when `XUSNO CHAIN CUSFL3` fails to find a matching key ([`CUSTMNT1.RPGLE:195-203`](CUSTMNT1.RPGLE:195)).
  The operator must enter or select a prospect/customer number that exists in `CUSF`/`CUSFL3`. This is the only check in `VALID2` whose message text is actually copied into `ZMSAGE`, and because it runs last and shares `*IN99`, its pass/fail outcome determines whether the whole Screen 2 validation pass is treated as successful, regardless of the credit-limit or zero-`XUSNO` outcomes from the same pass.

### Failure conditions with no explicit handling in this program

- **Customer code not found on entry.** `GETREC`'s `SWBCCD CHAIN(N) CUSTSR` ([`CUSTMNT1.RPGLE:211`](CUSTMNT1.RPGLE:211)) sets resulting indicator `99` if `KWBCCD` doesn't match any `CUSTS` record, but this indicator is never tested. No error message is shown; the screen simply opens with blank/zero working fields (including the customer code itself, which gets overwritten from the empty `X`-fields). The operator has no way to know from the screen that the requested customer wasn't found.
- **Record locked by another job.** Both the `GETREC` read ([`CUSTMNT1.RPGLE:211`](CUSTMNT1.RPGLE:211)) and the `UPDREC` read ([`CUSTMNT1.RPGLE:264`](CUSTMNT1.RPGLE:264)) use combined resulting indicators `9966`, where `66` signals a lock conflict. This indicator is never tested anywhere in the program. If another job holds the record, the chain simply fails to find/lock it; in `GETREC` this is indistinguishable from "not found" (silently ignored, same as above); in `UPDREC` it falls into the `%FOUND(CUSTS)` false branch (see below), silently discarding the update with no message to the operator.
- **Update target vanished before save.** In `UPDREC`, if `%FOUND(CUSTS)` is false after the locking `CHAIN` (record deleted or renamed between `GETREC` and `UPDREC`, or the customer code was never valid to begin with), the entire copy-back-and-`UPDATE` block is skipped ([`CUSTMNT1.RPGLE:265-308`](CUSTMNT1.RPGLE:265)). All data entered on both screens is discarded with no error message and no indication to the operator that nothing was saved.
- **`UPDATE` operation itself fails.** The `UPDATE CUSTSR` statement carries a resulting indicator `99` ([`CUSTMNT1.RPGLE:307`](CUSTMNT1.RPGLE:307)), but it is never tested afterward. If the update fails for any database-level reason (e.g. a constraint violation, journal issue, or the lock being lost between the `CHAIN` and the `UPDATE`), the program has no logic to detect or report it — it proceeds straight to program end as if the save succeeded.
- **No `WRITE` capability is ever exercised.** Although `CUSTS` is opened with add capability (`UF A E`), the program contains no `WRITE` operation; `UPDREC` only issues `UPDATE`, gated on the record already existing. Combined with the "not found" behavior above, a brand-new customer code can never actually be created through this program, even though the screen can be made to display and accept input for one.
- **Calls to subprograms are unmonitored.** Every `CALL` in the program — to `RTNMSGTEXT`, `SLMENSEL`, `CUSFSEL`, `CUSGRSEL`, `DISTSSEL`, and `CALENDAR` — is a plain `CALL`/`PARM` sequence with no `MONMSG`-style exception monitoring of any kind. If any of these called programs is missing, fails to run, or sends an escape message back to `CUSTMNT1`, the RPG runtime will not have that exception handled by this program's logic; the unhandled escape message propagates up the call stack, which (absent any handling further up, e.g. in `WWCUSTS`) will terminate `CUSTMNT1` abnormally and return control to the caller with the job's default unhandled-exception behavior (typically ending in an inquiry message or canceling the request), rather than any graceful in-program message to the operator.
- **No confirmation message on normal exit.** Whether the program exits by clicking the Exit button on Screen 1, clicking the Exit button on Screen 2, or a successful save on Screen 2, no "record saved" / "changes cancelled" confirmation is issued to the operator in any of these paths, based on the provided source.