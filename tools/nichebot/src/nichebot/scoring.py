from __future__ import annotations

import json
import math
from collections import Counter
from datetime import UTC, datetime
from sqlite3 import Row

from nichebot.config import NichebotConfig
from nichebot.keywords import extract_keyword_signals
from nichebot.models import NicheScore


SUBSCRIPTION_TERMS = {
    "daily",
    "habit",
    "planner",
    "tracker",
    "learning",
    "study",
    "sleep",
    "fitness",
    "budget",
    "invoice",
    "scan",
    "routine",
    "meditation",
    "meal",
    "baby",
    "subscription",
    "premium",
}


def clamp(value: float, low: float = 0.0, high: float = 100.0) -> float:
    return max(low, min(high, value))


def _parse_updated_age_days(updated_at: str | None) -> int | None:
    if not updated_at:
        return None
    try:
        parsed = datetime.fromisoformat(updated_at.replace("Z", "+00:00"))
    except ValueError:
        return None
    return (datetime.now(UTC) - parsed).days


def score_keyword(keyword: str, apps: list[Row], insights: list[Row], config: NichebotConfig) -> NicheScore:
    unique_apps: dict[str, Row] = {}
    countries: set[str] = set()
    for app in apps:
        unique_apps.setdefault(str(app["app_id"]), app)
        countries.add(str(app["country"]))

    app_rows = list(unique_apps.values())
    if not app_rows:
        return NicheScore(
            keyword=keyword,
            score=0.0,
            demand_score=0.0,
            weak_competition_score=0.0,
            review_pain_score=0.0,
            subscription_fit_score=0.0,
            brand_penalty=0.0,
            top_apps=[],
            pain_summary="No apps found",
            positioning=f"Validate whether '{keyword}' has enough App Store demand before building",
            risks="no search results collected",
        )

    result_count = len(apps)
    expected_results = max(1, len(config.countries) * config.top_apps_per_keyword)
    texts = [f"{app['name']} {app['description'] or ''}" for app in app_rows]
    expansion_signals = extract_keyword_signals(keyword, texts, limit=10)
    demand_score = clamp((result_count / expected_results) * 80 + len(expansion_signals) * 2)

    review_counts = [int(app["reviews_count"] or 0) for app in app_rows]
    avg_log_reviews = sum(math.log10(count + 1) for count in review_counts) / max(1, len(review_counts))
    low_pressure_score = 100 - clamp((avg_log_reviews / math.log10(config.strong_review_threshold + 1)) * 100)
    exact_matches = sum(1 for app in app_rows[:10] if keyword.lower() in str(app["name"]).lower())
    stale_apps = sum(
        1
        for app in app_rows[:10]
        if (_parse_updated_age_days(app["updated_at"]) or 0) > config.stale_update_days
    )
    weak_competition_score = clamp(low_pressure_score + stale_apps * 4 - exact_matches * 5)

    pain_counter: Counter[str] = Counter()
    pain_weight = 0
    pain_examples: list[str] = []
    for insight in insights:
        category = str(insight["category"])
        frequency = int(insight["frequency"] or 1)
        severity = int(insight["severity"] or 1)
        pain_counter[category] += frequency
        pain_weight += frequency * severity
        if insight["summary"] and len(pain_examples) < 4:
            pain_examples.append(str(insight["summary"]))
    review_pain_score = clamp(pain_weight * 4)

    keyword_terms = set(keyword.lower().split())
    subscription_hits = len(keyword_terms & SUBSCRIPTION_TERMS)
    metadata_subscription_hits = sum(
        1
        for text in texts[:10]
        if any(term in text.lower() for term in ["subscription", "premium", "unlimited", "daily", "pro"])
    )
    paid_or_iap_hits = sum(1 for app in app_rows[:10] if float(app["price"] or 0) > 0 or int(app["has_iap"] or 0) == 1)
    subscription_fit_score = clamp(35 + subscription_hits * 12 + metadata_subscription_hits * 4 + paid_or_iap_hits * 5)

    dominant_apps = sum(1 for app in app_rows[:10] if int(app["reviews_count"] or 0) >= config.brand_review_threshold)
    high_quality_apps = sum(
        1
        for app in app_rows[:10]
        if int(app["reviews_count"] or 0) >= config.strong_review_threshold and float(app["rating"] or 0) >= 4.6
    )
    brand_penalty = clamp(dominant_apps * 12 + high_quality_apps * 8)

    score = clamp(
        demand_score * 0.22
        + weak_competition_score * 0.28
        + review_pain_score * 0.22
        + subscription_fit_score * 0.20
        - brand_penalty * 0.20
        + 8
    )

    top_apps = [str(app["name"]) for app in app_rows[:5]]
    pain_summary = ", ".join(f"{name} ({count})" for name, count in pain_counter.most_common(4))
    if not pain_summary:
        pain_summary = "No repeated review pains found yet"
    positioning = f"Simple {keyword} for people who want a focused, recurring workflow"
    risks = []
    if brand_penalty >= 30:
        risks.append("brand-dominated results")
    if review_pain_score < 20:
        risks.append("weak review-pain signal")
    if weak_competition_score < 35:
        risks.append("strong incumbents")
    if len(countries) < max(1, len(config.countries) // 2):
        risks.append("limited country coverage")
    if not risks:
        risks.append("validate willingness-to-pay before build")

    return NicheScore(
        keyword=keyword,
        score=round(score, 1),
        demand_score=round(demand_score, 1),
        weak_competition_score=round(weak_competition_score, 1),
        review_pain_score=round(review_pain_score, 1),
        subscription_fit_score=round(subscription_fit_score, 1),
        brand_penalty=round(brand_penalty, 1),
        top_apps=top_apps,
        pain_summary=pain_summary,
        positioning=positioning,
        risks=", ".join(risks),
    )


def score_from_report_row(row: Row) -> NicheScore:
    return NicheScore(
        keyword=str(row["keyword"]),
        score=float(row["score"]),
        demand_score=float(row["demand_score"]),
        weak_competition_score=float(row["weak_competition_score"]),
        review_pain_score=float(row["review_pain_score"]),
        subscription_fit_score=float(row["subscription_fit_score"]),
        brand_penalty=float(row["brand_penalty"]),
        top_apps=[str(item) for item in json.loads(row["top_apps_json"])],
        pain_summary=str(row["pain_summary"]),
        positioning=str(row["positioning"]),
        risks=str(row["risks"]),
    )
