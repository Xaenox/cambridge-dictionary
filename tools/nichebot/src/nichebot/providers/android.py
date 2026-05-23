from __future__ import annotations

from nichebot.models import AppMetadata, AppReview
from nichebot.providers.base import StoreProvider


class AndroidProviderNotConfigured(StoreProvider):
    platform = "android"

    def search_apps(self, keyword: str, country: str, limit: int) -> list[AppMetadata]:
        return []

    def fetch_reviews(self, app_id: str, country: str, limit: int) -> list[AppReview]:
        return []
