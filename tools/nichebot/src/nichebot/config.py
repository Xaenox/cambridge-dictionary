from __future__ import annotations

from dataclasses import dataclass
from pathlib import Path
from typing import Any


def _parse_scalar(value: str) -> Any:
    value = value.strip()
    if value == "":
        return {}
    if value.startswith("[") and value.endswith("]"):
        inner = value[1:-1].strip()
        if not inner:
            return []
        return [_parse_scalar(item.strip()) for item in inner.split(",")]
    if value.lower() in {"true", "false"}:
        return value.lower() == "true"
    if value.lower() in {"null", "none"}:
        return None
    try:
        return int(value)
    except ValueError:
        pass
    try:
        return float(value)
    except ValueError:
        pass
    return value.strip("\"'")


def parse_simple_yaml(path: Path) -> dict[str, Any]:
    """Parse the small YAML subset used by config.yaml without runtime deps."""
    root: dict[str, Any] = {}
    stack: list[tuple[int, dict[str, Any]]] = [(-1, root)]

    for raw_line in path.read_text(encoding="utf-8").splitlines():
        line = raw_line.split("#", 1)[0].rstrip()
        if not line.strip():
            continue
        indent = len(line) - len(line.lstrip(" "))
        stripped = line.strip()
        if ":" not in stripped:
            raise ValueError(f"Unsupported config line: {raw_line}")
        key, value = stripped.split(":", 1)
        key = key.strip()
        parsed = _parse_scalar(value)

        while stack and indent <= stack[-1][0]:
            stack.pop()
        parent = stack[-1][1]
        parent[key] = parsed
        if isinstance(parsed, dict):
            stack.append((indent, parsed))

    return root


@dataclass(frozen=True)
class NichebotConfig:
    path: Path
    database_path: Path
    reports_dir: Path
    countries: list[str]
    ios_enabled: bool
    android_enabled: bool
    seed_groups: dict[str, list[str]]
    keywords_per_run: int
    top_apps_per_keyword: int
    reviews_per_app: int
    cache_ttl_days: int
    request_timeout_seconds: int
    top_opportunities: int
    strong_review_threshold: int
    brand_review_threshold: int
    stale_update_days: int

    @property
    def seed_keywords(self) -> list[str]:
        seen: set[str] = set()
        keywords: list[str] = []
        for group_keywords in self.seed_groups.values():
            for keyword in group_keywords:
                normalized = keyword.strip().lower()
                if normalized and normalized not in seen:
                    seen.add(normalized)
                    keywords.append(normalized)
        return keywords[: self.keywords_per_run]


def load_config(path: str | Path | None = None) -> NichebotConfig:
    default_path = Path(__file__).resolve().parents[2] / "config.yaml"
    config_path = Path(path) if path else default_path
    data = parse_simple_yaml(config_path)

    storage = data.get("storage", {})
    platforms = data.get("platforms", {})
    limits = data.get("limits", {})
    scoring = data.get("scoring", {})
    seed_groups = data.get("seed_groups", {})

    if not isinstance(seed_groups, dict) or not seed_groups:
        raise ValueError("config.yaml must define seed_groups")

    return NichebotConfig(
        path=config_path,
        database_path=Path(storage.get("database_path", "tools/nichebot/data/nichebot.sqlite")),
        reports_dir=Path(storage.get("reports_dir", "reports/nichebot")),
        countries=[str(country).upper() for country in data.get("countries", ["US"])],
        ios_enabled=bool(platforms.get("ios_enabled", True)),
        android_enabled=bool(platforms.get("android_enabled", False)),
        seed_groups={str(k): [str(item) for item in v] for k, v in seed_groups.items()},
        keywords_per_run=int(limits.get("keywords_per_run", 80)),
        top_apps_per_keyword=int(limits.get("top_apps_per_keyword", 20)),
        reviews_per_app=int(limits.get("reviews_per_app", 20)),
        cache_ttl_days=int(limits.get("cache_ttl_days", 7)),
        request_timeout_seconds=int(limits.get("request_timeout_seconds", 20)),
        top_opportunities=int(scoring.get("top_opportunities", 20)),
        strong_review_threshold=int(scoring.get("strong_review_threshold", 50_000)),
        brand_review_threshold=int(scoring.get("brand_review_threshold", 100_000)),
        stale_update_days=int(scoring.get("stale_update_days", 365)),
    )
