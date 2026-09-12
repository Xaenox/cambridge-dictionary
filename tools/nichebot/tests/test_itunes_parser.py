from pathlib import Path
import unittest

from nichebot.providers.ios import parse_itunes_search


class ItunesParserTest(unittest.TestCase):
    def test_parse_search_results(self) -> None:
        body = Path(__file__).parent.joinpath("fixtures/itunes_search.json").read_text(encoding="utf-8")

        apps = parse_itunes_search(body)

        self.assertEqual(len(apps), 2)
        self.assertEqual(apps[0].app_id, "123")
        self.assertEqual(apps[0].name, "ADHD Daily Planner")
        self.assertEqual(apps[1].developer, "Focus Inc")
        self.assertTrue(apps[1].has_iap)


if __name__ == "__main__":
    unittest.main()
