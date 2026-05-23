import unittest

from nichebot.llm import parse_llm_json, rule_based_insights
from nichebot.models import AppReview


class LlmHelpersTest(unittest.TestCase):
    def test_parse_json_array_from_wrapped_text(self) -> None:
        parsed = parse_llm_json('notes\n[{"category":"expensive","severity":4,"frequency":2,"summary":"cost"}]\n')

        self.assertEqual(parsed[0]["category"], "expensive")

    def test_invalid_json_returns_empty_list(self) -> None:
        self.assertEqual(parse_llm_json("not json"), [])

    def test_rule_based_insights_detects_pain(self) -> None:
        reviews = [
            AppReview(
                platform="ios",
                app_id="123",
                country="US",
                rating=2,
                title="Too expensive",
                content="The subscription price is too much and the app is confusing.",
            )
        ]

        insights = rule_based_insights("123", reviews)
        categories = {insight.category for insight in insights}

        self.assertIn("expensive", categories)
        self.assertIn("complicated", categories)


if __name__ == "__main__":
    unittest.main()
