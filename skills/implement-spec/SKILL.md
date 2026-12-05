---
name: implement-spec
description: Implement a feature from a written specification with scoped coding and independent verification. Use for multi-part specification work or when the user asks for a coder and tester agent workflow; ordinary small edits do not need this workflow.
---

# Implement from specification

Read the specification and the target repository's `AGENTS.md` instructions. Identify observable requirements and the checks that would prove them. Split a large change into coherent units only when that makes implementation and verification clearer.

## Delegated workflow

When the user requests a coder and tester split, or independent agents materially help a multi-part change:

1. Give the coding agent one unit with its spec location, requirements, likely files, project rules, and acceptance criteria. Ask it to read [`spec-coder`](../spec-coder/SKILL.md) and return that skill's report.
2. After coding finishes, give a separate testing agent the same requirements and the coder's report. Ask it to read [`spec-tester`](../spec-tester/SKILL.md), add and run appropriate tests, and report its verdict. Do not supply tests that merely mirror the new code.
3. Use the host's available delegation tools, such as `collaboration.spawn_agent` and `collaboration.wait_agent` in Codex. Do not require a named model or a host-specific agent API.
4. On `FAIL`, send the findings to a coder for repair and verify the repair again. On `BLOCKED`, resolve the environment issue when authorized or report the exact blocker. Claim completion only for requirements that passed verification.

Do not run coding and testing agents on the same unit at the same time. Independent units may run in parallel when they do not edit overlapping files. Keep the user informed during long work.

## When delegation does not fit

For a small unit, or when delegation is unavailable, implement and verify it directly unless the user expressly requested separate agents. The absence of a particular agent type must not leave an otherwise workable task unfinished. Use focused checks first and widen them according to risk and project rules; do not impose a full suite after every small edit.

Report the delivered behavior, requirement coverage, commands and results, and any gaps. Never report an agent's unverified claim as a passed test.
