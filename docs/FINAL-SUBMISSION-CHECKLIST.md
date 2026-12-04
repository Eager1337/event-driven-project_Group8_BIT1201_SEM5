# Final PROG209 submission checklist

## Prepared in this package

- [x] Java 17-compatible Swing source, buildable executable JAR, MySQL schema/seeds, setup/launch scripts, and coordinated UI theme.
- [x] Startup configuration repair for stale generated local DB settings and conservative launcher resource limits; custom remote URLs are preserved.
- [x] Official two-page brief, rubric mapping, source/report documentation, demonstration and study guides, contribution template, test evidence, and screenshots.
- [x] Editable report and print PDF set to Tahoma 10, 1.15 line spacing, with justified body paragraphs and page numbers.
- [x] Optional user-supplied MariaDB 10.4 SQL dump clearly separated from the default MySQL 8.4 Docker initializer.
- [x] MIT license, contributor guidance, GitHub issue templates, and a CI workflow definition.
- [x] Final merged-repository build under JDK 17: 20 unit tests passed; 13 database and 2 GUI tests were skipped because the required local test services were unavailable. The separate historical 31-test full run is dated 23 November 2026.

## Complete before handing in

- [ ] Replace the report's visible identity instruction with the actual names and student IDs.
- [ ] Record only work actually performed by each group member in `GROUP-CONTRIBUTIONS.md`; create genuine issues, branches, commits and peer reviews under the students' own GitHub accounts. Templates are not evidence of completed work.
- [ ] Confirm the lecturer's GitHub username before inviting them. The scanned brief provides an email, not a confirmed username. No invitation was sent.
- [ ] Resolve two brief ambiguities with the lecturer: category marks sum to **110** although the assessment table prints **100**, and the submission page says “python file” although the stated project framework is Java Swing. Do not invent a normalized score or an unrequested Python application.
- [x] Push the source to the supplied public repository and verify hosted [GitHub Actions run 47358147633](https://github.com/Eager1337/event-driven-project_Group8_BIT1201_SEM5/actions/runs/47358147633): all 35 tests passed and the artifact uploaded.
- [ ] Review the non-blocking GitHub Action deprecation annotations and update action versions when appropriate.
- [ ] Run the app on the actual presentation PC using synthetic data. Check keyboard navigation, text size, contrast, long names, screen-reader behavior as required, receipt printing, exports, database restart, and Windows/macOS launch scripts relevant to the team's environment.
- [ ] Capture fresh screenshots from the current navy/teal theme. The included screenshot appendix is real automated evidence from 23 November 2026 and predates the December theme update.
- [ ] Print the final report and screenshots for hard copy. The lecturer's exact Week 11 calendar deadline is not stated in the brief; confirm the date.
- [ ] Rehearse the individual demonstration and ensure every presenter can explain the complete event-to-domain-to-database flow, including actual personal contributions and assistance disclosures.

Do not use the optional MariaDB dump on an existing shop database without a verified backup and a disposable test import. Never run the integration suite against live inventory; it clears its isolated `marketflow_test` tables.
