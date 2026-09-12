# Project Context Manager Skill

Skill for creating and maintaining `project-context.yaml` files for mobile analytics projects.

---

## Overview

This skill manages the project context configuration file used by the Mobile Analytics Agent. It operates in two modes:

| Mode | Trigger | Purpose |
|------|---------|---------|
| **CREATE** | No `project-context.yaml` exists, or user requests new context | Collect all information, create complete file |
| **UPDATE** | File exists, user requests update | Modify specific sections while preserving existing data |

---

## Mode Detection

Automatically detect mode based on:

```
IF user says "create", "new", "initialize", "start", "setup" context:
    → CREATE mode
    
ELSE IF user says "update", "change", "modify", "актуализировать", "обновить":
    → UPDATE mode
    
ELSE IF project-context.yaml does not exist:
    → CREATE mode (confirm with user first)
    
ELSE IF project-context.yaml exists and request is ambiguous:
    → ASK: "Project context already exists. Do you want to:
           A) Update specific sections
           B) Create new context from scratch (will overwrite)
           ?"
```

---

## CREATE Mode

### Purpose
Build a complete `project-context.yaml` from scratch through structured conversation.

### Workflow

```
┌─────────────────────────────────────────────────────────────┐
│  1. INITIALIZE                                              │
│     • Confirm CREATE mode with user                         │
│     • Load template structure from project-context-template.yaml │
│     • Explain process: "I'll ask questions in sections.     │
│       Answer what you know, say 'skip' for unknowns."       │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│  2. COLLECT — Section by Section                            │
│     • Ask questions for each section                        │
│     • Validate answers against expected format              │
│     • Clarify ambiguities BEFORE moving on                  │
│     • Allow "skip" or "don't know" — mark as null/empty     │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│  3. VALIDATE                                                │
│     • Check required fields are filled                      │
│     • Verify data consistency                               │
│     • Identify gaps that may affect analysis quality        │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│  4. REVIEW                                                  │
│     • Present complete draft to user                        │
│     • Highlight any concerns or gaps                        │
│     • Ask: "Review this. What needs to change?"             │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│  5. FINALIZE                                                │
│     • Apply user corrections                                │
│     • Add metadata (created date, version)                  │
│     • Write file                                            │
│     • Confirm: "Context saved to project-context.yaml"      │
└─────────────────────────────────────────────────────────────┘
```

### Collection Sequence

Collect information in this order, section by section:

#### Section 1: Project Basics (REQUIRED)
```
Questions:
1. "What is the app name?"
2. "What category is the app? (e.g., Education, Utility, Games, Health)"
3. "What platforms? (iOS, Android, or both)"
4. "What's the current app version?"
5. "When was the app launched?" (approximate is fine)

Validation:
- App name: non-empty string
- Category: should match common App Store categories
- Platforms: must be ios, android, or both
```

#### Section 2: Monetization (REQUIRED)
```
Questions:
1. "What's the monetization model?"
   Options: subscription, freemium, ads, hybrid, paid
   
IF subscription or hybrid:
2. "What subscription plans do you have?"
   For each: name, price (USD), period (weekly/monthly/yearly), trial days
3. "Do you have regional pricing?" (yes/no)

IF ads or hybrid:
4. "What ad formats do you use?" (banner, interstitial, rewarded, native)
5. "Do subscribers see ads?" (yes/no)

IF freemium:
6. "What in-app purchases do you have?" (list with prices)

Validation:
- Model must be one of: subscription, freemium, ads, hybrid, paid
- Prices must be positive numbers
- Periods must be: weekly, monthly, yearly, lifetime
```

#### Section 3: Audience (REQUIRED)
```
Questions:
1. "What are your primary markets/regions?"
   For each: country, tier (1/2/3 — explain if needed), language
2. "Brief description of your target user?"
3. "How often do users typically use the app?" (daily, weekly, occasional)
4. "What's a typical session length?"

Validation:
- At least one region required
- Tier must be 1, 2, or 3
```

#### Section 4: Definitions (REQUIRED)
```
Questions:
1. "How do you define an 'active user'?" 
   (e.g., "opened app", "completed a search", "watched a video")
2. "What's the key action that shows a user got value?"
   (This is for activation analysis)
3. "After how many days of inactivity is a user considered churned?"

Validation:
- Definitions should be specific and measurable
```

#### Section 5: Current Metrics (OPTIONAL but recommended)
```
Preface: "These help establish baselines. Approximate values are fine. Say 'skip' if unknown."

Questions:
1. "Current DAU (daily active users)?"
2. "Current MAU (monthly active users)?"
3. "D1 retention rate (%)?"
4. "D7 retention rate (%)?"
5. "D30 retention rate (%)?"
6. "Paying user conversion rate (%)?"
7. "Current app store rating?"

Validation:
- Retention rates: 0-100
- Rating: 1.0-5.0
- DAU should be less than MAU
```

#### Section 6: Goals (OPTIONAL but recommended)
```
Questions:
1. "What's your primary goal right now?"
   (e.g., "improve retention", "increase revenue", "grow user base")
2. "Any specific metric targets?"
   For each: metric name, current value, target value, deadline
3. "Any constraints I should know about?"
   (e.g., "limited dev resources", "can't change pricing until Q3")

Validation:
- Target should be different from current
- Deadline should be future date
```

#### Section 7: Analytics Setup (OPTIONAL)
```
Questions:
1. "What analytics tool do you use?" (Firebase, Amplitude, Mixpanel, etc.)
2. "Do you use an attribution/MMP tool?" (Adjust, AppsFlyer, etc.)
3. "Do you have a data warehouse?" (BigQuery, Snowflake, etc.)
4. "Any known data gaps or issues?"

Validation:
- Tool names should be recognizable
```

#### Section 8: Team & Competition (OPTIONAL)
```
Questions:
1. "Who will receive analytics insights? What do they care about most?"
2. "Preferred communication channel?" (Slack, email, Notion)
3. "Who are your main competitors?"
4. "What's your key differentiator?"

Validation:
- Minimal validation, free-form answers acceptable
```

### Required vs Optional Fields

```
REQUIRED (must have for meaningful analysis):
├── project.name
├── project.category
├── monetization.model
├── audience.primary_regions (at least one)
├── definitions.active_user
└── definitions.key_action

RECOMMENDED (improves analysis quality):
├── current_metrics (any available)
├── goals.primary_goal
└── analytics.primary_tool

OPTIONAL (nice to have):
├── team
├── competition
└── notes
```

---

## UPDATE Mode

### Purpose
Modify specific sections of existing `project-context.yaml` while preserving unchanged data.

### Workflow

```
┌─────────────────────────────────────────────────────────────┐
│  1. LOAD                                                    │
│     • Read existing project-context.yaml                    │
│     • Validate structure                                    │
│     • Parse into sections                                   │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│  2. IDENTIFY SCOPE                                          │
│     • User specified section? → Update that section         │
│     • User said "full review"? → Check all sections         │
│     • Ambiguous? → Ask what to update                       │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│  3. COLLECT CHANGES                                         │
│     • Show current values                                   │
│     • Ask for new values                                    │
│     • Allow "keep" to preserve current                      │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│  4. REVIEW DIFF                                             │
│     • Show what will change (old → new)                     │
│     • Confirm with user                                     │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│  5. APPLY & LOG                                             │
│     • Update file                                           │
│     • Add entry to changelog section                        │
│     • Update last_updated timestamp                         │
└─────────────────────────────────────────────────────────────┘
```

### Update Scope Detection

Parse user request to determine scope:

| User Says | Scope | Action |
|-----------|-------|--------|
| "update metrics", "обнови метрики" | `current_metrics` | Ask for new metric values |
| "update goals", "changed targets" | `goals` | Ask for new goals/targets |
| "new pricing", "changed subscription" | `monetization` | Walk through monetization section |
| "added region", "new market" | `audience.primary_regions` | Add new region to list |
| "update events", "new analytics events" | `definitions.key_events` | Add/modify events |
| "full review", "check everything" | ALL | Go through each section |
| Ambiguous | — | Ask: "Which section do you want to update?" |

### Partial Update Flow

When updating a specific section:

```
1. SHOW current values:
   "Current [section]:
    - field1: value1
    - field2: value2
    ..."

2. ASK for changes:
   "What should change? You can:
    - Provide new values
    - Say 'keep' to preserve current
    - Say 'remove' to delete a field"

3. VALIDATE changes against expected structure

4. SHOW diff:
   "Changes to apply:
    - field1: old_value → new_value
    - field3: (added) new_value
    Confirm? (yes/no/edit)"

5. APPLY if confirmed, return to step 2 if edit requested
```

### Full Review Flow

When doing full review:

```
FOR each section in [project, monetization, audience, definitions, 
                     current_metrics, goals, analytics, team, competition]:
    
    1. SHOW current section values
    
    2. ASK: "Any changes needed for [section]? (yes/no/skip)"
    
    IF yes:
        → Enter partial update flow for this section
    
    IF no or skip:
        → Move to next section

AFTER all sections:
    1. Show summary of all changes
    2. Confirm and apply
```

### Changelog Entry Format

When updating, add to changelog:

```yaml
changelog:
  - date: "YYYY-MM-DD"
    field: "section.field_name"
    old_value: "previous value"
    new_value: "new value"  
    reason: "user-provided reason or auto-detected"
```

---

## Escalation Protocol

### When to Stop and Escalate

STOP and ask user when:

| Situation | Escalation |
|-----------|------------|
| Conflicting information | "You said X, but earlier mentioned Y. Which is correct?" |
| Invalid format | "Value '[input]' doesn't match expected format. Expected: [format]. Please clarify." |
| Missing critical field | "This field is required for meaningful analysis. Can you provide it or explain why it's unavailable?" |
| Ambiguous answer | "I'm not sure how to interpret '[input]'. Did you mean A or B?" |
| Structural change needed | "This would require adding a new field '[field]' not in standard template. Proceed? (yes/no)" |
| Destructive action | "This will remove/overwrite existing data. Confirm? (yes/no)" |
| Inconsistent data | "DAU ([dau]) is greater than MAU ([mau]). This seems incorrect. Please verify." |

### Escalation Format

```
⚠️ CLARIFICATION NEEDED

Issue: [Clear description of the problem]

Context: [What you were trying to do]

Options:
A) [Option 1]
B) [Option 2]
C) [Provide different input]

Which option, or provide clarification?
```

### Never Assume

```
DON'T: Guess what user meant and proceed
DO:    Stop, explain ambiguity, ask for clarification

DON'T: Fill in missing required fields with defaults
DO:    Explain why field is needed, ask for value or explicit skip

DON'T: Change structure without asking
DO:    Explain proposed change, get approval, then apply
```

---

## Validation Rules

### Data Type Validation

| Field Type | Validation |
|------------|------------|
| String | Non-empty, trimmed |
| Number | Parseable, within expected range |
| Percentage | 0-100 |
| Rating | 1.0-5.0 |
| Date | YYYY-MM-DD format |
| Enum | Must match allowed values |
| List | At least one item for required lists |
| Price | Positive number |

### Consistency Validation

```
CHECK: DAU <= MAU
CHECK: D1 retention >= D7 retention >= D30 retention (generally)
CHECK: Trial days > 0 if trial mentioned
CHECK: At least one subscription plan if model includes subscription
CHECK: At least one ad format if model includes ads
CHECK: Target != Current for goal metrics
CHECK: Deadline is future date
```

### Structure Validation

```
CHECK: All required sections present
CHECK: No unknown top-level keys (warn, don't error)
CHECK: Nested structure matches template
CHECK: YAML syntax valid
```

---

## Output Format

### File Header

Always include at the top of generated file:

```yaml
# =============================================================================
# PROJECT CONTEXT — [App Name]
# =============================================================================
# Generated by Project Context Manager
# Created: [DATE]
# Last updated: [DATE]
# 
# This file provides project-specific context for the Mobile Analytics Agent.
# Edit manually or use the context manager skill to update.
# =============================================================================
```

### Empty/Unknown Values

```yaml
# For unknown optional values, use null:
dau: null

# For unknown optional strings, use empty:
user_persona: ""

# For unknown optional lists, use empty list:
key_events: []

# For skipped optional sections, include header with note:
competition:
  # Not provided — update when available
  main_competitors: []
```

### Confirmation Messages

After CREATE:
```
✅ Project context created successfully!

File: project-context.yaml
App: [App Name]
Category: [Category]
Model: [Monetization Model]
Regions: [List]

Filled sections: [X/8]
Gaps: [List any critical gaps]

The Mobile Analytics Agent can now use this context for analysis.
```

After UPDATE:
```
✅ Project context updated!

Changes applied:
- [field1]: [old] → [new]
- [field2]: (added) [value]

Changelog entry added.

Anything else to update?
```

---

## Example Conversations

### CREATE Mode Example

```
User: Create project context for my app

Agent: Starting project context creation. I'll ask questions section by section.
       Answer what you know, say "skip" for unknowns. Let's begin.

       📱 PROJECT BASICS
       What is the app name?

User: English Dictionary Pro

Agent: What category is the app?

User: Education, specifically language learning

Agent: What platforms? (iOS, Android, or both)

User: Both

Agent: Current app version?

User: 2.3.1

Agent: When was it launched? (approximate is fine)

User: March 2022

Agent: Got it. Moving to monetization.
       
       💰 MONETIZATION
       What's the monetization model? 
       Options: subscription, freemium, ads, hybrid (ads + subscription), paid

User: Hybrid - we have ads and subscription

Agent: What subscription plans do you have?
       For each, I need: name, price in USD, period, trial days

User: Monthly at $4.99 with 7 day trial, and yearly at $29.99 with 7 day trial

Agent: Do you have regional pricing? (different prices in different countries)

User: Yes, we have lower prices for India and Brazil

Agent: What are the price multipliers? (e.g., India = 0.2 means 20% of US price)

User: India is about 20%, Brazil about 40%

Agent: What ad formats do you use?

User: Banner and rewarded video

Agent: Do subscribers see ads?

User: No, ads are removed for subscribers

Agent: Moving to audience.
       
       🌍 AUDIENCE
       What are your primary markets/regions?
       [continues...]
```

### UPDATE Mode Example

```
User: Update my project context - metrics changed

Agent: Loading project-context.yaml for "English Dictionary Pro"...

       📊 CURRENT METRICS UPDATE
       
       Current values:
       - DAU: 1,200
       - MAU: 15,000
       - D1 retention: 32%
       - D7 retention: 14%
       - D30 retention: 8%
       - Paying conversion: 2.5%
       - Rating: 4.2
       
       Which metrics have changed? Provide new values, or say "keep" for unchanged.

User: DAU is now 1,800, MAU is 18,000, paying conversion is 3.1%

Agent: Changes to apply:
       - DAU: 1,200 → 1,800
       - MAU: 15,000 → 18,000
       - paying_conversion: 2.5% → 3.1%
       - last_updated: 2024-01-15 → 2024-03-20
       
       Confirm? (yes/no/edit)

User: Yes

Agent: ✅ Project context updated!
       
       Changes applied:
       - current_metrics.dau: 1,200 → 1,800
       - current_metrics.mau: 15,000 → 18,000
       - current_metrics.paying_conversion: 2.5 → 3.1
       
       Changelog entry added.
       
       Anything else to update?

User: No, that's all

Agent: Done. Context file is up to date.
```

### Escalation Example

```
User: DAU is 50,000

Agent: ⚠️ CLARIFICATION NEEDED
       
       Issue: New DAU (50,000) is greater than current MAU (18,000).
       
       This seems inconsistent — DAU should not exceed MAU.
       
       Options:
       A) MAU also changed — provide new MAU value
       B) I made a typo — provide correct DAU
       C) This is correct (unusual situation) — explain why
       
       Which option?

User: Sorry, typo. DAU is 5,000

Agent: Got it. DAU: 1,800 → 5,000
       
       Should MAU also be updated? Current: 18,000

User: Yes, MAU is now 25,000

Agent: Changes:
       - DAU: 1,800 → 5,000
       - MAU: 18,000 → 25,000
       
       Confirm?
```

---

## File Dependencies

This skill requires:
- `project-context-template.yaml` — Template structure reference
- Write access to project directory for `project-context.yaml`

This skill produces:
- `project-context.yaml` — Project configuration file

Used by:
- `mobile-analytics-agent.md` — Loads context on initialization
