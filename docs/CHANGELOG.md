# Release notes

## Delivery refresh — 4 December 2026

- Applied a coordinated navy/teal/light Swing theme and clearer database-connection guidance.
- Updated setup scripts to repair stale generated local URLs while preserving custom remote URLs; run scripts now use conservative heap/thread limits for lower-memory computers.
- Audited the newly supplied official PROG209 brief. Corrected DPG weighting to 15 marks and flagged that the printed category weights sum to 110 although the brief states 100; documented the separate Java/Python submission conflict.
- Preserved the target repository’s reusable button, panel and renderer components and UML/ER diagrams while applying the coordinated navy/teal theme. JDK 17 sandbox verification passed 20 unit tests; 13 database and 2 GUI tests were skipped. Hosted [GitHub Actions run 47358147633](https://github.com/Eager1337/event-driven-project_Group8_BIT1201_SEM5/actions/runs/47358147633) passed all 35 tests, including MySQL and Swing integration, and uploaded the complete project artifact.
- Included the user-supplied MariaDB export as optional import data; it is distinct from the default Docker MySQL schema and has not been re-tested here.
- Formatted the print-ready report to Tahoma 10, 1.15 line spacing and justified body text. Existing screenshots are dated 23 November and need refreshing on the final presentation machine to show the latest theme.

## 1.1.0 — 23 November 2026

- Sales history now uses 50-row keyset pages with Older/Newer navigation, bounded SQL and refresh-to-newest. CSV export is explicitly labelled as current-page export.
- Cart/sales numeric and date columns support correct sorting through reusable model overrides.
- Quantity, discount and tendered labels are associated with controls. History status has an accessible context. Font scaling preserves original heading/body proportions and restores the base sizes.
- Full local verification passed 31 tests (16 unit, 13 MySQL, 2 Swing), zero failures/errors/skips. New GUI checks cover pagination, numeric sorting, labels, relative text scaling and contrast changes.
- Seven synthetic-data screenshots, refreshed report and an isolated 5,000-header EXPLAIN measurement support the evidence.
- Added Excellent-band audit, SDG/DPG evidence, proposed member 1–5 allocation with blank completion log, timed mock-viva practice and safe upgrade instructions.
- CI generated-file staging is limited to intended build outputs. User-uploaded duplicate documents are preserved; cleanup is recommended but not performed.
- **No schema migration, password regeneration or database-volume reset.** Use `UPGRADING-SAFELY.md` to update your original working installation.

These improvements strengthen rubric evidence but do not guarantee an Excellent grade. Students still need genuine contributions, lecturer access, manual PC checks and confident individual explanation. SDG links are potential design alignment, not measured outcomes or DPG certification.

## 1.0.0

Initial Java Swing/MySQL retail POS, validated cart/checkout, transactional stock updates, historical receipts, product archiving, accessibility controls, documentation and 25-test evidence.
