from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from nichebot.config import NichebotConfig
from nichebot.db import Database
from nichebot.llm import rule_based_insights
from nichebot.models import AppMetadata, AppReview
from nichebot.scoring import score_keyword


def test_config(db_path: Path) -> NichebotConfig:
    return NichebotConfig(
        path=Path("config.yaml"),
        database_path=db_path,
        reports_dir=db_path.parent,
        countries=["US"],
        ios_enabled=True,
        android_enabled=False,
        seed_groups={"productivity": ["adhd planner"]},
        keywords_per_run=1,
        top_apps_per_keyword=10,
        reviews_per_app=10,
        cache_ttl_days=7,
        request_timeout_seconds=5,
        top_opportunities=20,
        strong_review_threshold=50000,
        brand_review_threshold=100000,
        stale_update_days=365,
    )


class ScoringTest(unittest.TestCase):
    def test_empty_results_score_zero(self) -> None:
        with TemporaryDirectory() as tmpdir:
            config = test_config(Path(tmpdir) / "nichebot.sqlite")
            score = score_keyword("unknown niche", [], [], config)

            self.assertEqual(score.score, 0)
            self.assertEqual(score.risks, "no search results collected")

    def test_score_keyword_uses_competition_and_pain(self) -> None:
        with TemporaryDirectory() as tmpdir:
            db = Database(Path(tmpdir) / "nichebot.sqlite")
            config = test_config(db.path)
            run_id = db.create_run(Path("config.yaml"))
            keyword_id = db.upsert_keyword(run_id, "adhd planner", "seed", "productivity")
            app = AppMetadata(
                platform="ios",
                app_id="123",
                bundle_id="com.example",
                name="Simple Routine",
                developer="Example",
                description="Daily premium routine planner",
                rating=4.1,
                reviews_count=500,
                updated_at="2024-01-01T00:00:00Z",
            )
            app_row_id = db.upsert_app(app)
            db.add_search_result(run_id, keyword_id, app_row_id, "ios", "US", 1)
            reviews = [
                AppReview(
                    platform="ios",
                    app_id="123",
                    country="US",
                    rating=2,
                    title="Confusing subscription",
                    content="The subscription is expensive and the routine setup is confusing.",
                )
            ]
            db.add_reviews(reviews)
            db.add_review_insights(run_id, rule_based_insights("123", reviews))

            apps = db.apps_for_keyword(run_id, keyword_id)
            insights = db.insights_for_apps(run_id, ["123"])
            score = score_keyword("adhd planner", apps, insights, config)

            self.assertGreater(score.score, 0)
            self.assertGreater(score.review_pain_score, 0)
            self.assertGreater(score.subscription_fit_score, 35)
            db.close()


if __name__ == "__main__":
    unittest.main()
