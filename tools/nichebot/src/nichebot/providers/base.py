from __future__ import annotations

from abc import ABC, abstractmethod

from nichebot.models import AppMetadata, AppReview


class StoreProvider(ABC):
    platform: str

    @abstractmethod
    def search_apps(self, keyword: str, country: str, limit: int) -> list[AppMetadata]:
        raise NotImplementedError

    @abstractmethod
    def fetch_reviews(self, app_id: str, country: str, limit: int) -> list[AppReview]:
        raise NotImplementedError
