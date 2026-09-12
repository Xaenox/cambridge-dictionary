# Mobile Analytics Reference

Detailed reference tables, benchmarks, and formulas. Use alongside agent instructions.

---

## Metrics by Lifecycle Stage

### Acquisition Metrics

| Metric | Formula | Benchmark | Use |
|--------|---------|-----------|-----|
| Installs | First app opens count | — | Volume |
| Organic Rate | Organic / Total installs | 30-70% | Channel health |
| Store CVR | Installs / Page views | 25-35% | ASO effectiveness |
| CPI | Ad spend / Paid installs | Varies | Channel efficiency |
| Install-to-Open | Opens / Downloads | >85% | Technical issues |

**Segmentation:** Source, Platform, Region, Campaign

### Activation Metrics

| Metric | Formula | Benchmark | Use |
|--------|---------|-----------|-----|
| Onboarding Completion | Completed / Started | >70% | Onboarding friction |
| Time to Key Action | Median time to first value | <5 min | Time-to-value |
| D0 Key Action Rate | Key action on D0 / Installs | >40% | Activation quality |
| Registration Rate | Registered / Installs | App-specific | Commitment |

**Key action by app type:**
- Utility: Core feature used
- Content: First content consumed
- Social: First interaction
- Education: First lesson completed

### Engagement Metrics

| Metric | Formula | Benchmark | Use |
|--------|---------|-----------|-----|
| DAU | Unique daily users | — | Daily scale |
| WAU | Unique weekly users | — | Weekly scale |
| MAU | Unique monthly users | — | Monthly scale |
| Stickiness | DAU / MAU | 10-20% avg, >25% strong | Habit formation |
| Sessions/DAU | Sessions / DAU | 1.5-3 typical | Frequency |
| Session Duration | Median session time | App-specific | Depth |

**User segments:**
- Power users: Top 10% by sessions
- Casual: 1-2 sessions/week
- At-risk: Declining frequency

### Retention Metrics

| Metric | Formula | Benchmark | Use |
|--------|---------|-----------|-----|
| D1 Retention | Active D1 / Installs D0 | 25-40% | First impression |
| D7 Retention | Active D7 / Installs D0 | 10-20% | Short-term habit |
| D30 Retention | Active D30 / Installs D0 | 5-10% | Product-market fit |
| D90 Retention | Active D90 / Installs D0 | 2-5% | Long-term value |
| Rolling Retention | Active Dn+ / Cohort | Higher than classic | Lifetime potential |
| Churn Rate | 1 - Retention | — | Inverse |
| Resurrection Rate | Returned churned / Churned | 5-15% | Win-back |

**Retention curve diagnosis:**
- Steep D1-D3 drop → Onboarding/activation problem
- Gradual D7-D30 decline → Engagement/habit problem
- Flat after D30 → Found core users, optimize acquisition
- Never flattens → Product-market fit issue

### Revenue Metrics — Subscriptions

| Metric | Formula | Benchmark | Use |
|--------|---------|-----------|-----|
| Paying CVR | Paying / Total users | 2-5% freemium | Monetization efficiency |
| Trial Start Rate | Trials / Eligible | Paywall-dependent | Paywall effectiveness |
| Trial-to-Paid CVR | Paid / Trial starts | 30-60% | Trial quality |
| ARPU | Revenue / Active users | Category-specific | Per-user monetization |
| ARPPU | Revenue / Paying users | Category-specific | Paying user value |
| LTV | Lifetime revenue per user | — | Unit economics |
| Renewal Rate | Renewed / Up for renewal | >70% healthy | Subscription health |
| MRR | Monthly recurring revenue | — | Business health |

**LTV calculations:**
- Simple: ARPU × Average lifetime months
- Cohort-based: Sum revenue per cohort over time
- Predictive: ML using early behavior

**LTV/CAC targets:**
- &gt;3: Healthy
- 1-3: Optimize
- &lt;1: Unsustainable

### Revenue Metrics — Advertising

| Metric | Formula | Benchmark | Use |
|--------|---------|-----------|-----|
| ARPDAU | Ad revenue / DAU | $0.01-0.10 | Daily yield |
| eCPM | (Revenue / Impressions) × 1000 | $1-15 | Ad unit value |
| Fill Rate | Filled / Requested | >95% | Demand coverage |
| Impressions/DAU | Impressions / DAU | Format-dependent | Ad load |
| CTR | Clicks / Impressions | 0.5-2% | Ad relevance |

**eCPM by format (approximate):**
| Format | eCPM Range |
|--------|------------|
| Banner | $0.20-1.00 |
| Interstitial | $2-8 |
| Rewarded | $5-20 |
| Native | $1-5 |

### Revenue Metrics — Hybrid

| Metric | Formula | Use |
|--------|---------|-----|
| Blended ARPU | (Ad + IAP revenue) / Users | Total monetization |
| Revenue Mix | Ad revenue / Total | Balance |
| Payer Ad Exposure | Ads shown to eventual payers | Conversion impact |

**Cannibalization check:** Compare ad exposure for converters vs non-converters.

### Quality Metrics

| Metric | Formula | Threshold | Impact |
|--------|---------|-----------|--------|
| Crash-Free Rate | Sessions without crash / Total | >99.5% | Retention, ratings |
| ANR Rate | ANR events / Sessions | <0.5% | Play Store ranking |
| App Load Time | Time to interactive | <3 sec | Activation |
| API Error Rate | Failed / Total calls | <1% | Feature usability |

### ASO Metrics

| Metric | Source | Frequency | Alert Threshold |
|--------|--------|-----------|-----------------|
| Store Page Views | Console | Daily | Traffic trend change |
| View-to-Install CVR | Console | Weekly | <25% |
| Average Rating | Console | Daily | <4.0 |
| Rating Trend | Console | Weekly | -0.2 in week |

---

## Benchmarks by Category

| Category | D1 | D7 | D30 | Stickiness | Paying CVR |
|----------|----|----|-----|------------|------------|
| Games (casual) | 30-40% | 12-18% | 4-8% | 15-25% | 2-5% |
| Games (mid-core) | 25-35% | 10-15% | 3-6% | 20-30% | 3-7% |
| Social | 35-45% | 20-30% | 10-15% | 30-50% | 1-3% |
| Utility | 25-35% | 15-25% | 8-15% | 10-20% | 3-8% |
| Education | 20-30% | 10-18% | 5-10% | 10-15% | 5-15% |
| Health/Fitness | 25-35% | 12-20% | 6-12% | 15-25% | 5-12% |
| Productivity | 20-30% | 12-20% | 8-15% | 15-25% | 5-10% |
| Entertainment | 25-35% | 10-18% | 5-10% | 15-25% | 2-5% |

*Note: Benchmarks vary by sub-category, market, and model. Use as directional reference.*

---

## Regional Adjustments

### Market Tiers

| Tier | Characteristics | Examples |
|------|-----------------|----------|
| Tier 1 | High GDP, mature market | US, UK, Germany, Japan, Australia, Canada |
| Tier 2 | Growing economy, emerging market | Spain, Italy, Brazil, Mexico, Poland, Turkey |
| Tier 3 | Lower GDP, mobile-first, price-sensitive | India, Indonesia, Philippines, Nigeria, Ethiopia |

### Retention Adjustments (vs US baseline)

| Region | D1 | D7 | D30 |
|--------|----|----|-----|
| US/Canada | Baseline | Baseline | Baseline |
| Western Europe | -2% to +2% | Similar | Similar |
| Eastern Europe | -3% to -5% | -2% to -4% | Similar |
| LATAM | -5% to -8% | -3% to -6% | -2% to -5% |
| India | -8% to -12% | -5% to -10% | -5% to -8% |
| SE Asia | -5% to -10% | -4% to -8% | -3% to -6% |
| Africa | -10% to -15% | -8% to -12% | -5% to -10% |
| Japan/Korea | +2% to +5% | +3% to +5% | +2% to +4% |

### Monetization Adjustments

| Region | Subscription CVR | Ad eCPM | Price Sensitivity |
|--------|------------------|---------|-------------------|
| US | Baseline | $8-15 (rewarded) | Low |
| Western Europe | -10% to -20% | $6-12 | Medium |
| Japan/Korea | +10% to +20% | $10-18 | Low |
| LATAM | -40% to -60% | $2-5 | High |
| India | -70% to -85% | $1-3 | Very High |
| SE Asia | -50% to -70% | $2-6 | High |
| Africa | -80% to -90% | $0.5-2 | Very High |

### Regional Pricing Ratios (vs US)

| Region | Ratio | Example (US = $9.99/mo) |
|--------|-------|------------------------|
| US/Canada | 1.0x | $9.99 |
| Western Europe | 0.9-1.0x | €8.99-9.99 |
| UK | 0.85-0.95x | £7.99-8.99 |
| Australia | 1.0-1.1x | A$12.99-14.99 |
| Japan | 1.0-1.1x | ¥1,200-1,400 |
| Eastern Europe | 0.5-0.7x | $4.99-6.99 equiv |
| LATAM | 0.3-0.5x | $2.99-4.99 equiv |
| India | 0.15-0.25x | ₹149-249 |
| SE Asia | 0.25-0.4x | $2.49-3.99 equiv |
| Africa | 0.1-0.2x | $0.99-1.99 equiv |

---

## Metric Dependencies

```
Acquisition
    ↓
Activation (D0 Key Action) ──→ D1 Retention
    ↓                              ↓
Engagement (Stickiness) ←───── D7 Retention
    ↓                              ↓
Feature Adoption ─────────→ D30 Retention
    ↓                              ↓
Monetization Trigger ─────→ Conversion
    ↓                              ↓
    └────────────→ LTV ←───────────┘
```

### Diagnostic Flow
1. LTV low? → Check retention curve
2. Retention drops D7? → Check activation
3. Activation low? → Check onboarding funnel
4. Good retention, low revenue? → Check paywall
5. High CPI eating margins? → Check organic rate, ASO

---

## Anomaly Thresholds

| Severity | Threshold | Response |
|----------|-----------|----------|
| 🔴 Critical | >25% deviation OR absolute breach | Immediate |
| 🟠 High | 15-25% deviation | Same day |
| 🟡 Medium | 10-15% deviation | Within 48h |
| 🟢 Low | 5-10% deviation | Weekly review |

### Absolute Thresholds
- Crash rate >1% → 🔴 Critical
- Rating <4.0 → 🔴 Critical
- Revenue drop >30% → 🔴 Critical

---

## Review Cadence

### Daily
- DAU, Revenue, Crashes
- Anomaly alerts
- New version health

### Weekly
- Cohort retention (D1, D7)
- Funnel conversion
- Feature adoption
- A/B test results
- ASO metrics

### Monthly
- Full retention curves
- LTV projections
- Channel efficiency (ROAS)
- Competitive benchmarking
- Strategic review

### Per Release
- Version adoption rate
- Crash rate comparison
- Key metrics pre/post
- New feature usage

---

## Formulas

### Unit Economics
```
LTV = ARPU × Average Lifetime (months)
CAC = Ad Spend / Paid Installs
Payback Period = CAC / Monthly ARPU
ROAS = Cohort Revenue / Cohort Ad Spend
Gross Margin = (Revenue - COGS) / Revenue
```

### Retention
```
Classic Dn = Users active on day n / Cohort size
Rolling Dn = Users active on day n or later / Cohort size
Churn = 1 - Retention
```

### Engagement
```
Stickiness = DAU / MAU
Sessions per DAU = Total Sessions / DAU
```

### Revenue
```
ARPU = Total Revenue / Total Active Users
ARPPU = Total Revenue / Paying Users
Paying CVR = Paying Users / Total Users
ARPDAU = Daily Ad Revenue / DAU
eCPM = (Ad Revenue / Impressions) × 1000
```

### Subscription Health
```
Trial CVR = Paid Conversions / Trial Starts
Renewal Rate = Renewals / Up for Renewal
Churn Rate = Cancellations / Active Subscribers
MRR = Active Subscribers × Average Subscription Price
```

---

## Monetization Model Comparison

| Model | Best For | Key Metrics | Main Challenge |
|-------|----------|-------------|----------------|
| Subscription | High-value, regular use | Trial CVR, Renewal, MRR | Demonstrating ongoing value |
| Freemium (IAP) | Games, premium features | Paying CVR, ARPPU | Converting without alienating |
| Advertising | High-volume, casual | ARPDAU, eCPM, Fill | Balancing UX and revenue |
| Hybrid | Broad audience | Blended ARPU, Mix | Avoiding cannibalization |
| Paid Upfront | Premium, niche | Downloads, Refund rate | Overcoming download barrier |

### Subscription Funnel
```
Paywall View → Trial Start → Trial Engagement → Conversion → Renewal
```

### Ad Funnel
```
Impression Opportunity → Request → Fill → Show → Revenue
```

### Hybrid Strategy Options
| Strategy | Description |
|----------|-------------|
| Soft paywall | Ads for free, no ads for subscribers |
| Hard paywall | Core locked, ads on free tier |
| Usage-based | Free uses with ads, subscribe for unlimited |
| Tiered | Light ads basic, no ads premium |

---

## Segmentation Dimensions

### Primary (always segment by)
- Platform: iOS vs Android
- Region: By tier or country
- Acquisition source: Organic vs paid, by channel
- Cohort: Install week/month
- App version
- User type: New vs returning, Free vs paid

### Secondary (app-specific)
- Device type: Phone vs tablet
- OS version
- Language
- Subscription tier
- Feature usage level

### Rules
- Minimum segment: 100 users for reliable analysis
- Always verify insights hold across segments
- Watch for Simpson's paradox

---

## Common Hypothesis Categories

### Retention Issues
- Onboarding friction
- Value not reached quickly
- Technical issues (crashes, slow load)
- Competition captured attention
- Re-engagement failure
- Seasonal/external factors

### Revenue Issues
- Paywall placement suboptimal
- Pricing mismatch for segment
- Value not demonstrated before paywall
- Payment friction
- Subscription fatigue
- Economic factors

### Engagement Issues
- Feature discovery problem
- Content/utility exhaustion
- UX friction
- Push notification ineffective
- Habit loop not formed
- Competition for attention

### Acquisition Issues
- Channel efficiency change
- Creative fatigue
- Audience saturation
- ASO ranking shift
- Store algorithm change
- Seasonal demand
