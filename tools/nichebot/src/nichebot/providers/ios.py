from __future__ import annotations

import json
import urllib.error
import urllib.parse
import urllib.request

from nichebot.db import Database
from nichebot.models import AppMetadata, AppReview
from nichebot.providers.base import StoreProvider


ITUNES_SEARCH_URL = "https://itunes.apple.com/search"
ITUNES_REVIEWS_URL = "https://itunes.apple.com/{country}/rss/customerreviews/id={app_id}/sortBy=mostRecent/json"


def parse_itunes_search(body: str) -> list[AppMetadata]:
    payload = json.loads(body)
    apps: list[AppMetadata] = []
    for item in payload.get("results", []):
        if item.get("wrapperType") != "software":
            continue
        description = str(item.get("description") or "")
        price = float(item.get("price") or 0.0)
        has_iap = bool(item.get("offers") or item.get("hasInAppPurchases") or price > 0)
        apps.append(
            AppMetadata(
                platform="ios",
                app_id=str(item.get("trackId") or ""),
                bundle_id=item.get("bundleId"),
                name=str(item.get("trackName") or ""),
                developer=str(item.get("sellerName") or item.get("artistName") or ""),
                description=description,
                rating=float(item.get("averageUserRating") or 0.0),
                reviews_count=int(item.get("userRatingCount") or 0),
                genres=[str(genre) for genre in item.get("genres", [])],
                price=price,
                currency=item.get("currency"),
                has_iap=has_iap,
                updated_at=item.get("currentVersionReleaseDate"),
                url=item.get("trackViewUrl"),
            )
        )
    return [app for app in apps if app.app_id and app.name]


def parse_itunes_reviews(body: str, app_id: str, country: str, limit: int) -> list[AppReview]:
    payload = json.loads(body)
    entries = payload.get("feed", {}).get("entry", [])
    if isinstance(entries, dict):
        entries = [entries]
    reviews: list[AppReview] = []
    for entry in entries:
        if "im:name" in entry and "im:rating" not in entry:
            continue
        rating = entry.get("im:rating", {}).get("label")
        content = entry.get("content", {}).get("label") or ""
        title = entry.get("title", {}).get("label") or ""
        if not content.strip() or not rating:
            continue
        author = entry.get("author", {}).get("name", {}).get("label")
        updated_at = entry.get("updated", {}).get("label")
        reviews.append(
            AppReview(
                platform="ios",
                app_id=app_id,
                country=country,
                rating=int(rating),
                title=title,
                content=content,
                author=author,
                updated_at=updated_at,
            )
        )
        if len(reviews) >= limit:
            break
    return reviews


class IOSStoreProvider(StoreProvider):
    platform = "ios"

    def __init__(self, db: Database, cache_ttl_days: int, timeout_seconds: int) -> None:
        self.db = db
        self.cache_ttl_days = cache_ttl_days
        self.timeout_seconds = timeout_seconds

    def _get(self, source: str, country: str, query: str, url: str) -> str | None:
        cached = self.db.get_cached_response(source, country, query, self.cache_ttl_days)
        if cached is not None:
            return cached

        request = urllib.request.Request(url, headers={"User-Agent": "nichebot/0.1"})
        try:
            with urllib.request.urlopen(request, timeout=self.timeout_seconds) as response:
                body = response.read().decode("utf-8")
                self.db.put_cached_response(source, country, query, response.status, body)
                return body
        except (urllib.error.URLError, TimeoutError, json.JSONDecodeError):
            return None

    def search_apps(self, keyword: str, country: str, limit: int) -> list[AppMetadata]:
        params = urllib.parse.urlencode(
            {
                "term": keyword,
                "country": country.lower(),
                "entity": "software",
                "limit": limit,
            }
        )
        query = f"search:{keyword}:{limit}"
        body = self._get("itunes_search", country, query, f"{ITUNES_SEARCH_URL}?{params}")
        if body is None:
            return []
        try:
            return parse_itunes_search(body)[:limit]
        except (json.JSONDecodeError, TypeError, ValueError):
            return []

    def fetch_reviews(self, app_id: str, country: str, limit: int) -> list[AppReview]:
        if limit <= 0:
            return []
        query = f"reviews:{app_id}:{limit}"
        url = ITUNES_REVIEWS_URL.format(country=country.lower(), app_id=urllib.parse.quote(app_id))
        body = self._get("itunes_reviews", country, query, url)
        if body is None:
            return []
        try:
            return parse_itunes_reviews(body, app_id=app_id, country=country, limit=limit)
        except (json.JSONDecodeError, TypeError, ValueError):
            return []
