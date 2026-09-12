# Nichebot

Sidecar CLI for finding organic-first subscription app niches. V1 is free-first: it scans iOS App Store public data, stores results in SQLite, scores opportunities, and writes Markdown/CSV reports. Android, Google Ads, and OpenAI are optional/pluggable paths and do not block a scan.

## Commands

```bash
uv run --project tools/nichebot nichebot scan --config tools/nichebot/config.yaml
uv run --project tools/nichebot nichebot report --run-id latest
uv run --project tools/nichebot nichebot inspect --keyword "adhd planner"
```

Use `--dry-run` to validate config without writing data:

```bash
uv run --project tools/nichebot nichebot scan --dry-run
```

Generate a fixture report without network access:

```bash
uv run --project tools/nichebot nichebot report --run-id fixture
```

## Optional Environment

- `OPENAI_API_KEY`: enables LLM review classification. Without it, rule-based review mining is used.
- `OPENAI_MODEL`: optional model override, default `gpt-4.1-mini`.

Generated DB and reports are ignored by git.
