# Official brief-to-implementation map

Source: supplied two-page PROG209 “Interactive Event-Driven Systems with Java Swing” project brief, September 2026–February 2027. The marks below are transcribed from its assessment table, not normalized or independently assigned.

| Official assessment criterion | Marks printed | Implementation / evidence and remaining qualification |
|---|---:|---|
| GUI Design & Components | 15 | `App`, `MainFrame`, and `Tables` use the Swing components named by the brief, with a coordinated navy/teal theme, checkout/history/help tabs, keyboard actions, status messages, and screenshots. Suitability remains for the lecturer to assess; capture fresh screenshots of the current theme on the submission machine. |
| Event Handling | 10 | `ActionListener`, `DocumentListener`, `ItemListener`, `ChangeListener`, `MouseAdapter`, `WindowAdapter`, `InputMap`/`ActionMap`; checkout is asynchronous and validates before persistence. |
| Layout Management | 10 | `BorderLayout`, `FlowLayout`, `GridLayout`, plus `JSplitPane`; the layout roles are explained in the report and demo guide. |
| Inheritance & Polymorphism | 15 | Generic `TypedModel` extends `AbstractTableModel`; `Products`, `CartLines`, and `Sales` override table-model behavior; `MainFrame` extends `JFrame`; `PosButton`/`PosPanel` specialize Swing widgets; `Renderers` extends `DefaultTableCellRenderer`; `SwingWorker` overrides background/completion methods. |
| Database Integration (Supabase or MySQL) | 15 | MySQL persistence for `products`, `sales`, and `sale_items`; prepared statements, transactional checkout, row locks, stale-edit checks, receipt snapshots, and bounded keyset history pages. The included optional user dump is MariaDB 10.4; it has not been tested against this sandbox. |
| DPG Standards Alignment | 15 | MIT-licensed original code, privacy minimization, modularity, accessibility, extractable data, and documented reuse support alignment with multiple DPG principles. See `SDG-DPG-EVIDENCE.md`; this is not formal DPG certification or official recognition. |
| Documentation & GitHub | 5 | Setup/run guide, report, tests, screenshots, contribution guide, and issue templates are included. Real student issues/branches/commits/PRs and lecturer collaborator access must be completed by the team; files alone do not prove collaboration. |
| Individual Presentation & Demonstration | 25 | Demo script, study guide, and mock-viva practice provide preparation. Each student must perform and explain the presentation; no presentation mark can be completed by this package. |
| **Total printed by brief** | **100** | **Internal inconsistency:** the eight category values above add to 110, although the brief prints a total of 100 and says the assignment contributes 30% to the module. The map preserves the category values verbatim. Ask the lecturer which weighting is authoritative; do not invent a scaled mark or claim an overall score. |

## Core requirements without a separate assessment row

The brief also requires Java Swing as the main GUI framework, at least six Swing components, multiple event listeners and layout managers, accessibility features using Swing accessibility classes/interfaces, MySQL or Supabase persistence, open-source/collaborative development, event-driven separation of concerns, modularity, and setup/usage documentation. MarketFlow is a Java Swing application; accessibility implementation and its limitations are mapped in `SDG-DPG-EVIDENCE.md`, `DEMONSTRATION.md`, and the report. Screen-reader and display-scale checks still need to be performed on the actual presentation computer.

## Submission conflicts and human actions

Page 2 asks for the softcopy of a “python file” while page 1 explicitly requires a Java Swing application and identifies Java Swing as the project title/framework. The source language cannot be reconciled from the brief alone; confirm with the lecturer whether Java source is the intended submission or whether a separate Python item is required. No Python conversion has been fabricated.

The team must enter real names and student IDs, record only contributions actually performed, create genuine GitHub issues/branches/commits and peer reviews, confirm the lecturer’s GitHub username before inviting them, run manual accessibility and Windows/macOS checks as relevant, capture current-theme screenshots, print the report/screenshots, and meet the lecturer’s actual Week 11 deadline. The brief supplies an email address but no confirmed GitHub username or exact calendar date.

## Verification status

The merged repository `mvn -B clean verify` run on 4 December 2026 under JDK 17 passed 20 unit tests (16 domain and 4 custom-component tests); 13 MySQL tests and 2 GUI tests were skipped because this sandbox had no database service or display-backed test database. The hosted [GitHub Actions run 47358147633](https://github.com/Eager1337/event-driven-project_Group8_BIT1201_SEM5/actions/runs/47358147633) on commit `257a4ac` then passed all 35 tests using isolated MySQL 8.4 and Xvfb. The separate 23 November 2026 run passed 31 tests before the four custom-component tests were added. See `TESTING.md` for the distinct records and their boundaries.

See [Excellent-band readiness audit](excellent-audit.report/content.md), [query-plan evidence](PERFORMANCE-EVIDENCE.md), [group contribution guide](GROUP-CONTRIBUTIONS.md), and [presentation practice](MOCK-VIVA-PRACTICE.md). No schema change is needed for the startup/theme improvements.
