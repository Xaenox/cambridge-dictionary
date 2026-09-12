from __future__ import annotations

import re
from collections import Counter


STOPWORDS = {
    "app",
    "apps",
    "the",
    "and",
    "for",
    "with",
    "your",
    "you",
    "free",
    "best",
    "pro",
    "plus",
    "premium",
    "tracker",
    "planner",
}


def extract_keyword_signals(seed: str, texts: list[str], limit: int = 12) -> list[str]:
    seed_terms = set(re.findall(r"[a-z0-9]+", seed.lower()))
    counter: Counter[str] = Counter()
    for text in texts:
        words = [
            word
            for word in re.findall(r"[a-z0-9][a-z0-9-]{2,}", text.lower())
            if word not in STOPWORDS and word not in seed_terms
        ]
        counter.update(words)
        for first, second in zip(words, words[1:]):
            if first != second:
                counter[f"{first} {second}"] += 2
    return [term for term, _ in counter.most_common(limit)]
