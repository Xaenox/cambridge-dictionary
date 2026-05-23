from __future__ import annotations

import csv
from datetime import date
from pathlib import Path

from nichebot.config import NichebotConfig
from nichebot.db import Database
from nichebot.scoring import score_from_report_row


def _escape_cell(value: str) -> str:
    return value.replace("|", "\\|").replace("\n", " ")


def generate_report(db: Database, config: NichebotConfig, run_id: int) -> tuple[Path, Path]:
    scores = [score_from_report_row(row) for row in db.scores_for_run(run_id)]
    config.reports_dir.mkdir(parents=True, exist_ok=True)
    base_name = f"{date.today().isoformat()}-run-{run_id}"
    markdown_path = config.reports_dir / f"{base_name}.md"
    csv_path = config.reports_dir / f"{base_name}.csv"

    top_scores = scores[: config.top_opportunities]
    markdown_lines = [
        f"# Nichebot Weekly Report - Run {run_id}",
        "",
        "## Top Opportunities",
        "",
        "| Rank | Keyword | Score | Demand | Competition Gap | Pain | Subscription Fit | Risks |",
        "| ---: | --- | ---: | ---: | ---: | ---: | ---: | --- |",
    ]
    for index, score in enumerate(top_scores, start=1):
        markdown_lines.append(
            "| "
            f"{index} | {_escape_cell(score.keyword)} | {score.score:.1f} | {score.demand_score:.1f} | "
            f"{score.weak_competition_score:.1f} | {score.review_pain_score:.1f} | "
            f"{score.subscription_fit_score:.1f} | {_escape_cell(score.risks)} |"
        )

    markdown_lines.extend(["", "## Niche Details", ""])
    for score in top_scores:
        markdown_lines.extend(
            [
                f"### {score.keyword}",
                "",
                f"- Score: {score.score:.1f}/100",
                f"- Top competitors: {', '.join(score.top_apps) if score.top_apps else 'No apps found'}",
                f"- Repeated pains: {score.pain_summary}",
                f"- Suggested positioning: {score.positioning}",
                f"- Main risks: {score.risks}",
                (
                    "- Score breakdown: "
                    f"demand {score.demand_score:.1f}, "
                    f"competition gap {score.weak_competition_score:.1f}, "
                    f"pain {score.review_pain_score:.1f}, "
                    f"subscription fit {score.subscription_fit_score:.1f}, "
                    f"brand penalty {score.brand_penalty:.1f}"
                ),
                "",
            ]
        )

    markdown_path.write_text("\n".join(markdown_lines), encoding="utf-8")

    with csv_path.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(
            handle,
            fieldnames=[
                "rank",
                "keyword",
                "score",
                "demand_score",
                "weak_competition_score",
                "review_pain_score",
                "subscription_fit_score",
                "brand_penalty",
                "top_apps",
                "pain_summary",
                "positioning",
                "risks",
            ],
        )
        writer.writeheader()
        for index, score in enumerate(scores, start=1):
            writer.writerow(
                {
                    "rank": index,
                    "keyword": score.keyword,
                    "score": score.score,
                    "demand_score": score.demand_score,
                    "weak_competition_score": score.weak_competition_score,
                    "review_pain_score": score.review_pain_score,
                    "subscription_fit_score": score.subscription_fit_score,
                    "brand_penalty": score.brand_penalty,
                    "top_apps": "; ".join(score.top_apps),
                    "pain_summary": score.pain_summary,
                    "positioning": score.positioning,
                    "risks": score.risks,
                }
            )

    return markdown_path, csv_path
