# MarketFlow: An Interactive Event-Driven Retail Point-of-Sale System

**Module:** PROG209 — Event Driven Programming
**Institution:** Limkokwing University of Creative Technology, Sierra Leone
**Semester:** 5, September 2026–February 2027
**Student/group names and IDs:** Complete with the real group members’ names and student IDs before printing.
**Lecturer:** Amandus Benjamin Coker
**Project repository:** https://github.com/Eager1337/event-driven-project
**Prepared:** 14 November 2026; updated 4 December 2026 (version 1.1.0 source; final report formatting pass)

## 1. Executive summary
MarketFlow is a Java Swing desktop application for a small retail shop. Staff manage product inventory, create a cart, apply a discount, record cash or card bookkeeping, complete a sale, and retrieve receipts. MySQL persists products, sales and immutable item snapshots. A single database transaction records checkout and reduces stock, preventing partial sales and overselling.

The implementation addresses the supplied brief's Java Swing, event handling, component, layout, inheritance, polymorphism, accessibility, database, documentation and openness requirements. A documented isolated MySQL 8.4.8/Xvfb run on 23 November 2026 passed 31 tests with Java 21 compiling to Java 17 bytecode. In this final merged delivery, `mvn -B clean verify` under JDK 17 passed 20 unit tests (16 domain and 4 custom-component tests); 13 MySQL and 2 GUI tests were skipped because this sandbox had no integration database. The successful hosted [GitHub Actions run 47358147633](https://github.com/Eager1337/event-driven-project_Group8_BIT1201_SEM5/actions/runs/47358147633) for commit `257a4ac` then passed all 35 tests (16 domain, 4 component, 13 MySQL, 2 Swing), with no failures or skips. That full hosted result is distinct from the sandbox run and the earlier historical 31-test run. The December refresh also adds a coordinated navy/teal Swing theme and memory-conscious run scripts that address the observed Windows native-allocation failure; Windows is not re-tested by this sandbox build. GitHub collaboration history and individual presentation marks depend on genuine student participation and cannot be manufactured by this implementation.

## 2. Problem, objectives and boundaries
A small retailer needs consistent sales totals and stock updates without duplicate manual bookkeeping. The project aims to provide a keyboard-operable interface, decimal-safe financial arithmetic, input validation, durable receipts and a maintainable event-driven design.

Retail POS was chosen because it demonstrates a broad range of events and database interactions without collecting sensitive customer medical or banking data. All seeded product names and prices are demonstration data. SLE is the display currency. Discounts range from 0 to 50 percent; taxation is deliberately outside scope. A card sale only records a payment label: it never reads card numbers or contacts a processor.

This is an academic, single-operator application. Authentication, staff roles, refunds, fiscal reporting, audit-grade stock adjustments, encrypted remote deployment and certified assistive-technology support would be required before production use. The default reproducible setup targets MySQL 8.4; the separately supplied MariaDB 10.4 dump is optional import data, not the Docker schema initializer, and has not been tested in this sandbox.

## 3. Architecture and separation of concerns
The architecture separates the event-driven view from domain rules and persistence:

- App configures the look and feel and constructs the interface on Swing's event-dispatch thread (EDT).
- MainFrame composes the views and routes user events. SwingWorker executes database and file operations off the EDT. Its done callback updates widgets on the EDT.
- Domain contains validated Product and Line records, a Cart, Payment enumeration, Sale and Receipt records. BigDecimal represents money; totals round using HALF_UP to two decimal places.
- Store owns prepared JDBC queries and the checkout transaction boundary.
- Database loads environment variables or a private local properties file and opens short-lived connections.
- Tables provides an abstract generic TypedModel and concrete product, cart and sales models.
- PosButton defines reusable accessible primary, danger and neutral buttons; PosPanel supplies an accessible template for workspace tabs; Renderers provides polymorphic status and currency table cells.

Dependency direction is UI → domain/repository → database. Domain rules do not depend on Swing or JDBC. Store methods can be exercised independently by automated tests. This modularity makes later addition of staff roles, stock movements or alternate persistence implementations possible without replacing the entire UI.

## 4. Event-driven programming and interface
ActionListener handles buttons, archive confirmation, checkout, exports and refresh. DocumentListener responds to product search edits. ItemListener responds to category, stock filters, payment choices and high contrast. ChangeListener responds to discount changes. MouseAdapter supplies a double-click product action. WindowAdapter prevents closing during a transaction and confirms discarding a nonempty cart. InputMap and ActionMap implement keyboard shortcuts.

The interface uses JButton, JTextField, JComboBox, JCheckBox, JRadioButton, JTable, JSpinner, JTabbedPane, JTextArea and JLabel. BorderLayout composes sections, FlowLayout groups toolbar actions, GridLayout builds product forms and payment rows, and JSplitPane separates inventory from the current sale. Selection indexes are converted from sorted view rows to model rows before acting on products.

Checkout flow: select a product → choose quantity → add to cart → choose discount/payment → enter cash tendered → confirm checkout → validate database rows → commit → show receipt → refresh stock/history. Controls are disabled while asynchronous work is in flight to prevent duplicate checkout. Successful checkout clears the cart; failed checkout preserves it for correction.

## 5. Inheritance and polymorphism
TypedModel extends Swing's AbstractTableModel and provides shared row storage, column names and read-only cells. Products, CartLines and Sales extend TypedModel and override getValueAt. JTable calls the overridden methods through the TableModel interface: the same widget renders different business records polymorphically. Products also overrides getColumnClass to support numeric sorting.

MainFrame extends JFrame, demonstrating custom GUI component inheritance. PosButton extends JButton and specializes main, destructive and neutral actions; PosPanel extends JPanel and uses a template method for tab contents; Renderers extends DefaultTableCellRenderer and specializes inventory status and money. The implementation additionally overrides doInBackground and done in SwingWorker subclasses, event-adapter methods and AbstractAction.actionPerformed. These are operational uses of overriding, not unused demonstration classes. Cart and sales models also override getColumnClass so quantities, receipt IDs, totals and dates sort by their actual types rather than text. Unit tests verify numeric order and table-model notifications.

## 6. Persistence, integrity and concurrency
The InnoDB schema has three related tables: products, sales and sale_items. Products have a unique SKU, decimal price, stock, reorder threshold and active status. Sales store timestamp, subtotal, discount, total, payment, tendered and change. Sale_items references both sales and products and snapshots SKU, product name and unit price. A unique sale/product pair prevents duplicate item rows. Foreign keys and CHECK constraints provide a second layer of validation. The optional user-supplied MariaDB export contains these three tables and sample rows, but does not create/select the database; see the database import instructions before choosing it instead of the default Docker schema.

Checkout begins a transaction and locks requested product rows using SELECT FOR UPDATE in product-ID order. The repository verifies active status, current price and available stock before inserting the sale and item snapshots and reducing stock. Any validation or SQL failure causes rollback. Only after every operation succeeds is the transaction committed. Two concurrent checkout attempts cannot both sell more than available stock. Deterministic locking reduces, but does not eliminate, the possibility of deadlocks; an SQL error is surfaced rather than silently retried.

Product edits from the GUI compare original field values in the UPDATE predicate. This optimistic check prevents a stale inventory form from overwriting stock reduced by a sale. Archive preserves referential integrity. Historical receipts read item snapshots rather than current product names or prices.

History now uses 50-row keyset pages with Older/Newer controls. SQL applies an exclusive primary-key boundary (id less than the previous page's final ID), descending ID order and LIMIT 51: 50 rows for display and one look-ahead. This permits browsing beyond the former 1,000-row UI limit without progressively deep OFFSET scans. Refresh returns to the newest page; sorting applies only to the loaded page, and CSV exports that page only. Browsing is not a frozen multi-page database snapshot. On 5,000 isolated synthetic sale headers, EXPLAIN confirmed PRIMARY range access and EXPLAIN ANALYZE returned 51 rows; exact plan/timings are in docs/PERFORMANCE-EVIDENCE.md. This is query-level evidence, not a production throughput or capacity guarantee.

All input values are passed using PreparedStatement parameters. Connections, statements and result sets use try-with-resources. The desktop uses a restricted database user; Docker binds MySQL only to loopback and persists the database in a named volume. Random local passwords are generated at setup and excluded from Git. Local TLS is disabled for the loopback connection only; remote deployments require verified TLS and a security review.

## 7. Accessibility and digital-public-goods principles
Meaningful accessible names and descriptions are assigned using Swing AccessibleContext. Labels are associated with fields using setLabelFor. The application exposes keyboard shortcuts, button mnemonics, single-selection tables, high contrast and scalable text. Status text communicates outcomes without depending on color alone. Large text can require resizing the window. Screen-reader behavior must still be checked on the student's operating system; automated checks of accessible names do not establish full WCAG conformance.

Original code carries an MIT license, and third-party dependencies retain their own terms. The repository includes setup, usage, contribution, security and testing documentation. No customer personal data is collected, and synthetic seeds avoid publishing real retailer data. Business sales and inventory can still be sensitive and require private backups and restricted access. Modular code and indexed database fields support future extension. These choices align with openness, inclusion and scalability principles, but no official Digital Public Goods certification is claimed. The submitted repository is public at the project URL above; public source does not imply lecturer review, completed student collaboration, or official Digital Public Goods certification.

The strongest potential SDG connection is Goal 8, including technological upgrading for productivity (8.2) and support for small-enterprise operations (8.3). Reusable technical capability relates broadly to Goal 9, while keyboard, text-size and accessibility support relate to inclusion under Goal 10 (10.2). These are design-level links, not measured reductions in inequality, increased income or guaranteed business growth. The system does not provide the credit or market integration described in target 9.3. Official UN/DPGA definitions, concrete feature mappings and limitations are documented in docs/SDG-DPG-EVIDENCE.md.

## 8. Testing and verified results
The previous isolated full run on 23 November 2026 passed 31 tests with zero failures, zero errors and zero skips, before the four custom-component unit tests were added. Sixteen unit tests cover required fields, SKU normalization, numeric validation, decimal precision, cart merging, quantity bounds, discount rounding, clearing, immutable snapshots, archived products, polymorphic table behavior, numeric sorting and table notifications. Thirteen MySQL tests cover product persistence, cash checkout and receipt retrieval, rollback for insufficient cash, card totals, stale prices, historical receipt preservation, optimistic-edit protection, empty carts, duplicate SKUs, concurrent overselling prevention, keyset boundaries with newer inserts, empty/invalid pages and the synthetic query-plan measurement.

Two end-to-end Swing tests exercise real events. The checkout test fires search, button and discount events on the EDT, adds a rice product, confirms checkout, verifies persisted totals/history, checks an accessible name and captures five screenshots. Its expected sale is SLE 185.00 subtotal, 10 percent discount, SLE 166.50 total, SLE 200.00 tendered and SLE 33.50 change. The new history test uses 55 synthetic sale headers and checks Older/Newer/Refresh button behaviour, numeric receipt sorting and label associations.

The final merged delivery's ordinary `mvn -B clean verify` under JDK 17 passed all 20 unit tests and skipped the 13 database and 2 GUI tests because this sandbox had no database service. Full test execution locally requires explicit enable flags and an isolated `marketflow_test` database, protecting user inventory. Hosted CI run 47358147633 used isolated MySQL 8.4 and Xvfb; its complete logs and conclusion are available at https://github.com/Eager1337/event-driven-project_Group8_BIT1201_SEM5/actions/runs/47358147633. Windows and macOS launch scripts were not executed in this Linux sandbox. Physical receipt printing and real screen readers remain manual checks.

## 9. Screenshots and demonstration evidence
The screenshots following this report show the live inventory view, populated cart, saved receipt, sales history and help/accessibility section from the 23 November 2026 automated test run. They use synthetic data; receipt IDs do not represent a real business transaction. They predate the 4 December visual theme refinements, so capture updated screenshots from the current build before final printing. See `docs/DEMONSTRATION.md` and `docs/TESTING.md` for repeatable checks.

## 10. Conclusion and future work
MarketFlow demonstrates a complete event-driven academic workflow with a usable Swing interface and durable MySQL storage. The strongest design choices are clear separation of UI/domain/persistence, asynchronous database work, exact decimal arithmetic, transactional row locking, historical receipt snapshots and indexed history pagination. Future work should prioritize authentication and staff permissions, stock movement audit records, refunds, configurable taxes, history date filters, inventory pagination, connection pooling, localization and assistive-technology testing.

The brief's assessment table prints a 100-mark total, but its eight category weights add to 110 (GUI 15, event handling 10, layout 10, inheritance 15, database 15, DPG 15, documentation/GitHub 5, individual presentation/demo 25). This report and `docs/REQUIREMENTS.md` reproduce those category weights without scaling them; ask the lecturer for the authoritative correction. The submission page also asks for a “python file” despite specifying Java Swing as the required framework; clarify the source-language expectation.

Before submission, enter real student identities and genuine contribution evidence, confirm and invite the lecturer's correct GitHub account, capture current-theme screenshots, print the report/screenshots, and prepare to explain the event flow and transaction. Follow the university's academic-integrity policy and disclose assistance; do not claim generated code or automation as individual unaided work.

The group allocation document uses members 1–5 as placeholders and assigns future review/testing tasks; it does not assert that these tasks have been completed. Fill actual contributions and evidence only after work is performed. A timed mock viva and Excellent-band readiness audit identify remaining presentation, collaboration and manual-validation responsibilities.

## References
- Supplied PROG209 project brief: `docs/PROG209-Project-Brief.pdf` (two scanned pages, September 2026–February 2027).
- Oracle, Creating a GUI with Swing: https://docs.oracle.com/javase/tutorial/uiswing/
- Oracle, SwingWorker API: https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/javax/swing/SwingWorker.html
- Oracle, BigDecimal API: https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/math/BigDecimal.html
- MySQL, Connector/J compatibility: https://dev.mysql.com/doc/connector-j/en/connector-j-versions.html
- MySQL official Docker image: https://hub.docker.com/_/mysql
- MIT License: https://opensource.org/license/mit
- UN DESA, Goals 8, 9 and 10: https://sdgs.un.org/goals/goal8 ; https://sdgs.un.org/goals/goal9 ; https://sdgs.un.org/goals/goal10
- DPGA, Digital Public Goods Standard: https://www.digitalpublicgoods.net/standard

Implementation evidence: source files, Maven Surefire reports, generated screenshots and synthetic EXPLAIN output. The official brief and its rubric arithmetic were rechecked on 4 December 2026. Original screenshots/test evidence are dated 23 November 2026; the sandbox and hosted verifications are separately recorded in `docs/TESTING.md`.
