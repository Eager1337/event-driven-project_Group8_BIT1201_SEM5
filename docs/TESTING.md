# Verification evidence

## Hosted full verification — 4 December 2026

The [GitHub Actions run 47358147633](https://github.com/Eager1337/event-driven-project_Group8_BIT1201_SEM5/actions/runs/47358147633) for commit `257a4ac` completed successfully: **35 tests passed; 0 failures; 0 errors; 0 skips**. Results: DomainTest 16, ComponentsTest 4, StoreTest 13 against the isolated MySQL 8.4 service, and GuiTest 2 under Xvfb; compiler target Java 17 using Temurin JDK 17. The same workflow generated the report/PDF and uploaded the complete-project artifact. The workflow emitted non-blocking action-version deprecation annotations; the job itself succeeded.

## Final sandbox verification — 4 December 2026

`mvn -B clean verify` under JDK 17 completed successfully: **20 unit tests passed; 0 failures; 0 errors; 15 tests skipped** (13 MySQL integration tests and 2 GUI tests). The unit total comprises 16 domain tests and 4 custom-component tests. The sandbox had no MySQL service or isolated `marketflow_test` database, so this run does not verify database integration or the GUI. Its Surefire XML/TXT outputs are stored in `docs/test-results/sandbox-final/`; the hosted full-run evidence is in `docs/test-results/ci-latest/`.

## Improvement round — 23 November 2026
Historical isolated full run: **31 tests passed; 0 failures; 0 errors; 0 skips**, on native MySQL 8.4.8/Linux/Xvfb as described below. DomainTest had 16 tests, StoreTest 13 and GuiTest 2. This result predates the 4 December theme, launcher refinements, and four custom-component tests; it is retained as historical evidence, not presented as a test of the final merged code.

Added coverage: numeric cart/receipt sorting and table notifications; keyset boundaries with newer inserts, immutable/empty/invalid pages; primary-key EXPLAIN/EXPLAIN ANALYZE on 5,000 synthetic headers; real Older/Newer/Refresh GUI clicks, label associations, receipt sorting, relative text-size increase/restoration and high-contrast background change. Seven screenshots now include both history pages. See `PERFORMANCE-EVIDENCE.md` for actual query-plan output and its limitations.

The user previously reported their Windows app loads saved products/sales. That is not an automated Windows test. Real screen readers, physical printing, display scaling and exports still need manual checks. The hosted CI result does not verify Windows/macOS launchers, physical printing, assistive technology, or MariaDB import compatibility.

## Local full run — 14 November 2026
Environment: Debian Linux, OpenJDK 21.0.13, Maven, **MySQL Community Server 8.4.8**, Connector/J 26.10.0, Xvfb 1440×1000. Compiler target: Java 17. MySQL was run as a native binary in the sandbox; Docker Compose itself and Windows/macOS scripts were not executed locally.

Result: **25 tests passed; 0 failures; 0 errors; 0 skips.**
- DomainTest: 14 unit tests.
- StoreTest: 10 real MySQL persistence/transaction/concurrency tests.
- GuiTest: 1 multi-step Swing checkout, accessibility-name check and five Robot screenshots.

Maven XML/text results are copied into docs/test-results/ in the completed bundle. Earlier hosted run 43648226441 passed 25 tests but failed at artifact upload because the action rejected a parent-directory path. The updated workflow copies the ZIP into the workspace; hosted run 47358147633 subsequently passed all 35 tests and uploaded the artifact successfully.

## Reproduce
Ordinary `mvn clean verify` requires no database and runs 20 unit tests; environment-dependent suites are skipped by design.

Full tests use a separate **marketflow_test** database. Create it with an administrator, apply database/01-schema.sql after replacing `USE marketflow;` with `USE marketflow_test;`, and grant a test user access to that database. Never point tests at a business database: fixtures clear all three test tables.

Bash example (use your actual test credentials; password read from a prompt):
```sh
export RUN_DB_TESTS=true RUN_GUI_TESTS=true
export TEST_DB_URL='jdbc:mysql://127.0.0.1:3307/marketflow_test?sslMode=DISABLED&allowPublicKeyRetrieval=true&connectionTimeZone=LOCAL'
export TEST_DB_USER=marketflow_test
read -r -s -p 'Test database password: ' TEST_DB_PASSWORD; echo
export TEST_DB_PASSWORD
xvfb-run -a -s '-screen 0 1440x1000x24' mvn -B clean verify
unset TEST_DB_PASSWORD
```
On Windows/macOS with a graphical desktop, set equivalent environment variables and run Maven without Xvfb. The guard checks that TEST_DB_URL names marketflow_test.

## Manual checks still required on your PC
- Installation, JDK/Maven PATH and Docker Desktop availability.
- Windows/macOS launch script execution.
- Printer selection and physical receipt output.
- Screen-reader behavior, keyboard mnemonics and large-text layout at your display scale.
- Receipt TXT/CSV destination, overwrite prompt and file permissions.
- Database restart and app restart with preserved records.
- Database-unavailable error handling, duplicate SKU message, archived product reactivation.

The GUI test covers the core successful checkout path, not every screen-reader, printer or export interaction. Seed prices are synthetic and no live payments are tested.
