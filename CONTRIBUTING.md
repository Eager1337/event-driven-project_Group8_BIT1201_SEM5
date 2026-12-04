# Contributing and group-work evidence

MarketFlow is an academic Java Swing project. The contribution process should make each student's real work visible; it must not be used to simulate collaboration or claim generated work as an individual's unaided authorship.

## Suggested workflow

1. Agree on a real task and create a GitHub issue with acceptance criteria and an owner.
2. Assign the task to a confirmed group member. Each member uses their own GitHub account.
3. Create a focused branch from the shared default branch, for example `feature/history-review` or `docs/setup-guide`.
4. Make and test a meaningful change. Commit with the actual author identity and a concise, accurate message.
5. Open a pull request describing the change and evidence. Ask a different member to review it.
6. Address review comments, merge when appropriate, and link the issue, branch, commit, and PR in `docs/GROUP-CONTRIBUTIONS.md`.

Testing, debugging, documentation, usability review, accessibility checks, and rehearsal can be legitimate contributions when they were actually performed and evidenced. The contribution log is a template, not proof that its tasks are complete.

## Before opening a pull request

- Follow `README.md` and `docs/TESTING.md`.
- Never run tests against a business database; the integration suite requires the isolated `marketflow_test` database.
- Do not commit `.env`, `config.properties`, database exports/backups, real customer data, or credentials.
- Do not reset or delete a database volume as part of routine testing.
- Disclose AI or other assistance as required by the lecturer's academic-integrity policy.

## Lecturer repository access

The assignment asks for lecturer access, but the scanned brief supplies an email address rather than a confirmed GitHub username. The repository owner should confirm the exact account before using GitHub Settings → Collaborators. No invitation is sent by this package.
