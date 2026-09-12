from __future__ import annotations

import argparse
from pathlib import Path

from nichebot.config import load_config
from nichebot.db import Database
from nichebot.llm import rule_based_insights
from nichebot.models import AppMetadata, AppReview
from nichebot.reporting import generate_report
from nichebot.runner import run_scan
from nichebot.scoring import score_keyword


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(prog="nichebot", description="Organic subscription app niche research CLI.")
    parser.add_argument("--config", default=None, help="Path to config.yaml")
    subparsers = parser.add_subparsers(dest="command", required=True)

    scan_parser = subparsers.add_parser("scan", help="Run a full niche scan")
    scan_parser.add_argument("--config", default=None, help="Path to config.yaml")
    scan_parser.add_argument("--dry-run", action="store_true", help="Validate config and print planned work")

    report_parser = subparsers.add_parser("report", help="Generate Markdown/CSV report for a run")
    report_parser.add_argument("--config", default=None, help="Path to config.yaml")
    report_parser.add_argument("--run-id", default="latest", help="Run id or 'latest'")

    inspect_parser = subparsers.add_parser("inspect", help="Quick scan for one keyword")
    inspect_parser.add_argument("--config", default=None, help="Path to config.yaml")
    inspect_parser.add_argument("--keyword", required=True, help="Keyword to inspect")

    args = parser.parse_args(argv)
    config = load_config(args.config)

    if args.command == "scan":
        summary = run_scan(config, dry_run=args.dry_run)
        if summary:
            print(
                f"Run {summary.run_id} completed: "
                f"{summary.keywords} keywords, {summary.search_results} results, "
                f"{summary.reviews} reviews, {summary.scores} scores"
            )
            markdown_path, csv_path = _generate_for_run(config, summary.run_id)
            print(f"Report: {markdown_path}")
            print(f"CSV: {csv_path}")
        return 0

    if args.command == "report":
        run_id = _create_fixture_run(config) if args.run_id == "fixture" else _resolve_run_id(config.database_path, args.run_id)
        markdown_path, csv_path = _generate_for_run(config, run_id)
        print(f"Report: {markdown_path}")
        print(f"CSV: {csv_path}")
        return 0

    if args.command == "inspect":
        summary = run_scan(config, dry_run=False, only_keyword=args.keyword)
        if not summary:
            return 1
        markdown_path, csv_path = _generate_for_run(config, summary.run_id)
        print(
            f"Inspect run {summary.run_id} completed for '{args.keyword}': "
            f"{summary.search_results} results, {summary.reviews} reviews"
        )
        print(f"Report: {markdown_path}")
        print(f"CSV: {csv_path}")
        return 0

    return 1


def _resolve_run_id(database_path: Path, value: str) -> int:
    db = Database(database_path)
    try:
        if value == "latest":
            run_id = db.latest_run_id()
            if run_id is None:
                raise SystemExit("No nichebot runs found")
            return run_id
        return int(value)
    finally:
        db.close()


def _create_fixture_run(config) -> int:
    db = Database(config.database_path)
    try:
        run_id = db.create_run(config.path, notes="fixture report smoke test")
        keyword_id = db.upsert_keyword(run_id, "adhd planner", "fixture", "productivity")
        apps = [
            AppMetadata(
                platform="ios",
                app_id="fixture-1",
                bundle_id="com.fixture.adhd",
                name="ADHD Daily Planner",
                developer="Fixture Studio",
                description="Simple daily routine planner with premium reminders.",
                rating=4.2,
                reviews_count=2400,
                updated_at="2026-01-01T00:00:00Z",
            ),
            AppMetadata(
                platform="ios",
                app_id="fixture-2",
                bundle_id="com.fixture.focus",
                name="Focus Routine Pro",
                developer="Fixture Studio",
                description="Routine, habit, and focus planner with subscription features.",
                rating=4.7,
                reviews_count=80000,
                updated_at="2025-01-01T00:00:00Z",
            ),
        ]
        for rank, app in enumerate(apps, start=1):
            app_row_id = db.upsert_app(app)
            db.add_search_result(run_id, keyword_id, app_row_id, app.platform, "US", rank)
        reviews = [
            AppReview(
                platform="ios",
                app_id="fixture-1",
                country="US",
                rating=2,
                title="Too expensive",
                content="The subscription is expensive and the setup is confusing.",
            )
        ]
        db.add_reviews(reviews)
        db.add_review_insights(run_id, rule_based_insights("fixture-1", reviews))
        rows = db.apps_for_keyword(run_id, keyword_id)
        insights = db.insights_for_apps(run_id, ["fixture-1", "fixture-2"])
        score = score_keyword("adhd planner", rows, insights, config)
        db.add_niche_score(run_id, keyword_id, score)
        db.finish_run(run_id, "completed", notes="fixture report smoke test")
        return run_id
    finally:
        db.close()


def _generate_for_run(config, run_id: int):
    db = Database(config.database_path)
    try:
        return generate_report(db, config, run_id)
    finally:
        db.close()
