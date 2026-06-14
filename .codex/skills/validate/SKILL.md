---
name: validate
description: Validate the Minecraft Fabric progression mod against the local AGENTS.md requirements. Use when Codex must break down the required functionality, compare it with the current repository code, and return a checklist showing whether each requirement matches the implementation.
---

# Validate Progression Mod

Use this skill to audit the repository against the product and compatibility requirements in `AGENTS.md`.

## Workflow

1. Read `AGENTS.md` completely. If only `AGENTs.md` exists, use it as the source of truth and mention the filename used. If both files exist and differ, prefer `AGENTS.md` and report the mismatch.
2. Break the requirements into atomic, testable items. Include compatibility, client behavior, UI behavior, mining behavior, XP formulas, skill separation, and tool/material rules.
3. Inspect the current code and config files relevant to each item. Prefer `rg` and targeted file reads.
4. Compare each requirement with the implementation. Do not modify files while validating.
5. Run focused verification only when useful and cheap. If compilation is needed, use the repository's compile workflow/skill when available.
6. Return a concise checklist with evidence.

## Output Format

Respond in Spanish with:

- `Cumple`: implemented and aligned with `AGENTS.md`.
- `Parcial`: some implementation exists, but behavior or coverage is incomplete.
- `No cumple`: missing or contradicts `AGENTS.md`.
- `No verificable`: cannot determine from available code or tests.

For each item include:

- Requirement name.
- Status.
- Short evidence with file references and line numbers when possible.
- Missing work or risk, only when status is not `Cumple`.

End with:

- A short summary of the highest-priority gaps.
- Any verification performed, or why it was not run.

## Validation Notes

- Treat `AGENTS.md` as the contract, not comments or README files.
- Verify formulas exactly: global XP remains, internal skill XP exists, required XP grows exponentially, mining starts at `x0.2`, and each level adds `x0.1` speed.
- Check that mining XP is granted only for compatible block/tool combinations, with hand breaking applying to any block.
- Check that the statistics panel opens from a configurable keybind and appears in the upper-right corner with bars, current levels, and no displayed boost value.
- Keep findings factual. Avoid proposing implementation details unless the user asks for fixes.
