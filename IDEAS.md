# IDEAS.md

Loose ideas and notes not yet assigned to a specific task. Write things down here so nothing
gets lost — to be reviewed and possibly moved to `docs/BUG_BACKLOG.md` later.

## Architecture

- Custom Detekt rules module enforcing layer separation (`NoUiToDataImport`: `ui/` must not
  import `data/`). The rule is referenced in `CLAUDE.md` and the code-reviewer agent but does not
  exist — `config/detekt/detekt.yml` has no custom rules. Candidate task for the `architect` agent.

## UI/UX

## Backlog+
- Firebase integration (Crashlytics/Analytics) — add a new `LogTarget` in `core:logging`
- content description
- user name + avatar on settings
- error handling use case in VM
- horizontal orientation fix
- ballistics units toggle
- ballistics fields and button validation