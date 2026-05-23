from __future__ import annotations

from dataclasses import dataclass

from nichebot.config import NichebotConfig
from nichebot.db import Database
from nichebot.llm import ReviewAnalyzer
from nichebot.providers.android import AndroidProviderNotConfigured
from nichebot.providers.base import StoreProvider
from nichebot.providers.ios import IOSStoreProvider
from nichebot.scoring import score_keyword


@dataclass(frozen=True)
class ScanSummary:
    run_id: int
    keywords: int
    search_results: int
    reviews: int
    scores: int


def build_providers(db: Database, config: NichebotConfig) -> list[StoreProvider]:
    providers: list[StoreProvider] = []
    if config.ios_enabled:
        providers.append(IOSStoreProvider(db, config.cache_ttl_days, config.request_timeout_seconds))
    if config.android_enabled:
        providers.append(AndroidProviderNotConfigured())
    return providers


def run_scan(config: NichebotConfig, dry_run: bool = False, only_keyword: str | None = None) -> ScanSummary | None:
    seed_keywords = [only_keyword.lower()] if only_keyword else config.seed_keywords
    if dry_run:
        print("Nichebot dry run")
        print(f"Config: {config.path}")
        print(f"Countries: {', '.join(config.countries)}")
        print(f"iOS enabled: {config.ios_enabled}")
        print(f"Android enabled: {config.android_enabled} (adapter only in v1)")
        print(f"Keywords planned: {len(seed_keywords)}")
        print(f"Top apps per keyword: {config.top_apps_per_keyword}")
        print(f"Reviews per app: {config.reviews_per_app}")
        return None

    db = Database(config.database_path)
    run_id = db.create_run(config.path, notes="single keyword inspect" if only_keyword else "weekly scan")
    analyzer = ReviewAnalyzer(timeout_seconds=config.request_timeout_seconds)
    providers = build_providers(db, config)
    search_results_count = 0
    reviews_count = 0
    scores_count = 0

    try:
        for keyword in seed_keywords:
            group_name = _group_for_keyword(config, keyword)
            keyword_id = db.upsert_keyword(run_id, keyword, source="seed", group_name=group_name)
            for country in config.countries:
                for provider in providers:
                    apps = provider.search_apps(keyword, country, config.top_apps_per_keyword)
                    for rank, app in enumerate(apps, start=1):
                        app_row_id = db.upsert_app(app)
                        db.add_search_result(run_id, keyword_id, app_row_id, app.platform, country, rank)
                        search_results_count += 1
                        if rank <= 5 and config.reviews_per_app > 0:
                            reviews = provider.fetch_reviews(app.app_id, country, config.reviews_per_app)
                            db.add_reviews(reviews)
                            reviews_count += len(reviews)
                            insights = analyzer.analyze(app.app_id, reviews)
                            db.add_review_insights(run_id, insights)

        for keyword_row in db.keyword_rows(run_id):
            apps = db.apps_for_keyword(run_id, int(keyword_row["id"]))
            app_ids = sorted({str(app["app_id"]) for app in apps})
            insights = db.insights_for_apps(run_id, app_ids)
            score = score_keyword(str(keyword_row["keyword"]), apps, insights, config)
            db.add_niche_score(run_id, int(keyword_row["id"]), score)
            scores_count += 1

        db.finish_run(run_id, "completed")
        return ScanSummary(
            run_id=run_id,
            keywords=len(seed_keywords),
            search_results=search_results_count,
            reviews=reviews_count,
            scores=scores_count,
        )
    except Exception as error:
        db.finish_run(run_id, "failed", notes=str(error))
        raise
    finally:
        db.close()


def _group_for_keyword(config: NichebotConfig, keyword: str) -> str | None:
    for group_name, keywords in config.seed_groups.items():
        if keyword in {item.lower() for item in keywords}:
            return group_name
    return None
