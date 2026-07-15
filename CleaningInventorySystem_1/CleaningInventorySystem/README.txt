================================================================================
 UNIVERSITY CLEANING INVENTORY & ISSUANCE SYSTEM  (Track B - Java Swing)
 Belgium Campus iTversity | Programming 37(8)1 | Project
================================================================================

This is a complete, ready-to-run Java Swing desktop application backed by
PostgreSQL. Everything you need (including the JDBC driver) is already in
this folder. You do NOT need to download anything else.


--------------------------------------------------------------------------------
1. WHAT'S IN THIS FOLDER
--------------------------------------------------------------------------------
CleaningInventorySystem/
├── src/                    All Java source code (see "Project Architecture" below)
├── lib/
│   └── postgresql-42.7.4.jar   PostgreSQL JDBC driver (already included)
├── sql/
│   └── schema.sql          Creates the database tables + demo data
└── README.txt              This file


--------------------------------------------------------------------------------
2. ONE-TIME SETUP
--------------------------------------------------------------------------------

STEP 1 - Install PostgreSQL
    Download from https://www.postgresql.org/download/ if you don't have it,
    and remember the password you set for the "postgres" user.

STEP 2 - Create the database
    Open pgAdmin (or a terminal with psql) and run:

        CREATE DATABASE cleaning_inventory;

STEP 3 - Load the schema and demo data
    Still in pgAdmin's Query Tool (with cleaning_inventory selected) or via
    terminal, run the whole sql/schema.sql file. From a terminal:

        psql -U postgres -d cleaning_inventory -f sql/schema.sql

    This creates all 5 tables (users, suppliers, materials, cleaners,
    stock_issuances) with proper constraints and relationships, and loads
    demo suppliers, materials, cleaners and two staff accounts.

STEP 4 - Point the app at your database
    Open:  src/dao/DBConnection.java
    Update these three lines near the top with YOUR PostgreSQL details:

        private static final String URL  = "jdbc:postgresql://localhost:5432/cleaning_inventory";
        private static final String USER = "postgres";
        private static final String PASSWORD = "yourpassword";

    That is the ONLY file you need to edit. Everything else works as-is.


--------------------------------------------------------------------------------
3. HOW TO OPEN AND RUN THE PROJECT
--------------------------------------------------------------------------------

>>> OPTION A - NetBeans (recommended, matches the project brief) <<<

    1. Open NetBeans -> File -> New Project -> Java with Existing Sources.
    2. Project Folder: choose this CleaningInventorySystem folder.
    3. Source Package Folder: add the "src" folder.
    4. Finish.
    5. Right-click the project -> Properties -> Libraries -> Add JAR/Folder
       -> select lib/postgresql-42.7.4.jar -> OK.
    6. Right-click Main.java -> "Run File" (or Shift+F6).

    NetBeans will remember these settings, so after the first setup you can
    just press Run (F6) any time.

>>> OPTION B - IntelliJ IDEA <<<

    1. File -> Open -> select the CleaningInventorySystem folder.
    2. File -> Project Structure -> Modules -> Dependencies -> "+" -> JARs
       -> select lib/postgresql-42.7.4.jar.
    3. Mark the "src" folder as Sources Root (right-click src -> Mark
       Directory as -> Sources Root) if it isn't automatically.
    4. Right-click src/Main.java -> Run 'Main.main()'.

>>> OPTION C - Command line (no IDE needed) <<<

    From inside the CleaningInventorySystem folder:

    Windows:
        javac -encoding UTF-8 -cp "lib\postgresql-42.7.4.jar" -d out (dir /s /b src\*.java)
        java -cp "out;lib\postgresql-42.7.4.jar" Main

    macOS / Linux:
        javac -encoding UTF-8 -cp "lib/postgresql-42.7.4.jar" -d out $(find src -name "*.java")
        java -cp "out:lib/postgresql-42.7.4.jar" Main

    (The only difference between the two operating systems is ";" vs ":"
    as the classpath separator, and how the file list is generated.)


--------------------------------------------------------------------------------
4. LOGGING IN
--------------------------------------------------------------------------------
Two demo accounts are seeded by sql/schema.sql:

    Supervisor account (full access, including deleting records):
        username: admin
        password: Admin@123

    Storekeeper account (day-to-day operations, cannot delete records):
        username: store1
        password: Store@123

You can also click "Create an account" on the login screen to register a
brand new staff member from scratch.


--------------------------------------------------------------------------------
5. PROJECT ARCHITECTURE (useful for the code-explanation part of your demo)
--------------------------------------------------------------------------------
The code follows a classic layered architecture, which keeps each class
focused on one job and makes the OOP principles easy to point to and explain:

    model/       Plain data classes (Material, Supplier, Cleaner, User,
                 StockIssuance). All extend BaseEntity (INHERITANCE) and
                 implement Exportable/CRUDable where relevant (ABSTRACTION,
                 POLYMORPHISM via overridden toString()/toCsvRow()).

    dao/         One Data Access Object per table. Every DAO implements the
                 generic CRUDable<T> interface and talks to PostgreSQL via
                 JDBC PreparedStatements (prevents SQL injection).

    service/     Business logic sits here, not in the UI. InventoryService
                 wraps stock issuance/return in a single JDBC transaction
                 (conn.setAutoCommit(false) ... commit()/rollback()) so
                 stock can never be deducted without the issuance record
                 being saved, or vice versa. MaterialService, SupplierService
                 and CleanerService validate input and enforce rules like
                 "can't delete a supplier that's still in use".

    exception/   Custom checked exceptions (ValidationException,
                 DuplicateEntryException, InsufficientStockException,
                 AuthenticationException) so the UI can show a friendly
                 message instead of a raw SQL stack trace.

    ui/          Swing screens. MainFrame is a single window with a sidebar
                 and a CardLayout content area, so every module (Dashboard,
                 Materials, Suppliers, Cleaners, Issuance, Reports) shares
                 one consistent layout instead of popping up separate
                 windows. ui/components/ holds small reusable pieces
                 (Theme, RoundedButton, StatCard, TableStyler,
                 StatusBadgeRenderer) used everywhere for a consistent look.

    utils/       PasswordHasher (salted SHA-256), ValidationUtils,
                 SessionManager (tracks the logged-in user), CsvExporter
                 (used by the Reports screen's CSV export buttons).


--------------------------------------------------------------------------------
6. FEATURES CHECKLIST (maps directly to the marking rubric)
--------------------------------------------------------------------------------
[x] User Authentication - login, registration, salted password hashing,
    account activation, role-based access (Storekeeper / Supervisor)
[x] Dashboard - live stats (total materials, low-stock count, total
    cleaners) plus recent issuances and a materials-needing-reorder table
[x] Materials Management - full CRUD, search/filter, low-stock badge
[x] Suppliers Management - full CRUD, search/filter, protects suppliers
    still linked to materials from being deleted
[x] Cleaners Management - full CRUD, search/filter, duplicate employee ID
    checking, active/inactive status
[x] Stock Issuance - issue stock (transactional deduction), prevents
    over-issuing, return-to-stock workflow, full issuance history
[x] Reports - Inventory, Low-Stock, Issuance History and Material Usage
    reports, each exportable to CSV
[x] Validation & exception handling throughout (custom exceptions, no
    silent failures, no raw stack traces shown to the user)
[x] OOP - inheritance (BaseEntity), abstraction (CRUDable, Exportable
    interfaces), encapsulation (private fields + getters/setters),
    polymorphism (overridden toString/toCsvRow per entity)
[x] Role-based permissions - only Supervisors can delete records
[x] Extra/innovation features (v2) - branded splash screen, custom window
    icon, animated donut & bar charts on the dashboard (stock-by-category
    and 7-day issuance trend, hand-drawn with Java2D), toast notifications
    for quick actions, branded confirm/error/success dialogs throughout
    (no raw JOptionPane popups), low-stock row highlighting, show/hide
    password toggle, keyboard shortcuts (F5 refresh, Ctrl+F search),
    global uncaught-exception handler, About dialog, CSV export on every
    report and CRUD screen, low-stock pop-up alert on login, stock-value
    calculation, consistent sidebar navigation with a single-window shell


--------------------------------------------------------------------------------
6b. WHAT'S NEW IN VERSION 2 (visual & UX overhaul)
--------------------------------------------------------------------------------
- Splash screen on launch with a live status bar (checks the database
  connection before the login screen appears)
- Custom-drawn app icon (shows in the taskbar and window title bar)
- Dashboard now has two live, animated charts built from scratch with
  Java2D (no external charting library): a donut chart of stock-by-
  category, and a 7-day stock issuance trend bar chart - plus a 4th
  stat card showing total stock value in Rand
- Every popup in the app now uses a consistent branded dialog style
  (colour-coded icon badges) instead of the plain grey Swing default,
  and quick confirmations (saved / exported / issued) show as a
  slide-in "toast" notification instead of an intrusive popup
- Materials table rows tint a soft red when that item is low on stock,
  so problem rows are visible without having to read every row
- Login screen has a show/hide password toggle and a decorative
  animated-feeling brand panel
- Keyboard shortcuts: F5 refreshes the current screen, Ctrl+F jumps to
  that screen's search box
- An "About" panel (top-right of the main window) with version and tech
  stack info for when a marker asks "what did you build this with?"
- A global exception handler so any unexpected error shows a friendly
  message instead of the app silently freezing or crashing to console



--------------------------------------------------------------------------------
7. TROUBLESHOOTING
--------------------------------------------------------------------------------
"Could not connect to the PostgreSQL database" on login screen
    -> Check PostgreSQL is running, the database exists, and the
       credentials in src/dao/DBConnection.java are correct.

"package org.postgresql does not exist" when compiling
    -> Make sure lib/postgresql-42.7.4.jar is on your classpath (see
       Section 3 above for your specific IDE / command line).

Login says "Incorrect password" for admin/store1
    -> Make sure sql/schema.sql ran successfully with no errors - the
       demo accounts' password hashes are pre-generated to match
       Admin@123 and Store@123 exactly using this app's own hashing logic.

================================================================================
Good luck with your presentation!
================================================================================
