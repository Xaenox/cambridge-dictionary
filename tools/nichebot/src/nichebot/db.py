from __future__ import annotations

import json
import sqlite3
from contextlib import contextmanager
from datetime import UTC, datetime, timedelta
from pathlib import Path
from typing import Any, Iterator

from nichebot.models import AppMetadata, AppReview, NicheScore, ReviewInsight


SCHEMA = """
PRAGMA journal_mode=WAL;

CREATE TABLE IF NOT EXISTS runs (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  started_at TEXT NOT NULL,
  finished_at TEXT,
  status TEXT NOT NULL,
  config_path TEXT,
  notes TEXT
);

CREATE TABLE IF NOT EXISTS keywords (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  run_id INTEGER NOT NULL,
  keyword TEXT NOT NULL,
  source TEXT NOT NULL,
  group_name TEXT,
  UNIQUE(run_id, keyword)
);

CREATE TABLE IF NOT EXISTS apps (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  platform TEXT NOT NULL,
  app_id TEXT NOT NULL,
  bundle_id TEXT,
  name TEXT NOT NULL,
  developer TEXT,
  description TEXT,
  rating REAL,
  reviews_count INTEGER,
  genres_json TEXT,
  price REAL,
  currency TEXT,
  has_iap INTEGER,
  updated_at TEXT,
  url TEXT,
  last_seen_at TEXT NOT NULL,
  UNIQUE(platform, app_id)
);

CREATE TABLE IF NOT EXISTS search_results (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  run_id INTEGER NOT NULL,
  keyword_id INTEGER NOT NULL,
  app_row_id INTEGER NOT NULL,
  platform TEXT NOT NULL,
  country TEXT NOT NULL,
  rank INTEGER NOT NULL,
  captured_at TEXT NOT NULL,
  UNIQUE(run_id, keyword_id, app_row_id, country, platform)
);

CREATE TABLE IF NOT EXISTS reviews (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  platform TEXT NOT NULL,
  app_id TEXT NOT NULL,
  country TEXT NOT NULL,
  rating INTEGER NOT NULL,
  title TEXT,
  content TEXT NOT NULL,
  author TEXT,
  updated_at TEXT,
  captured_at TEXT NOT NULL,
  UNIQUE(platform, app_id, country, title, content)
);

CREATE TABLE IF NOT EXISTS review_insights (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  run_id INTEGER NOT NULL,
  app_id TEXT NOT NULL,
  category TEXT NOT NULL,
  severity INTEGER NOT NULL,
  frequency INTEGER NOT NULL,
  summary TEXT NOT NULL,
  source TEXT NOT NULL,
  UNIQUE(run_id, app_id, category, summary)
);

CREATE TABLE IF NOT EXISTS niche_scores (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  run_id INTEGER NOT NULL,
  keyword_id INTEGER NOT NULL,
  score REAL NOT NULL,
  demand_score REAL NOT NULL,
  weak_competition_score REAL NOT NULL,
  review_pain_score REAL NOT NULL,
  subscription_fit_score REAL NOT NULL,
  brand_penalty REAL NOT NULL,
  top_apps_json TEXT NOT NULL,
  pain_summary TEXT NOT NULL,
  positioning TEXT NOT NULL,
  risks TEXT NOT NULL,
  created_at TEXT NOT NULL,
  UNIQUE(run_id, keyword_id)
);

CREATE TABLE IF NOT EXISTS response_cache (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  source TEXT NOT NULL,
  country TEXT NOT NULL,
  query TEXT NOT NULL,
  status_code INTEGER NOT NULL,
  body TEXT NOT NULL,
  created_at TEXT NOT NULL,
  UNIQUE(source, country, query)
);
"""


def utc_now() -> str:
    return datetime.now(UTC).replace(microsecond=0).isoformat()


class Database:
    def __init__(self, path: Path) -> None:
        self.path = path
        self.path.parent.mkdir(parents=True, exist_ok=True)
        self.connection = sqlite3.connect(self.path)
        self.connection.row_factory = sqlite3.Row
        self.connection.executescript(SCHEMA)

    @contextmanager
    def transaction(self) -> Iterator[sqlite3.Connection]:
        try:
            yield self.connection
            self.connection.commit()
        except Exception:
            self.connection.rollback()
            raise

    def close(self) -> None:
        self.connection.close()

    def create_run(self, config_path: Path, notes: str = "") -> int:
        with self.transaction() as conn:
            cursor = conn.execute(
                "INSERT INTO runs(started_at, status, config_path, notes) VALUES (?, ?, ?, ?)",
                (utc_now(), "running", str(config_path), notes),
            )
            return int(cursor.lastrowid)

    def finish_run(self, run_id: int, status: str, notes: str = "") -> None:
        with self.transaction() as conn:
            conn.execute(
                "UPDATE runs SET finished_at = ?, status = ?, notes = ? WHERE id = ?",
                (utc_now(), status, notes, run_id),
            )

    def latest_run_id(self) -> int | None:
        row = self.connection.execute("SELECT id FROM runs ORDER BY id DESC LIMIT 1").fetchone()
        return int(row["id"]) if row else None

    def upsert_keyword(self, run_id: int, keyword: str, source: str, group_name: str | None) -> int:
        with self.transaction() as conn:
            conn.execute(
                "INSERT OR IGNORE INTO keywords(run_id, keyword, source, group_name) VALUES (?, ?, ?, ?)",
                (run_id, keyword, source, group_name),
            )
            row = conn.execute(
                "SELECT id FROM keywords WHERE run_id = ? AND keyword = ?",
                (run_id, keyword),
            ).fetchone()
            return int(row["id"])

    def upsert_app(self, app: AppMetadata) -> int:
        with self.transaction() as conn:
            conn.execute(
                """
                INSERT INTO apps(
                  platform, app_id, bundle_id, name, developer, description, rating,
                  reviews_count, genres_json, price, currency, has_iap, updated_at, url, last_seen_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(platform, app_id) DO UPDATE SET
                  bundle_id=excluded.bundle_id,
                  name=excluded.name,
                  developer=excluded.developer,
                  description=excluded.description,
                  rating=excluded.rating,
                  reviews_count=excluded.reviews_count,
                  genres_json=excluded.genres_json,
                  price=excluded.price,
                  currency=excluded.currency,
                  has_iap=excluded.has_iap,
                  updated_at=excluded.updated_at,
                  url=excluded.url,
                  last_seen_at=excluded.last_seen_at
                """,
                (
                    app.platform,
                    app.app_id,
                    app.bundle_id,
                    app.name,
                    app.developer,
                    app.description,
                    app.rating,
                    app.reviews_count,
                    json.dumps(app.genres),
                    app.price,
                    app.currency,
                    1 if app.has_iap else 0,
                    app.updated_at,
                    app.url,
                    utc_now(),
                ),
            )
            row = conn.execute(
                "SELECT id FROM apps WHERE platform = ? AND app_id = ?",
                (app.platform, app.app_id),
            ).fetchone()
            return int(row["id"])

    def add_search_result(
        self,
        run_id: int,
        keyword_id: int,
        app_row_id: int,
        platform: str,
        country: str,
        rank: int,
    ) -> None:
        with self.transaction() as conn:
            conn.execute(
                """
                INSERT OR IGNORE INTO search_results(
                  run_id, keyword_id, app_row_id, platform, country, rank, captured_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                (run_id, keyword_id, app_row_id, platform, country, rank, utc_now()),
            )

    def add_reviews(self, reviews: list[AppReview]) -> None:
        if not reviews:
            return
        with self.transaction() as conn:
            conn.executemany(
                """
                INSERT OR IGNORE INTO reviews(
                  platform, app_id, country, rating, title, content, author, updated_at, captured_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                [
                    (
                        review.platform,
                        review.app_id,
                        review.country,
                        review.rating,
                        review.title,
                        review.content,
                        review.author,
                        review.updated_at,
                        utc_now(),
                    )
                    for review in reviews
                ],
            )

    def add_review_insights(self, run_id: int, insights: list[ReviewInsight]) -> None:
        if not insights:
            return
        with self.transaction() as conn:
            conn.executemany(
                """
                INSERT OR IGNORE INTO review_insights(
                  run_id, app_id, category, severity, frequency, summary, source
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                [
                    (
                        run_id,
                        insight.app_id,
                        insight.category,
                        insight.severity,
                        insight.frequency,
                        insight.summary,
                        insight.source,
                    )
                    for insight in insights
                ],
            )

    def add_niche_score(self, run_id: int, keyword_id: int, score: NicheScore) -> None:
        with self.transaction() as conn:
            conn.execute(
                """
                INSERT INTO niche_scores(
                  run_id, keyword_id, score, demand_score, weak_competition_score,
                  review_pain_score, subscription_fit_score, brand_penalty, top_apps_json,
                  pain_summary, positioning, risks, created_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(run_id, keyword_id) DO UPDATE SET
                  score=excluded.score,
                  demand_score=excluded.demand_score,
                  weak_competition_score=excluded.weak_competition_score,
                  review_pain_score=excluded.review_pain_score,
                  subscription_fit_score=excluded.subscription_fit_score,
                  brand_penalty=excluded.brand_penalty,
                  top_apps_json=excluded.top_apps_json,
                  pain_summary=excluded.pain_summary,
                  positioning=excluded.positioning,
                  risks=excluded.risks,
                  created_at=excluded.created_at
                """,
                (
                    run_id,
                    keyword_id,
                    score.score,
                    score.demand_score,
                    score.weak_competition_score,
                    score.review_pain_score,
                    score.subscription_fit_score,
                    score.brand_penalty,
                    json.dumps(score.top_apps),
                    score.pain_summary,
                    score.positioning,
                    score.risks,
                    utc_now(),
                ),
            )

    def get_cached_response(self, source: str, country: str, query: str, ttl_days: int) -> str | None:
        row = self.connection.execute(
            """
            SELECT body, created_at FROM response_cache
            WHERE source = ? AND country = ? AND query = ?
            """,
            (source, country, query),
        ).fetchone()
        if not row:
            return None
        created_at = datetime.fromisoformat(row["created_at"])
        if created_at < datetime.now(UTC) - timedelta(days=ttl_days):
            return None
        return str(row["body"])

    def put_cached_response(self, source: str, country: str, query: str, status_code: int, body: str) -> None:
        with self.transaction() as conn:
            conn.execute(
                """
                INSERT INTO response_cache(source, country, query, status_code, body, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(source, country, query) DO UPDATE SET
                  status_code=excluded.status_code,
                  body=excluded.body,
                  created_at=excluded.created_at
                """,
                (source, country, query, status_code, body, utc_now()),
            )

    def keyword_rows(self, run_id: int) -> list[sqlite3.Row]:
        return list(
            self.connection.execute(
                "SELECT id, keyword, group_name FROM keywords WHERE run_id = ? ORDER BY id",
                (run_id,),
            )
        )

    def apps_for_keyword(self, run_id: int, keyword_id: int) -> list[sqlite3.Row]:
        return list(
            self.connection.execute(
                """
                SELECT a.*, sr.country, sr.rank
                FROM search_results sr
                JOIN apps a ON a.id = sr.app_row_id
                WHERE sr.run_id = ? AND sr.keyword_id = ?
                ORDER BY sr.rank ASC, a.reviews_count DESC
                """,
                (run_id, keyword_id),
            )
        )

    def insights_for_apps(self, run_id: int, app_ids: list[str]) -> list[sqlite3.Row]:
        if not app_ids:
            return []
        placeholders = ",".join("?" for _ in app_ids)
        return list(
            self.connection.execute(
                f"""
                SELECT * FROM review_insights
                WHERE run_id = ? AND app_id IN ({placeholders})
                """,
                [run_id, *app_ids],
            )
        )

    def reviews_for_app(self, app_id: str, platform: str) -> list[sqlite3.Row]:
        return list(
            self.connection.execute(
                """
                SELECT * FROM reviews
                WHERE app_id = ? AND platform = ?
                ORDER BY captured_at DESC
                """,
                (app_id, platform),
            )
        )

    def scores_for_run(self, run_id: int) -> list[sqlite3.Row]:
        return list(
            self.connection.execute(
                """
                SELECT ns.*, k.keyword, k.group_name
                FROM niche_scores ns
                JOIN keywords k ON k.id = ns.keyword_id
                WHERE ns.run_id = ?
                ORDER BY ns.score DESC
                """,
                (run_id,),
            )
        )
