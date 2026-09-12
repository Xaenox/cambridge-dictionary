from __future__ import annotations

import json
import os
import urllib.error
import urllib.request
from collections import Counter
from typing import Any

from nichebot.models import AppReview, ReviewInsight


PAIN_KEYWORDS: dict[str, list[str]] = {
    "expensive": ["expensive", "price", "subscription", "paywall", "too much", "charged", "billing"],
    "ads": ["ads", "advert", "pop up", "popup"],
    "crash": ["crash", "bug", "freeze", "broken", "error", "glitch"],
    "sync": ["sync", "icloud", "backup", "restore", "lost data", "data loss"],
    "complicated": ["confusing", "complicated", "hard to use", "cluttered", "too many", "complex"],
    "missing_feature": ["missing", "wish", "doesn't have", "does not have", "need", "please add"],
    "privacy": ["privacy", "tracking", "data", "permission"],
    "outdated": ["outdated", "old", "not updated", "abandoned"],
}


def parse_llm_json(text: str) -> list[dict[str, Any]]:
    try:
        parsed = json.loads(text)
    except json.JSONDecodeError:
        start = text.find("[")
        end = text.rfind("]")
        if start == -1 or end == -1 or end <= start:
            return []
        try:
            parsed = json.loads(text[start : end + 1])
        except json.JSONDecodeError:
            return []
    if isinstance(parsed, dict):
        parsed = parsed.get("insights", [])
    if not isinstance(parsed, list):
        return []
    return [item for item in parsed if isinstance(item, dict)]


def rule_based_insights(app_id: str, reviews: list[AppReview]) -> list[ReviewInsight]:
    counts: Counter[str] = Counter()
    examples: dict[str, str] = {}
    for review in reviews:
        if review.rating > 4:
            continue
        text = f"{review.title} {review.content}".lower()
        for category, needles in PAIN_KEYWORDS.items():
            if any(needle in text for needle in needles):
                counts[category] += 1
                examples.setdefault(category, review.content[:180].strip())

    insights: list[ReviewInsight] = []
    for category, frequency in counts.most_common():
        severity = min(5, max(1, frequency + 1))
        summary = examples.get(category) or category.replace("_", " ")
        insights.append(
            ReviewInsight(
                app_id=app_id,
                category=category,
                severity=severity,
                frequency=frequency,
                summary=summary,
                source="rules",
            )
        )
    return insights


class ReviewAnalyzer:
    def __init__(self, timeout_seconds: int = 20) -> None:
        self.api_key = os.environ.get("OPENAI_API_KEY")
        self.model = os.environ.get("OPENAI_MODEL", "gpt-4.1-mini")
        self.timeout_seconds = timeout_seconds

    def analyze(self, app_id: str, reviews: list[AppReview]) -> list[ReviewInsight]:
        if not reviews:
            return []
        if not self.api_key:
            return rule_based_insights(app_id, reviews)
        llm_result = self._analyze_with_openai(app_id, reviews)
        return llm_result or rule_based_insights(app_id, reviews)

    def _analyze_with_openai(self, app_id: str, reviews: list[AppReview]) -> list[ReviewInsight]:
        review_lines = []
        for review in reviews[:30]:
            review_lines.append(f"- rating={review.rating}; title={review.title}; text={review.content[:500]}")
        prompt = (
            "Classify repeated user pains in app reviews. Return JSON only as an array of objects "
            "with category, severity 1-5, frequency integer, summary. Use categories like "
            "expensive, ads, crash, sync, complicated, missing_feature, privacy, outdated.\n\n"
            + "\n".join(review_lines)
        )
        payload = {
            "model": self.model,
            "input": [
                {"role": "system", "content": "You extract concise product research signals from mobile app reviews."},
                {"role": "user", "content": prompt},
            ],
        }
        request = urllib.request.Request(
            "https://api.openai.com/v1/responses",
            data=json.dumps(payload).encode("utf-8"),
            headers={
                "Authorization": f"Bearer {self.api_key}",
                "Content-Type": "application/json",
                "User-Agent": "nichebot/0.1",
            },
            method="POST",
        )
        try:
            with urllib.request.urlopen(request, timeout=self.timeout_seconds) as response:
                body = json.loads(response.read().decode("utf-8"))
        except (urllib.error.URLError, TimeoutError, json.JSONDecodeError):
            return []

        text = body.get("output_text")
        if not text:
            text_parts: list[str] = []
            for item in body.get("output", []):
                for content in item.get("content", []):
                    if content.get("type") in {"output_text", "text"}:
                        text_parts.append(str(content.get("text", "")))
            text = "\n".join(text_parts)
        insights = []
        for item in parse_llm_json(str(text)):
            try:
                insights.append(
                    ReviewInsight(
                        app_id=app_id,
                        category=str(item.get("category", "other")),
                        severity=max(1, min(5, int(item.get("severity", 1)))),
                        frequency=max(1, int(item.get("frequency", 1))),
                        summary=str(item.get("summary", ""))[:240],
                        source="openai",
                    )
                )
            except (TypeError, ValueError):
                continue
        return insights
