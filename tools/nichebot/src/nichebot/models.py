from __future__ import annotations

from dataclasses import dataclass, field


@dataclass(frozen=True)
class AppMetadata:
    platform: str
    app_id: str
    bundle_id: str | None
    name: str
    developer: str
    description: str
    rating: float
    reviews_count: int
    genres: list[str] = field(default_factory=list)
    price: float = 0.0
    currency: str | None = None
    has_iap: bool = False
    updated_at: str | None = None
    url: str | None = None


@dataclass(frozen=True)
class AppReview:
    platform: str
    app_id: str
    country: str
    rating: int
    title: str
    content: str
    author: str | None = None
    updated_at: str | None = None


@dataclass(frozen=True)
class ReviewInsight:
    app_id: str
    category: str
    severity: int
    frequency: int
    summary: str
    source: str


@dataclass(frozen=True)
class NicheScore:
    keyword: str
    score: float
    demand_score: float
    weak_competition_score: float
    review_pain_score: float
    subscription_fit_score: float
    brand_penalty: float
    top_apps: list[str]
    pain_summary: str
    positioning: str
    risks: str
