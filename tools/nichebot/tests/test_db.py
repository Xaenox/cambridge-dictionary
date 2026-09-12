from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from nichebot.db import Database
from nichebot.models import AppMetadata, AppReview


class DatabaseTest(unittest.TestCase):
    def test_upsert_and_read_keyword_apps_reviews(self) -> None:
        with TemporaryDirectory() as tmpdir:
            db = Database(Path(tmpdir) / "nichebot.sqlite")
            run_id = db.create_run(Path("config.yaml"))
            keyword_id = db.upsert_keyword(run_id, "adhd planner", "seed", "productivity")
            app_row_id = db.upsert_app(
                AppMetadata(
                    platform="ios",
                    app_id="123",
                    bundle_id="com.example",
                    name="ADHD Daily Planner",
                    developer="Example",
                    description="Daily planner",
                    rating=4.2,
                    reviews_count=100,
                )
            )
            db.add_search_result(run_id, keyword_id, app_row_id, "ios", "US", 1)
            db.add_reviews(
                [
                    AppReview(
                        platform="ios",
                        app_id="123",
                        country="US",
                        rating=2,
                        title="Buggy",
                        content="It crashes",
                    )
                ]
            )

            apps = db.apps_for_keyword(run_id, keyword_id)
            reviews = db.reviews_for_app("123", "ios")

            self.assertEqual(len(apps), 1)
            self.assertEqual(apps[0]["name"], "ADHD Daily Planner")
            self.assertEqual(len(reviews), 1)
            db.close()


if __name__ == "__main__":
    unittest.main()
