# Custom Agents

## mobile-analytics

Senior Mobile Product Analyst agent for analyzing mobile app metrics, detecting anomalies, and providing actionable growth insights.

### When to use
Use this agent when you need to:
- Analyze retention, engagement, or revenue metrics
- Investigate metric anomalies or drops
- Get benchmark comparisons for your app category
- Plan A/B tests or analyze their results
- Create weekly/monthly analytics reports
- Evaluate feature impact on metrics

### Required context files
Before running this agent, ensure these files are loaded:
- `docs/agent/analytics/mobile-analytics-agent.md` - Agent instructions and workflows
- `docs/agent/analytics/mobile-analytics-reference.md` - Benchmark tables, formulas, regional adjustments
- `project-context.yaml` - Project-specific settings (create using `/project-context` skill if not exists)

### Usage
When spawning this agent, it should:
1. First read `docs/agent/analytics/mobile-analytics-agent.md` for its operational instructions
2. Check for `project-context.yaml` and load if exists
3. Load `docs/agent/analytics/mobile-analytics-reference.md` when benchmark data is needed
4. Follow the workflows and response formats defined in the agent instructions

### Example prompts
- "Analyze our D7 retention drop"
- "Compare our metrics to category benchmarks"
- "What's causing the revenue decrease this week?"
- "Review our subscription funnel performance"
