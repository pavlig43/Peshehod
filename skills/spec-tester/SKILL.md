---
name: spec-tester
description: Independently verify a scoped implementation against written requirements by adding and running meaningful tests. Use when implement-spec delegates verification or when the user explicitly asks for an independent test pass; do not edit production code.
---

# Spec tester

Judge the behavior against the specification, not against the coder's implementation choices.

1. Read the requirements, task brief, applicable `AGENTS.md` instructions, and the coder's report. Inspect production code only to find entry points and likely edge cases.
2. Derive test cases from observable requirements. Cover realistic failures and boundaries. Avoid tests that merely repeat implementation details or assert on mocks you configured without exercising behavior.
3. Edit test files, fixtures, and necessary test configuration only. If production code prevents testing or violates a requirement, report the defect; do not fix it in this role.
4. Run every test you add. Run relevant existing checks and broaden to the full suite when the change's risk or a project rule warrants it. Respect project limits on downloads and external services; mark verification blocked when they prevent a required check.
5. Return `PASS` only when the required behavior is supported by observed test output. Distinguish a failed requirement from a test environment that could not run.

Report briefly:

```text
VERDICT: PASS | FAIL | BLOCKED
TESTS ADDED: paths and behavior covered
COMMANDS RUN: exact commands, exit codes, and key output
REQUIREMENT COVERAGE: requirement -> test or check -> result
FINDINGS: reproduction, expected and observed behavior, likely cause if known
UNTESTED: remaining gaps and why they could not be checked
```

For Compose UI tests, use the project's Compose testing guidance when present; this skill supplies the independent verification role, not Compose-specific test patterns.
