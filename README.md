# dbeaver-mm

🇹🇷 **[Türkçe dokümantasyon → README.tr.md](README.tr.md)**

![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)
![Version](https://img.shields.io/badge/version-0.3.0-green.svg)
![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Based on](https://img.shields.io/badge/based%20on-DBeaver%20Community-lightgrey.svg)

> **dbeaver-mm: see what every ID means, and pick values instead of typing them.**

---

## 📖 How it works: user guide

The meaning of an ID shows up next to the ID, and wherever a value has to be written you search it by name and pick it:

![FK labels in the grid: names next to status_id and channel_id](docs/rehber/02-fk-etiketleri.png)

![In-cell picker: typing "kullan" finds Kullanımdan kalktı](docs/rehber/04-hucre-secici.png)

Step-by-step guide with screenshots for every feature (Turkish): **[Kullanım Rehberi → docs/KULLANIM.md](docs/KULLANIM.md)**

## 📌 About the Project and Problem Statement

In a normalized database most columns hold IDs: `order_type_id = 2`, `service_id = 14`. To find out what an ID means,
an analyst has to write a join or open the dictionary table in another tab. To filter or query by a value, they look
the ID up somewhere else and type it in by hand. It gets worse when the data is spread over several connections, for
example test data in one database and configuration in another. Stock DBeaver can show a referenced value only
through separate editors, and its SQL editor is bound to one connection at a time.

dbeaver-mm is a fork of [DBeaver Community](https://github.com/dbeaver/dbeaver) that shows the meaning of an ID where
the ID appears (grid, filter box, SQL editor) and opens a searchable picker wherever an ID has to be written. It also
works across connections. Everything runs on the client side on top of DBeaver's own model: physical foreign keys,
virtual foreign keys and the virtual model's description column. It needs no server component, no PRO features and
no separate rule engine, so it stays a thin layer over upstream DBeaver.

## ✨ Key Features

* **FK dictionary labels in the grid:** A foreign key cell shows the referenced description next to the ID
  (`2 | Aktif`). A header button chooses the label column and the choice is saved in the virtual model. Labels
  reached through a virtual FK into *another connection* are painted teal.
* **Value pickers everywhere:** A searchable Value / Description popup is available in dictionary FK cells, empty
  (`[NULL]`) ones included. Typing `column =` in the result filter box or `fk_column =` / `column IN (` in the SQL
  editor opens a list of values with their labels. Searches run in the database and ignore case and accents
  (`müşteri` finds `Musteri`).
* **Multi-connection SQL editor:** A connections bar chooses which connections a script may use. The editor switches
  to the connection that holds the statement's tables. Table names are completed across connections
  (`Table | Connection`), and connection short codes (`<code>.`) narrow the list to a single connection.
* **Cross-connection JOIN:** A SELECT that joins tables from different connections runs as one query: each table is read
  from its own connection, the keys are passed on with `IN (...)`, and the result is joined in memory (read-only).
* **Script tools:** A Recent SQL Scripts panel shows the last 10 scripts as cards with their WHERE conditions, with
  favorites pinned on top. A parameter form (`Ctrl+Alt+P`) edits every `column = value` condition of a script in one
  place.
* **IDs for new rows:** *Edit › Fetch IDs for new rows* asks the id API for as many ids as there are new rows
  with an empty key and writes them into the grid without saving. The
  domain is chosen once per connection.
* **Conf packages:** *Edit › Add changes to conf package ...* turns the grid's unsaved changes into SQL (the same
  script as *Generate SQL*) and appends it to `Scripts/conf/<task id>.sql`, whose first line is the task
  description. The grid changes can be discarded right away, so the tab closes without saving to the database.
  The in-cell FK picker lists rows that exist only in conf packages first, marked `[conf <task id>]`.
  *Window › Conf Packages* opens a bottom panel: packages newest first, the selected one's INSERTs as a row
  grid per table and its whole SQL on a second tab. It refreshes itself when a package changes. FK columns show
  `value | label` like the grid; right click or Ctrl+C copies a cell's value, *Copy row* the whole row.
  A row's FK value and the row it references in the same package share a background color. Right click ›
  *Delete row ...* opens a table of the row, the rows below it (checked down to the chosen level) and the rows above
  it (unchecked); while it is open the panel shows rows to delete in red, rows left pointing at them amber. With
  several schemas the panel separates them with a line and a title (e.g. *PCM confs*). Copy buttons put the package's script on the clipboard,
  one per schema it writes to (e.g. *Copy pcm*, *Copy domain_config*) plus *Copy all*, without the description line.
  Copied scripts run without FK errors: DELETEs child tables first, INSERTs parent rows first, then UPDATEs. When the deploy service is set up in the settings file, *Send...* appears too: one window per schema
  (Jira ID, repository, description and SQL prefilled) with Send, Skip and Cancel. SQL edits in that window are sent only,
  not written to the package.
* **Easier reading:** Group rows by a column in two alternating colors. The navigator shows tables directly and puts
  views, indexes and other objects into one *Other objects* node.
* **Freeze recorder:** When the window stops responding for a second or more, how long and where it hung is written to `~/.dbeaver-mm/donma.log`; freezes of 2 s or more also show a notification afterwards (off in *Preferences › User Interface › Notifications › UI freeze*). A small *Working: …* label in the bottom-right corner shows a background job that has run for over a second, so waiting is no longer mistaken for a freeze. *Plus › Create Problem Report* zips version info, the freeze log and the error logs of the last sessions onto the desktop, to send to whoever looks into the problem; nothing is sent automatically. The debug log shows aliases instead of secrets (`connection#1`, `host#1`, `user#1`, `db#1`, `ip#1`; passwords `***`), and no longer lists every plug-in start (`> Start`). The Eclipse error log messages and session records use the same aliases, and the problem report masks every file before zipping it.
* **Session recording:** Table opens, searches/filters in a table, DML/DDL, conf package changes and fetched IDs are logged to `~/.dbeaver-mm/kayit/surekli.jsonl` (rotated at 2 MB). *Plus › Start session...* asks for a name and records every step (commands, tabs, navigator, Ctrl+F, SQL) to its own file until stopped; a red *REC* label shows while it runs. Writing happens on a background thread, never on the UI thread, and nothing is sent anywhere. Only with consent and under a nickname: asked on first start, changed under *Plus Settings › Automatic recording...*. Connection names, hosts, users and passwords in records are replaced by aliases (`connection#1`, `***`).
* **Undo script:** After each Save in a table grid, an SQL script that reverses it (re-inserts deleted rows, writes back old values, removes inserted rows) is kept in `~/.dbeaver-mm/geri-al/` for 30 days, independent of session-recording consent and never sent anywhere. A notification appears; clicking it opens the script in the SQL editor to review and run. *Plus › Change history...* lists past scripts with a preview, opens or copies them, and turns the feature off. Rows deleted by cascade and LOB values are not in the script (a warning line says so).

## 🛠 Tech Stack

* **Language / platform:** Java 21 (`JavaSE-21`), Eclipse RCP / OSGi bundles
* **UI:** SWT and JFace; the data grid is DBeaver's `LightGrid` (`SpreadsheetPresentation`); SQL editing uses the
  Eclipse text framework
* **Data access:** JDBC through DBeaver's model (`DBSEntityAssociation`, virtual model `DBVEntity`, dictionary queries)
* **Build:** Apache Maven + Eclipse Tycho; OSGi dependencies come from Eclipse P2 repositories
* **Base:** DBeaver Community (`devel`), plus the repositories listed in `project.deps` (`dbeaver-common`,
  `datadam-api`)
* **AI / ML:** None in the fork's features (upstream DBeaver's own AI features are unchanged)

## 🏗 System Architecture and How It Works

The fork changes a few upstream bundles and adds two of its own:

| Bundle | Role in the fork |
|---|---|
| `org.jkiss.dbeaver.ui.editors.data` | Grid FK labels, header label button, in-cell picker, filter box values, row grouping |
| `org.jkiss.dbeaver.ui.inlinefkpicker` (new) | SQL FK picker, connections bar logic, auto connection, table completion, short codes, parameter form |
| `org.jkiss.dbeaver.ui.recentscripts` (new) | Recent SQL Scripts panel |
| `org.jkiss.dbeaver.ui.editors.sql` | Connections bar on top of the SQL editor |
| `org.jkiss.dbeaver.ui.navigator` | *Other objects* node |

Fork changes inside upstream code are marked with `// dbeaver-mm` comments.

Flow of an FK label, from a cell to the screen:

```mermaid
flowchart LR
    A[Grid cell value] --> B{Column has a physical<br/>or virtual FK?}
    B -- no --> Z[Plain value]
    B -- yes --> C[Referenced table<br/>maybe in another connection]
    C --> D[Description column<br/>from the virtual model]
    D --> E[Dictionary query<br/>via that table's connection]
    E --> F[(Label cache)]
    F --> G["2 | Aktif"<br/>teal if cross-connection]
```

The pickers reuse the same path. The filter box, the in-cell popup and the SQL picker all ask for "values of the
referenced table with labels, matching this text" through one shared helper (`FkDictionaryLabels`). The search runs as
a database query on the right connection, and its results are folded for case and accents. In the SQL editor, the
caret analyzer (`SqlCaretAnalyzer`) reads the statement's `FROM` list and aliases to find the column's table. The
connection selector then looks for that table among the candidate connections, reading only their cached table lists
and never their data.

A missing label is never cached: if metadata is not loaded yet the cell shows the plain value, and the label appears
once metadata arrives.

## 🚀 Quick Start

**Windows, no build:** download `dbeaver-mm-windows-x64.zip` from [Releases](https://github.com/miracmenekse/dbeaver-mm/releases), unzip it and double-click `dbeaver\dbeaver.exe`. Java is bundled. If SmartScreen warns, choose *More info → Run anyway*. Step-by-step setup in Turkish (moving existing connections, the Fetch IDs file, updating): [docs/KURULUM.md](docs/KURULUM.md).

**Building from source:**

**Prerequisites:** JDK 21, Apache Maven 3.9+, Git, about 4 GB of free disk space. Close any running DBeaver before you
build.

```bash
# All repositories must sit in the same parent folder
mkdir -p ~/dbeaver-dev && cd ~/dbeaver-dev
git clone https://github.com/dbeaver/dbeaver-common.git
git clone https://github.com/dbeaver/datadam-api.git
git clone https://github.com/miracmenekse/dbeaver-mm.git

# Full product build (Community edition)
cd dbeaver-mm
mvn package -f product/aggregate/pom.xml -T1C -Pproduct-dbeaver-ce

# The built product (one folder per platform) is under:
ls product/community/target/products/
```

No environment variables are required. On Linux with a dark GTK theme, start with `GTK_THEME=Adwaita:light` if the
grid looks wrong.

**Demo data:** The repository root has two SQLite scripts. Run them in DBeaver with `Alt+X`, then press `F5` on the
connection.
- `bsn_flow_spec_setup.sql`: a table with FKs to three dictionary tables.
- `cross_connection_fk_setup.sql`: data for a second connection, to try cross-connection virtual FKs.

## 💡 Usage & Examples

**1. Reading a result grid** (demo data from `bsn_flow_spec_setup.sql`)

```sql
SELECT id, label, status_id, priority_id FROM bsn_flow_spec;
```
```text
id  | label  | status_id      | priority_id
----+--------+----------------+-------------
100 | akis A | 2 | Aktif      | 3 | Yuksek
101 | akis B | 1 | Yeni       | 1 | Dusuk
102 | akis C | 3 | Tamamlandi | 2 | Orta
```

**2. Filtering by a label instead of an ID**

```text
Filter box input:   status_id = tamam
Proposals:          3 | Tamamlandi
After picking:      status_id = 3
```

**3. Writing SQL across connections** (demo data from `cross_connection_fk_setup.sql`;
`cfg` is the short code given to the `mm_config_db` connection)

```text
You type:           select * from cfg.serv
Proposals:          service_spec | mm_config_db
After picking:      select * from service_spec      (editor switched to mm_config_db)

You type:           select * from bsn_flow_spec where service_id =
Proposals:          10 | Faturalama
                    20 | Musteri Yonetimi
                    30 | Siparis Yonetimi
After picking:      ... where service_id = 20       (labels read from mm_config_db)
```

## 🗺 Roadmap

- [x] v0.1: FK dictionary labels, Recent SQL Scripts panel, inline FK picker, parameter form
- [x] Cross-connection FK labels and pickers (K1–K14)
- [x] Database-side, accent-blind value search in the filter box (K15–K20)
- [ ] Independent label column per FK column (today the choice is shared per referenced table)
- [ ] Value picker for `INSERT` / `UPDATE ... SET` positions
- [ ] Screenshots and a short demo video
- [ ] Prebuilt releases

## 📄 License & Contributing

dbeaver-mm is licensed under the [Apache License 2.0](LICENSE.md), like DBeaver Community. Every Java file starts with
the Apache 2.0 header in `docs/license_header.txt`.

Issues and pull requests are welcome. Please:
- Mark fork changes in upstream files with a `// dbeaver-mm` comment.
- Build on DBeaver's existing model (FKs, virtual model) instead of adding parallel mechanisms.
- Number commits `K<n>: <what changed>` and add a row to the development history below.

For upstream DBeaver documentation, drivers and downloads, see [dbeaver/dbeaver](https://github.com/dbeaver/dbeaver).

---

## dbeaver-mm development history

Each step of the fork, oldest first, so you can follow how the product grew. Items are numbered `K<n>` in commit messages.

| Step | Date | Change |
|---|---|---|
| [PR #1](https://github.com/miracmenekse/dbeaver-mm/pull/1) v0.1 | 2026-08-15 | First release. **FK dictionary labels** in the grid (`2 \| MAIN_ORDER`) with a header button that chooses the label column. New **Recent SQL Scripts** panel with favorites. New **inline FK picker** after `=` / `IN (` in the SQL editor, plus the **script parameter form** (`Ctrl+Alt+P`). |
| K1–K2 | 2026-09-19 | FK labels resolved through **cross-connection virtual FKs** (painted teal). `column =` in the result filter box lists dictionary values with labels. The SQL picker can choose its label column, shared with the grid. |
| K3–K6 | 2026-09-19 | **Group rows by column** in two alternating colors. **Simpler navigator** with an *Other objects* node. **In-cell FK dropdown** writes the picked value as an edit. The SQL editor **picks the connection automatically** from the statement's tables. |
| K7–K10 | 2026-09-20 | The filter box lists values of plain columns too. The cell picker becomes a **searchable popup**. **Column completion after WHERE / AND / OR** across connections. New **connections bar** on top of the SQL editor. |
| K11 | 2026-09-20 | **Table name completion across connections** after `from` / `join` / `into` / `update`. Accepting a table switches the connection. |
| K12–K13 | 2026-09-20 | **Accent- and case-blind search** (Turkish letters folded). No duplicated label when a column is its own label. **Connection short codes** (`<code>.` lists only that connection's tables). |
| K14 | 2026-09-22 | The SQL FK picker follows the real or virtual FK into another connection. The cell picker stays on screen near the bottom edge. |
| K15 | 2026-09-28 | A value picked in the filter box replaces the typed search text. |
| K16 | 2026-09-28 | The filter box value search runs **in the database**, not only in the first 50 rows. |
| K17 | 2026-09-28 | No `[NULL]` in dictionary labels. Accent-blind dictionary search is done in the database. |
| K18 | 2026-09-28 | Value search keeps going after a space inside an open quote. |
| K19 | 2026-09-28 | The connections bar shows each connection's short code. |
| K20 | 2026-09-30 | Option to list **only the values present in the result** in the filter box, labels included. |
| K23 | 2026-10-07 | The in-cell FK dropdown works on **empty (`[NULL]`) cells** too, so a missing value can be picked from the referenced table instead of showing *Can't navigate to NULL value*. |
| K24 | 2026-10-08 | *Fetch IDs for new rows* fills the key of the grid's new rows from the id API; the id domain is asked once per connection. |
| K25 | 2026-10-08 | *Add changes to conf package ...* appends the grid's unsaved changes as SQL to `Scripts/conf/<task id>.sql` and can discard them from the grid. |
| K26 | 2026-10-08 | The in-cell FK picker shows rows inserted in conf packages first, so a new parent row can be picked before it is in the database. |
| K27 | 2026-10-10 | *Conf Packages* bottom panel lists the packages and shows the selected one's inserted rows per table and its SQL; it refreshes as packages change. |
| K28 | 2026-10-10 | Conf Packages panel shows FK labels next to values (physical or virtual FK, also rows only in packages) and copies a cell or row with right click / Ctrl+C. |
| K29 | 2026-10-10 | Conf Packages panel colors related rows: an FK value and the referenced key in the same package share one color per relation. |
| K30 | 2026-10-10 | *Delete row ...* in the Conf Packages panel removes a row from the package alone or with its dependent rows down to a chosen level, and warns about rows left referencing it. |
| K31 | 2026-10-10 | Conf Packages panel copy buttons: the whole script or the statements of one schema (pcm, domain_config, ...), since each schema is sent separately. |
| K32 | 2026-10-10 | Copied conf scripts are in FK-safe order: DELETEs child tables first, INSERTs referenced rows first (also within one table), then the rest; the schema with parent rows comes first. |
| K33 | 2026-10-10 | Deleting from a conf package happens in the panel instead of a dialog: rows to delete are painted red, rows left behind amber, the level is picked in a bar above the rows. |
| K34 | 2026-10-10 | Delete is a light table dialog again and also lists the rows above (unchecked); the conf package dialog offers the 2 most recent task ids as buttons; the panel separates schemas with a line and title. |
| K35 | 2026-10-10 | Conf Packages panel keeps one row selection: clicking a row in one table clears the selection in the others. |
| K36 | 2026-10-10 | Double click a cell in the Conf Packages panel to edit it in place; Enter writes the value into the package's INSERT (`NULL` for null), Esc cancels. |
| K37 | 2026-10-10 | **Plus** main menu (between Window and Help) with Conf Packages, Recent SQL Scripts and Focus Mode; *Fetch IDs* and *Add to conf package* buttons next to the table editor's Properties / Data / Diagram tabs. |
| K38 | 2026-10-12 | **Windows download**: every `v*` tag builds a ready-to-run Windows zip with bundled Java on GitHub Releases. |
| K39 | 2026-10-12 | **Fetch IDs on Windows** with each user's own login. |
| K40 | 2026-10-12 | **Fetch IDs without scripts**: DBeaver calls the ID API itself, no bash or PowerShell needed. Replaces K39. |
| K41 | 2026-10-12 | First Windows download released: [v0.2.3](https://github.com/miracmenekse/dbeaver-mm/releases/tag/v0.2.3) (release build packs the product folder and pins sibling repos to the fork's upstream base). |
| K43 | 2026-10-12 | **Freeze recorder**: UI freezes of 1 s or more are logged with their cause to `~/.dbeaver-mm/donma.log`, 2 s or more also notify; a *Working: …* label shows slow background jobs. Freeze test setup in `test/perf/` (1 GB PostgreSQL test data, SSH-like latency proxy, JFR summary, report `RAPOR.md`). |
| K44 | 2026-10-12 | **No more grid freezes from FK labels over slow connections**: labels missing at paint time (e.g. orphan FK values) are no longer queried per cell on the UI thread but fetched together in the background, and "no label" is remembered. Over a 30 ms link, hovering a table with orphan values went from 4.2 s of UI waiting to 0. |
| K45 | 2026-10-12 | **Problem report**: *Plus › Create Problem Report* puts a zip with version info, freeze log and error logs on the desktop to send along with a bug report. |
| K46 | 2026-10-12 | **Conf Packages finds tables in every schema**: a package's tables were looked up only in the connection's default schema, so packages for other schemas (e.g. `pcm` with default `public`) got no FK labels or colors and were copied in file order instead of FK-safe order. Now the INSERT's own schema is used, and unqualified tables are searched in all schemas. |
| K47 | 2026-10-12 | **Session recording**: always-on light log of table opens, searches, DML and conf package changes, plus named sessions (*Plus › Start session...*) that record every step, to learn which configuration steps each kind of work needs. Measured: 0 file writes on the UI thread. |
| K48 | 2026-10-13 | **User guide** `docs/KULLANIM.md` (Turkish): every feature step by step with 17 screenshots; *How it works* section at the top of the README. |
| K49 | 2026-10-13 | **Recording only with consent, anonymous**: on first start dbeaver-mm explains why it records (to collect data so these systems can be run by automation later) and asks for a nickname (one of 20 Fellowship of the Ring characters or your own). Nothing is recorded without a yes; records carry only the nickname. *Plus Settings › Automatic recording...* turns it on or off and changes the nickname. |
| K50 | 2026-10-13 | **Session export**: stopping a session offers to zip its log, plus the conf package of the same name (`conf/<task>.sql`), onto the desktop to send on. Written off the UI thread. |
| K51 | 2026-10-13 | **Session analysis**: `tools/session-analysis/analiz.py` (stdlib) reads session logs or K50 zips and prints each session's steps per nickname and the steps most sessions share, as a process skeleton. |
| K52 | 2026-10-13 | **ID API account form**: user name and password are entered in a window instead of a hand-edited file. |
| K53 | 2026-10-13 | **Plus Settings menu**: a second top-level menu holds every Plus setting (ID API account, automatic recording, freeze notifications); *Plus* keeps only the features. Fetch IDs is set up with a file handed out separately; users only type their user name and password. |
| K56 | 2026-10-14 | Fetch IDs skips headers Java's HTTP client sets itself (`Connection`, `Host`, ...), so browser-copied headers in `id-api.properties` no longer fail. |
| K57 | 2026-10-14 | **Safer persist prompt**: closing an object editor with unsaved changes shows "Write to database?" with connection (red when the connection type confirms data changes), object and changes, plus an info note about the conf package. Default button is *Keep editing*; *Write to DB* stays disabled until the object name is typed. |
| K58 | 2026-10-15 | Fetch IDs no longer fails with "Range [13, 11) out of bounds" when `id-api.properties` has a short key such as `token.field`; header keys are checked for their prefix before it is cut off. |
| K61 | 2026-10-19 | The value picker of the filter popup now searches case-insensitively by default (the "case insensitive" option was off until toggled), so typing `b2b` finds `B2B`. |
| K62 | 2026-10-19 | The `column =` value proposals search the key column itself as well as its description column, so typing `b2b` after `shrt_code =` lists every `shrt_code` containing it (it only searched the description column, e.g. `cuser_name`). |
| K67 | 2026-10-22 | Conf packages: tables that are only DELETEd (no INSERT) now also contribute their FKs, so their DELETEs are ordered child-first too. |
| K68 | 2026-10-23 | Groundwork for `data_tp` / `row_id` labels: the column pair is recognised and the table → connection mapping is kept in `~/.dbeaver-mm/data-tp.properties` (no visible change yet). |
| K69 | 2026-10-23 | `data_tp` cells show the target table name from `etiya_type_value` next to the id (`14 \| CUST_CONTR`), read once per connection, in the same dimmed style as FK labels. |
| K70 | 2026-10-23 | `row_id` cells show the description of the row they point to: `data_tp` gives the table, the table is found among open connections (mapped automatically when only one has it and remembered), the label comes from its key column, and labels from another connection use the external-data colour. |
| K71 | 2026-10-23 | The `…` button on a `row_id` column header opens one window for all target tables of the result: pick the connection of a table that is not mapped yet, choose one or more label columns per table, see a live preview; labels refresh without re-running the query. |
| K72 | 2026-10-23 | Groundwork for per-tenant `data_tp` mapping: tenant = first word of the connection name, mapping kept in `~/.dbeaver-mm/data-tp/<TENANT>.properties` (no visible change yet). |
| K73 | 2026-10-23 | **Plus Settings › data_tp mapping...**: per tenant, pick the connection and schema of `etiya_type_value`; *Build mapping* reads it once and finds each target table among the tenant's open connections (✓ one place, ⚠ several – pick one, ✕ not found); *Save* writes the tenant's mapping file. |
| K74 | 2026-10-23 | `data_tp` / `row_id` labels come only from the tenant's data_tp mapping (K73): no lookup of `etiya_type_value` or of tables across connections while browsing; the same table in two tenants gets its own labels; the `…` window shows the mapped connection read-only and points to Plus Settings when a type is not mapped. |
| K75 | 2026-10-26 | Groundwork for undo scripts of grid changes: builds the reverse SQL (re-insert deleted rows, restore old values, remove inserted rows) and keeps scripts in `~/.dbeaver-mm/geri-al/` for 30 days (no visible change yet). |
| K76 | 2026-10-26 | **Undo script after Save:** every Save in a table grid keeps a script that reverses it and shows a notification; clicking it opens the script in the SQL editor (not run automatically). |
| K77 | 2026-10-26 | **Plus › Change history...**: lists the undo scripts (time, connection, table, change) with a preview; *Open in SQL editor* on the recorded connection, *Copy*, and a checkbox to turn undo scripts off. |
| K78 | 2026-10-27 | Groundwork for the data_tp mapping fix: closest table names and a key that counts the same database/schema/table once (no visible change yet). |
| K79 | 2026-10-27 | **data_tp mapping Build** opens the tenant's closed connections (those it can't open are named in the result), reads each connection once, and counts the same database/schema/table once, so a table no longer shows as dozens of places. |
| K80 | 2026-10-27 | **data_tp mapping:** a table not found by name gets a drop-down with the 10 closest table names and *Choose a table...*, a filterable list of every table the Build found; the pick is saved like any other mapping (✎ picked). |
| K81 | 2026-10-27 | **data_tp mapping:** Build shows which connection it is opening or reading (*Opening T3 X (3/9)...*); the button turns into *Stop*, and closing the dialog stops the build. |
| K82 | 2026-10-27 | **data_tp mapping:** Build reads each connection's tables with one `information_schema` query instead of opening every schema one by one; over SSH this cuts the search from hours to seconds. |
| K83 | 2026-10-27 | Groundwork for log privacy: `LogMask` replaces connection names, users, hosts, databases, passwords, IPs and e-mails in log text with stable aliases (`user#1`, `ip#1`, `***`); not wired into logging yet (no visible change). |
| K84 | 2026-10-27 | **Log privacy:** the debug log (`dbeaver-debug.log`) shows connection names, users, hosts, databases and passwords as aliases (`connection#1`, `user#1`, `***`); the same connection keeps the same alias within a session. Plug-in `> Start` lines are gone. |
| K85 | 2026-10-27 | **Log privacy:** Eclipse error log messages (`.metadata/.log`) and session records are masked too; *Create Problem Report* loads every project's connections and masks each zipped file line by line, so no connection name, user, host, IP or password leaves the machine. |
| K86 | 2026-10-28 | Groundwork for single-connection data_tp mapping: the tenant mapping file remembers which schemas to search (`search.schemas`, empty = all); no visible change yet. |
| K87 | 2026-10-28 | **data_tp mapping, one connection per tenant:** pick the tenant's connection, its schemas come as a checked list (all checked the first time; uncheck backups/tests, the choice is remembered). Build opens only that connection, finds `etiya_type_value` and the tables with one catalog query limited to the checked schemas: seconds instead of opening every connection. |
| K88 | 2026-10-28 | Reverted K86-K87: no single connection reaches every schema of a tenant, so data_tp Build searches all tenant connections again (K82 behaviour). |
| K89 | 2026-10-28 | Groundwork for choosing data_tp Build connections: the tenant mapping file remembers which connections to search (`search.connections`, empty = all); no visible change yet. |
| K90 | 2026-10-28 | **data_tp mapping, choose the connections:** under the tenant, its connections come as a checked list ("N of M connections", All/None; all checked the first time, the choice is remembered). Build opens only the checked ones, six at a time in parallel, and reads their table lists in parallel too: about as long as the slowest connection instead of one after another. |
| K91 | 2026-10-28 | Sorting a column works while rows are grouped: the group column sort (on by default since K3) no longer overrides a sort the user picked by clicking a column header. |
| K92 | 2026-10-28 | `data_tp` / `row_id` labels also work when the type column is named `data_tp_id`. |
| K93 | 2026-11-02 | `data_tp` / `row_id` labels now show on numeric columns: the pair is left aligned like FK columns, because the grid paints labels only in left aligned cells. If a table has both `data_tp` and `data_tp_id`, the first one is used. |
| K94 | 2026-11-02 | `data_tp` / `row_id` labels stay when you open or refresh another table; a refresh now re-reads only its own rows instead of clearing the labels of every open tab. |
| K95 | 2026-11-02 | **data_tp mapping, tenants reuse each other's choices:** a tenant without a mapping starts with the type connection, schema and checked connections of the latest built tenant (matched by name, `T3 PCM` → `T1 PCM`), and Build fills unresolved tables from it by table name, shown as `↻ from T3` and still editable. Uncertain matches stay unpicked. |
| K97 | 2026-11-02 | Groundwork for sending a conf package to the deploy service: pure request helpers (URL filling, version parsing, repository choice, file naming, DDL/DML check, multipart body); no visible change. |
| K98 | 2026-11-02 | Groundwork for the deploy service: the ID API token handling (login, retry after 401/403) moves to a shared class; the ID API behaves the same; no visible change. |
| K99 | 2026-11-02 | Groundwork for the deploy service: the version lookup and the deploy call are ready as shared code; no visible change. |
| K100 | 2026-11-02 | Groundwork for the deploy service: a local record of sent packages (task, repository, SQL fingerprint, version, time) for the repeat-send warning; no visible change. |
| K101 | 2026-11-02 | Groundwork for the deploy service: the send window for one repository group (fields from the package, version, warnings, SQL editable for this send only); not opened from the panel yet, no visible change. |
| K102 | 2026-11-02 | *Send...* in the Conf Packages panel sends each schema of a package to its repository, one window per schema (Send, Skip, Cancel), when the deploy service is set up in the settings file; the copy buttons stay as they were. |
| K103 | 2026-11-02 | Repository mapping also matches a schema name prefix: a key may be the full schema name or a prefix ending in `_`, so one entry can cover all tenants of a schema family instead of one line per tenant. |
| K104 | 2026-11-02 | The repository for a package is read from the name of its connection (the part after the tenant prefix), so a single `deploy.repo.<name>` line is only needed when that name differs from the repository. |
| K105 | 2026-11-02 | *Send...* takes the repository from the name of the open connection that holds the schema; connections are not opened. If no open connection, or several disagreeing ones, hold it, the schema mapping is used instead. |
| K106 | 2026-11-02 | The repository comes from a connection name only when that name is in the saved repository list (or is a repository itself); unlisted connections give no guess. |
| K107 | 2026-11-02 | *Plus Settings › Send repositories...* lists each connection (by the name after its tenant) with its repository; the list is filled by hand and is kept in your own settings file, and the Repository box in *Send...* picks from it. |
| K108 | 2026-11-12 | *Add changes to conf package* skips statements the package already has, so adding a set that includes an earlier change no longer writes it twice; the status line tells how many were already there. |
| K109 | 2026-11-10 | **Fetch IDs on Windows** never runs `id-api.sh`: an `id-api.properties` without `generate.url` now says what is missing instead of failing with a `/bin/bash` path error. New template `docs/id-api.properties.example` for preparing the handed-out file (or moving an old `id-api.sh` into it). |
| K110 | 2026-11-10 | **Setup notes for sharing releases**: new `docs/KURULUM.md` (download, moving existing DBeaver connections, the Fetch IDs file, updating, uninstalling, troubleshooting, and what the person sharing it hands out). Every release page now shows short install steps from `.github/release-notes.md`. |
| K112 | 2026-11-17 | A connection with a single schema shows its tables directly under the connection, without the database / schemas / schema folders in between. |
| K113 | 2026-11-17 | Typing in the navigator search box also opens connections that are connected but collapsed, so a matching table shows up; it never connects, needs at least 2 characters and does not close anything when the text is cleared. |
| K114 | 2026-11-17 | **One-click update for the Windows zip**: the zip now contains `DBeaver-mm guncelle.cmd` next to `dbeaver.exe`. Double-click it with DBeaver closed: it downloads the latest release, keeps the old folder as `dbeaver.eski` and carries `id-api.properties` over. `docs/KURULUM.md` and the release notes describe it. |
| K115 | 2026-11-17 | The update script (`DBeaver-mm guncelle.cmd`) works from any folder: if `dbeaver.exe` is not next to it, it asks for the DBeaver folder once and remembers it in `%USERPROFILE%\.dbeaver-mm\dbeaver-yolu.txt`. |
| K116 | 2026-11-17 | Fix: the update script no longer fails with "being used by another process" when started by double-click from the DBeaver folder (it leaves that folder before moving it). |
| K118–K129 | 2026-11-18 | **Cross-connection JOIN**: a SELECT whose tables live in 2+ connections (`cfg.service_spec s JOIN bsn.orders o ON ...`) now runs on Ctrl+Enter by itself. Each table is read from its own connection (the filtered or smaller side first, its keys sent to the other side as `IN (...)` chunks), joined in memory and shown read-only (`federated: cfg, bsn`); it stays federated on F5. Supports INNER JOIN chains over 2+ connections, `table.column [AS name]` selections, ORDER BY, LIMIT/OFFSET, DISTINCT, GROUP BY with COUNT/SUM/MIN/MAX/AVG, and a 100000-row safety limit. Not federated (runs as before): LEFT JOIN, `SELECT *`, subqueries, HAVING, OR across tables. |
| K130–K136 | 2026-11-18 | **Cross-connection JOIN, completed**: `SELECT *` / `alias.*`, LEFT and RIGHT JOIN, multi-key ON, HAVING, OR and multi-table WHERE (evaluated in memory), real column types (numbers sort numerically), the grid filter applies to federated results, and a message says why a query was not federated (subquery, UNION, CTE, FULL JOIN, row limit). Remaining limits are listed in the guide. |
| K137–K140 | 2026-11-18 | **Navigation Pane**: a separate view (Window menu or `Ctrl+Alt+T`) that lists the tables of all connected connections in one flat list with instant fuzzy search (`ordsp` finds `order_spec`), matched letters highlighted, schema as a small label, at most 500 rows. Enter or double click opens the table, the context menu inserts a `SELECT` template or reveals it in the Database Navigator. It never connects a closed connection. |
| K141–K142 | 2026-11-18 | **Navigation Pane as a tree**: all connections are listed with their driver icons and can be expanded and collapsed; expanding a closed connection connects it and lists its tables; fuzzy search filters the loaded tables and opens the matching connections. Native tree widget, so it follows the theme colors. |
| K143–K145 | 2026-11-19 | **Navigation Pane tenant banners**: a banner strip (T1, T3, ...: first word of the connection name) under the search box. Pick one or more banners to list only their connections; selecting a banner connects them in parallel but keeps the tree collapsed. Clicking a connection opens its tables (a single-schema connection skips the schema level), typing in the filter searches the listed connections and opens the matching ones. With no banner selected the list is empty and asks for at least one environment; a dot shows connection state. |
| K146 | 2026-11-19 | **Navigation Pane icon size**: connection rows use the small 16 px driver icon, like the Database Navigator, instead of the large one. |
| K147 | 2026-11-19 | **Navigation Pane opens tables**: the view now registers itself as the selection provider, so double-click or Enter on a table row opens it (the open command could not see the selected table before). |
| K148–K149 | 2026-11-20 | **Navigation Pane and data_tp fixes**: the navigation pane loads the navigator node before opening a table, and `data_tp` / `row_id` columns are also recognized with a table prefix (`pcm_data_tp`, `pcm_row_id`). |
| K150–K152 | 2026-11-23 | **Audit fields (`cdate`, `sdate`, `cuser`)**: rows added with `+` or duplicated in a table grid get `now()` in `cdate` / `sdate` and the audit user in `cuser` (not in SQL editor results; a duplicated row gets fresh values, not the copied ones). Set the user under *Plus Settings › Audit user (cuser)...*. Two new buttons next to Fetch IDs, **Now** and **cuser**, write the value into the selected cell(s). |
| K153 | 2026-11-23 | **Plus block in the grid context menu**: the cell menu now starts with Advanced Copy, Set to Null, Add Virtual Foreign Key, Now and cuser (each marked with `+`), then Copy / Paste. Set to Null and Add Virtual Foreign Key stay visible and are greyed out when they do not apply. The old places (Edit, Logical structure) still work. |
| K154–K157 | 2026-11-23 | **Translate by lang**: in a grid with `lang`, `name` and `descr` columns, the context menu offers *Translate by lang (N rows)*. For the selected rows (and the other-language rows of the same record) it translates `name` / `descr` from the record's `en` row into the row's `lang`, shows a preview and writes only after you confirm. It uses Google's public web translation endpoint, so the first use asks for consent (`~/.dbeaver-mm/translate.properties`) because cell texts leave your machine. |
| K158 | 2026-11-23 | **Translate by lang fix**: Google answered with "rate-limited" (HTTP 429) because the request had no `User-Agent` and bypassed the system proxy. The request now identifies itself as dbeaver-mm, follows the system proxy settings and retries twice (after 1 s and 2 s) on 429/503 before giving up. Still nothing is written when the translation fails. |
| K159 | 2026-11-24 | **Translate by lang groups by key**: the rows of one record are found by the table key (for example `media_id`), not by their order in the grid. Each selected row is translated from the `en` row with the same key; a row whose key has no `en` row is skipped instead of being overwritten with another record's text. Without a table key the old consecutive-rows grouping stays. |
| K160–K161 | 2026-11-26 | **Navigation Pane static table list (speed fix)**: the pane no longer re-reads every schema of every connected connection on each DBeaver event, which slowed the whole app. Table lists are kept on disk (`~/.dbeaver-mm/navpane/`) and shown even for closed connections; they are read from the database only with the ⟳ button (selected environments), *Refresh tables* on a connection, or the first time a connection without a list is opened. Selecting an environment no longer connects. Opening a table connects first and reports an error if the connection or the table is gone. |
| K162–K163 | 2026-12-03 | **Now writes `now()`**: the *Now* button, the context menu and new or duplicated rows put `now()` into `cdate`/`sdate` instead of the current date. The cell shows `now()`, and on save, in conf packages and in undo scripts it goes into SQL unquoted (`cdate=now()`), so the database stamps its own time. |
| K164 | 2026-12-04 | **Fix: values shifted after `now()` in INSERT scripts**: in *Add to conf package*, *Preview Changes* and generated INSERT scripts, every column after an inlined `now()` took the previous column's value (`cuser` got `now()`). Saving straight to the database was not affected. |
| K166 | 2026-12-15 | **Fix: Translate by lang on tables with a single-column key**: on tables like `gnl_char_lang`, where every row has its own id, the menu item never appeared. Rows are now grouped by whichever column matches more English rows: the table key or the column left of `lang` (e.g. `char_id`). |
| K167 | 2026-12-23 | **Fix: FK labels of same-named tables no longer mix**: with the same table open from two connections or schemas, descriptions next to FK values could go missing or come from the other environment. Labels are now kept per table column, and refreshing one tab no longer clears the labels of the others. |
