---
paths:
  - "CLAUDE.md"
  - ".mcp.json"
  - ".github/copilot-instructions.md"
  - ".claude/rules/**"
  - ".claude/skills/**"
  - ".claude/agents/**"
  - "REVIEW.md"
  - "review-checklist.md"
description: Coding-agent config committed to zk or zkcml must hold on a teammate's fresh clone
---

# Agent config

Committed agent config is `CLAUDE.md`, `.github/copilot-instructions.md`, `.mcp.json`,
`REVIEW.md` with the `review-checklist.md` it imports, and the tracked `.claude/rules/`,
`.claude/skills/` and `.claude/agents/` in zk, and `CLAUDE.md` and
`.github/copilot-instructions.md` in zkcml.

- Every contributor's agent obeys it, so each line must hold, and help, on a teammate's fresh
  clone. Personal workflow (habits, progress logs, harness state, a server one person keeps
  running, one incident's lesson) goes to the gitignored `CLAUDE.local.md` or `~/.claude/`;
  working records go to the gitignored `tasks/`. Repo-defined facts (a build port, the
  directory layout, a test tag) belong in the committed config.
- No personal or absolute home path (`/Users/…`, `/home/…`, `C:\…`, `~/…`, `$HOME/…`): use a
  repo-relative path, `git rev-parse --show-toplevel`, or an environment variable with no
  personal default, as `.mcp.json` does. A sibling written `../zkcml/` is fine, as are
  standard tool dirs (`~/.gradle`, `~/.m2`, `~/.npm`) and placeholder users (`/Users/<you>/`).
- Every script, doc, path, skill (`.claude/skills/<name>/SKILL.md`), agent
  (`.claude/agents/<name>.md`), Gradle task and npm script the config names exists at the
  commit. A gitignored or untracked target (`docs/`, `tasks/`, `CLAUDE.local.md`) counts as
  absent, and so does a skill or agent installed per machine. Fine: a Claude Code
  built-in agent (`general-purpose`, `Explore`, `Plan`, spelled as Claude Code spells them), a
  target the build generates, one the config's own steps create (the theme agents'
  `tasks/harness/` files), and one the same change adds. Check `../zkcml/` paths in that
  checkout, and the MCP commands in `.mcp.json`.
