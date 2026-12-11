---
title: Home Waterfall Feed
description: Complete protocol specification, scoring model, cover fallback mechanism, and client pagination best practices for the Uotan Extra home waterfall feed endpoint GET /api/app-recommend/feed
---

# Home Waterfall Feed (`GET /api/app-recommend/feed`)

The home waterfall feed endpoint delivers a **paginated** thread recommendation stream for the app home screen. It ranks candidate threads by combining **XenPorta featured slots and portal article status, author user group, recency, engagement, and hourly seeded jitter**, while strictly enforcing XenForo forum, thread, and attachment visibility permissions for the current visitor.

::: info Endpoint Overview
- **Method**: `GET`
- **Path**: `/api/app-recommend/feed`
- **Route Prefix**: `app-recommend`
- **Controller Entry**: `UotanExtra\Api\Controller\RecommendController::actionGetFeed()`
- **Auth Policy**: `#[AccessToken(TokenPolicy::OPTIONAL)]` (public endpoint accessible to guests without login; if a token is provided, it must be a valid Access Token)
:::

---

## 1. Authentication & Access Policy

| Scenario | `Authorization` Header | Bound Identity | Response |
| :--- | :--- | :--- | :--- |
| Guest access | Omitted | XenForo Guest (`userId = 0`) | Returns public threads visible to guests |
| Authenticated user | `Bearer <access_token>` (valid) | Corresponding registered user (`userId > 0`) | Returns threads the user has permission to view |
| Invalid / expired / non-Access Token | `Bearer <invalid_token>` | Binding rejected | `401` (`token_invalid`) |
| Banned or unavailable account | `Bearer <banned_user_token>` | Binding rejected | `403` (`account_unavailable`) |

::: warning Security Constraints
1. Never pass JWTs in URL query parameters; always send them via the `Authorization: Bearer <access_token>` header.
2. `Refresh Token`, `TFA Token`, and revoked `Access Token` values will fail validation.
3. Before binding the visitor, the server explicitly disables XenForo's native API super-user permission bypass so all visibility and attachment checks strictly follow the real visitor's permissions.
:::

---

## 2. End-to-End Request Pipeline

<div style="margin: 20px 0; overflow-x: auto;">
<svg viewBox="0 0 920 260" width="100%" style="max-width: 920px; display: block; margin: 0 auto; font-family: var(--vp-font-family-base, system-ui, sans-serif);" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="End-to-end request processing pipeline">
  <defs>
    <marker id="arrow-pipe" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--vp-c-text-3, #9ca3af)" />
    </marker>
  </defs>

  <!-- Row 1 -->
  <rect x="16" y="24" width="150" height="72" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="91" y="52" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">1. Auth &amp; Identity</text>
  <text x="91" y="72" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">TokenPolicy::OPTIONAL</text>
  <text x="91" y="86" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">Guest if no token</text>

  <line x1="166" y1="60" x2="200" y2="60" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="204" y="24" width="156" height="72" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" />
  <text x="282" y="52" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">2. Param Sanitization</text>
  <text x="282" y="72" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">Clamping / Enum fallback</text>
  <text x="282" y="86" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">exclude dedup, max 200</text>

  <line x1="360" y1="60" x2="394" y2="60" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="398" y="24" width="156" height="72" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" />
  <text x="476" y="52" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">3. Deps &amp; Filtering</text>
  <text x="476" y="72" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">Check 3 XenPorta tables</text>
  <text x="476" y="86" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">visible + time/node/cat</text>

  <line x1="554" y1="60" x2="588" y2="60" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="592" y="24" width="176" height="72" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-warning-1, #d97706)" stroke-width="1.5" />
  <text x="680" y="52" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">4. Pre-Query ACL Filter</text>
  <text x="680" y="72" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">Before total &amp; LIMIT</text>
  <text x="680" y="86" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">canView() + nodeVisible()</text>

  <!-- Connector down -->
  <path d="M 680 96 L 680 124 L 220 124 L 220 152" fill="none" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <!-- Row 2 -->
  <rect x="110" y="156" width="220" height="76" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="220" y="184" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">5. Scoring &amp; Pagination</text>
  <text x="220" y="204" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">Sort: recommend / latest / hot</text>
  <text x="220" y="218" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">Tie-break: thread_id DESC</text>

  <line x1="330" y1="194" x2="372" y2="194" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="376" y="156" width="220" height="76" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" />
  <text x="486" y="184" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">6. Batch Cards &amp; Cover</text>
  <text x="486" y="204" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">Batch authors, attach &amp; cover</text>
  <text x="486" y="218" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">Null cover/icon if no ACL</text>

  <line x1="596" y1="194" x2="638" y2="194" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="642" y="156" width="176" height="76" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-tip-1, #10b981)" stroke-width="1.5" />
  <text x="730" y="184" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">7. Standard Response</text>
  <text x="730" y="204" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">uotanSuccess()</text>
  <text x="730" y="218" text-anchor="middle" font-size="10" fill="var(--vp-c-text-2, #6b7280)">page + pagination + seed + feed</text>
</svg>
</div>

---

## 3. Query Parameters

All parameters are passed via the URL query string and are optional. Invalid or out-of-range values are automatically clamped or fall back to defaults:

| Parameter | Type | Required | Default / Fallback | Range / Enum | Description |
| :--- | :--- | :---: | :--- | :--- | :--- |
| `page` | `int` | No | `1` (`DEFAULT_PAGE`) | `>= 1` (server cap `1000000`) | Page number; values below `1` are clamped to `1` |
| `per_page` | `int` | No | `20` (`DEFAULT_PER_PAGE`) | `1 ~ 50` (`MAX_PER_PAGE`) | Items per page; values `< 1` clamp to `1`, values `> 50` clamp to `50` |
| `days` | `int` | No | `90` (`DEFAULT_DAYS`) | `>= 0` | Candidate time window (threads posted within the last `x` days); pass `0` for no time limit |
| `sort` | `string` | No | `recommend` | `recommend` \| `latest` \| `hot` | Sort mode: `recommend` (composite score, default), `latest` (newest first), `hot` (engagement); invalid values fall back to `recommend` |
| `type` | `string` | No | `all` | `all` \| `article` \| `featured` | Content filter: `all` (everything, default), `article` (non-excluded portal articles only), `featured` (featured carousel threads only); invalid values fall back to `all` |
| `node_id` | `int` | No | `0` (unlimited) | `>= 0` | Filter by forum node ID (exact match only; child forums are not automatically included) |
| `category_id` | `int` | No | `0` (unlimited) | `>= 0` | Filter by portal category ID (`ewr_porta_catlinks.category_id`) |
| `user_id` | `int` | No | `0` (unlimited) | `>= 0` | Filter threads created by a specific author |
| `exclude_thread_ids` | `string` | No | `""` | Comma-separated positive ints, max `200` | Thread IDs to exclude (e.g., `101,102,103`); clients send loaded IDs to prevent duplicates. Non-positive entries are filtered out, deduplicated, and truncated to the first `200` items |
| `seed` | `int` | No | Current hourly seed | `>= 0` | Randomization seed (only applies when `sort=recommend`). Defaults to `floor(now / 3600)` when omitted or `0`, rotating automatically every hour. Pass any new positive integer on pull-to-refresh to reshuffle; **keep the same `seed` across pages to minimize duplicates/skips** |

### Request Examples

::: code-group

```bash [Default Composite Feed (Guest)]
curl -X GET "https://example.com/api/app-recommend/feed?page=1&per_page=20"
```

```bash [Authenticated Pagination (with seed & exclusions)]
curl -X GET "https://example.com/api/app-recommend/feed?page=2&per_page=20&sort=recommend&seed=499138&exclude_thread_ids=1024,1025,1026" \
  -H "Authorization: Bearer <access_token>"
```

```bash [Portal Articles + Category + Hot Sort]
curl -X GET "https://example.com/api/app-recommend/feed?type=article&category_id=3&sort=hot&days=0"
```

:::

---

## 4. Sorting & Recommendation Scoring Model

### 4.1 Sorting Modes Comparison

| `sort` Value | Order Expression | Description |
| :--- | :--- | :--- |
| `recommend` (default) | `(sc_freshness + sc_featured + sc_article + sc_sticky + sc_usergroup + sc_engagement + sc_jitter) DESC, thread_id DESC` | Descending by composite recommendation score, with `thread_id DESC` as a deterministic tie-breaker for stable pagination |
| `latest` | `post_date DESC, thread_id DESC` | Reverse chronological order by thread creation time |
| `hot` | `(view_count + reply_count * 10 + first_post_reaction_score * 20) DESC, thread_id DESC` | Descending by linearly weighted engagement score |

### 4.2 Composite Scoring Breakdown (`sort = recommend`)

The composite recommendation score is the sum of **7 real-time scoring factors + 1 reserved slot**. Both the total `score` and the per-factor breakdown (`score_detail`) are returned in every item:

<div style="margin: 20px 0; overflow-x: auto;">
<svg viewBox="0 0 920 340" width="100%" style="max-width: 920px; display: block; margin: 0 auto; font-family: var(--vp-font-family-base, system-ui, sans-serif);" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Composite recommendation score factor ranges">
  <!-- Title -->
  <text x="20" y="26" font-size="14" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">Composite Score Factor Magnitude Comparison (score_detail)</text>
  <text x="20" y="44" font-size="11.5" fill="var(--vp-c-text-2, #6b7280)">Left of zero indicates demotion/penalty; right indicates boost (non-linear scale for illustration)</text>

  <!-- Zero axis -->
  <line x1="270" y1="62" x2="270" y2="316" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" stroke-dasharray="4 3" />
  <text x="270" y="332" text-anchor="middle" font-size="11" fill="var(--vp-c-text-3, #9ca3af)">0 Baseline</text>

  <!-- Row 1: featured -->
  <text x="20" y="86" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">featured (Carousel)</text>
  <rect x="270" y="71" width="440" height="22" rx="5" fill="#4f46e5" opacity="0.88" />
  <text x="720" y="86" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">+1000 (Fixed)</text>

  <!-- Row 2: article -->
  <text x="20" y="122" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">article (Portal Article)</text>
  <rect x="270" y="107" width="250" height="22" rx="5" fill="#2563eb" opacity="0.85" />
  <text x="530" y="122" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">+300 (Not excluded)</text>

  <!-- Row 3: sticky -->
  <text x="20" y="158" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">sticky (Portal Sticky)</text>
  <rect x="270" y="143" width="170" height="22" rx="5" fill="#0891b2" opacity="0.85" />
  <text x="450" y="158" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">+150 (Sticky bonus)</text>

  <!-- Row 4: freshness -->
  <text x="20" y="194" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">freshness (Recency)</text>
  <rect x="270" y="179" width="130" height="22" rx="5" fill="#059669" opacity="0.85" />
  <text x="410" y="194" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">0 to +100 (Exp. decay)</text>

  <!-- Row 5: usergroup -->
  <text x="20" y="230" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">usergroup (Role)</text>
  <rect x="190" y="215" width="80" height="22" rx="5" fill="#dc2626" opacity="0.8" />
  <rect x="270" y="215" width="110" height="22" rx="5" fill="#d97706" opacity="0.85" />
  <text x="390" y="230" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">-100 to +80 (Highest tier)</text>

  <!-- Row 6: engagement -->
  <text x="20" y="266" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">engagement (Activity)</text>
  <rect x="270" y="251" width="90" height="22" rx="5" fill="#7c3aed" opacity="0.85" />
  <text x="370" y="266" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">0 to +60 (Log-weighted cap)</text>

  <!-- Row 7: jitter -->
  <text x="20" y="302" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">jitter (Seeded Jitter)</text>
  <rect x="242" y="287" width="28" height="22" rx="4" fill="#6b7280" opacity="0.7" />
  <rect x="270" y="287" width="28" height="22" rx="4" fill="#6b7280" opacity="0.7" />
  <text x="308" y="302" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">-20.00 to +19.99 (Stable CRC32 jitter)</text>
</svg>
</div>

| Factor (`score_detail`) | Score Range | Formula / Rule |
| :--- | :--- | :--- |
| `featured` | `0` or `+1000` | `+1000` if the thread exists in `ewr_porta_features` (XenPorta featured carousel) |
| `article` | `0` or `+300` | `+300` if the thread exists in `ewr_porta_articles` with `article_exclude = 0` |
| `sticky` | `0` or `+150` | `+150` if `ewr_porta_articles.article_sticky = 1` |
| `usergroup` | `-100 ~ +80` | Matches both primary `user_group_id` and `secondary_group_ids`; when multiple groups match, the highest weight tier wins (see table below) |
| `freshness` | `0.00 ~ 100.00` | `ROUND(EXP(-(now - post_date) / 2592000) * 100, 2)` with a 30-day time constant (~`36.79` after 30 days, ~`4.98` after 90 days) |
| `engagement` | `0.00 ~ 60.00` | `LEAST(ROUND(LOG10(1 + views) * 3 + LOG10(1 + replies) * 8 + LOG10(1 + likes) * 10, 2), 60)` |
| `jitter` | `-20.00 ~ +19.99` | `ROUND((CRC32(CONCAT(thread_id, '-', seed)) % 4000) / 100 - 20, 2)` — deterministic for a given `seed`, adding variety without breaking pagination |
| `interest` | `0` (reserved) | Reserved slot for personalized interest scoring; currently always `0` |

::: details Click to view User Group Weight Table (USER_GROUP_WEIGHTS)

| User Group ID | Role | Weight |
| :---: | :--- | :---: |
| `3` | Site Administrator | `+80` |
| `20` | Co-Administrator | `+80` |
| `4` | Content Manager | `+60` |
| `18` | Super Moderator | `+60` |
| `22` | Tech Department | `+60` |
| `17` | Creator | `+40` |
| `23` | VIP | `+40` |
| `26` | ROM Author | `+40` |
| `27` | Community ROM Beta Group | `+40` |
| `2` | Registered Member (Base) | `+10` |
| `25` | Penalty Box (Demoted) | `-100` |
| Other | Unconfigured group | `0` |

> The server builds the `CASE WHEN` expression in descending order of weight, so if a user belongs to multiple groups, the highest-scoring tier always applies.

:::

---

## 5. Cover (`cover`) & Icon (`icon`) Resolution Rules

Each feed card provides both `cover` (primary card image) and `icon` (dedicated portal article icon). Both go through a three-tier fallback chain and an attachment permission gate on the server before being returned:

<div style="margin: 20px 0; overflow-x: auto;">
<svg viewBox="0 0 880 275" width="100%" style="max-width: 880px; display: block; margin: 0 auto; font-family: var(--vp-font-family-base, system-ui, sans-serif);" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Three-tier cover fallback and attachment permission gate">
  <defs>
    <marker id="arrow-cov" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--vp-c-text-3, #9ca3af)" />
    </marker>
  </defs>

  <!-- Step 1 -->
  <rect x="16" y="28" width="176" height="74" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="104" y="54" text-anchor="middle" font-size="12" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">Priority 1: DC Thumb</text>
  <text x="104" y="73" text-anchor="middle" font-size="9.5" fill="var(--vp-c-text-2, #6b7280)">DC_ThreadThumbnail_tempThumbUrl</text>
  <text x="104" y="89" text-anchor="middle" font-size="10" fill="var(--vp-c-text-2, #6b7280)">Non-empty, no "no_image"</text>

  <line x1="192" y1="65" x2="232" y2="65" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-cov)" />
  <text x="212" y="57" text-anchor="middle" font-size="10" fill="var(--vp-c-text-3, #9ca3af)">Miss</text>

  <!-- Step 2 -->
  <rect x="236" y="28" width="184" height="74" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="328" y="54" text-anchor="middle" font-size="12" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">Priority 2: Portal Icon</text>
  <text x="328" y="73" text-anchor="middle" font-size="10" fill="var(--vp-c-text-2, #6b7280)">ewr_porta_articles.article_icon</text>
  <text x="328" y="89" text-anchor="middle" font-size="10" fill="var(--vp-c-text-2, #6b7280)">Parse attach ID (type=attach)</text>

  <line x1="420" y1="65" x2="460" y2="65" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-cov)" />
  <text x="440" y="57" text-anchor="middle" font-size="10" fill="var(--vp-c-text-3, #9ca3af)">Miss</text>

  <!-- Step 3 -->
  <rect x="464" y="28" width="188" height="74" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="558" y="54" text-anchor="middle" font-size="12" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">Priority 3: First Image</text>
  <text x="558" y="73" text-anchor="middle" font-size="10" fill="var(--vp-c-text-2, #6b7280)">First image in first_post_id</text>
  <text x="558" y="89" text-anchor="middle" font-size="10" fill="var(--vp-c-text-2, #6b7280)">jpg / jpeg / png / gif / webp</text>

  <line x1="652" y1="65" x2="692" y2="65" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-cov)" />
  <text x="672" y="57" text-anchor="middle" font-size="10" fill="var(--vp-c-text-3, #9ca3af)">Miss</text>

  <!-- Null -->
  <rect x="696" y="40" width="144" height="50" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" />
  <text x="768" y="70" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-2, #6b7280)">cover = null</text>

  <!-- Merge lines to permission gate -->
  <path d="M 104 102 L 104 134 L 440 134" fill="none" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" />
  <path d="M 328 102 L 328 134" fill="none" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" />
  <path d="M 558 102 L 558 134 L 440 134" fill="none" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" />
  <line x1="440" y1="134" x2="440" y2="162" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-cov)" />

  <!-- Permission gate -->
  <rect x="220" y="166" width="440" height="84" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-warning-1, #d97706)" stroke-width="1.5" />
  <text x="440" y="192" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">Attachment Permission Gate: $thread-&gt;canViewAttachments()</text>
  <text x="440" y="213" text-anchor="middle" font-size="11" fill="var(--vp-c-tip-1, #10b981)">Allowed: return cover (3-tier fallback) &amp; icon (portal attach URL)</text>
  <text x="440" y="233" text-anchor="middle" font-size="11" fill="var(--vp-c-danger-1, #ef4444)">Denied: set both cover and icon to null to prevent image leaks</text>
</svg>
</div>

::: tip Difference Between `cover` and `icon`
- `cover` follows the three-tier fallback (**DC Thumbnail -> Portal Icon -> First Image Attachment in First Post**), making it ideal as the primary waterfall card image.
- `icon` comes exclusively from `ewr_porta_articles.article_icon` (only attachment URLs where `type = "attach"`), useful for badges or portal-specific visuals.
:::

---

## 6. Response Structure

### 6.1 Top-Level Envelope

| Field | Type | Description |
| :--- | :--- | :--- |
| `status` | `string` | Response status: `"success"` on success, `"error"` on failure |
| `userId` | `int` | Bound visitor user ID for the current request (`0` for guests) |
| `data` | `object` | Business payload (see below) |

### 6.2 `data` Object Fields

| Field | Type | Description |
| :--- | :--- | :--- |
| `page` | `object` | camelCase pagination object (`currentPage`, `lastPage`, `perPage`, `shown`, `total`, `hasMore`) |
| `seed` | `int` | Effective randomization seed for this response; send it back when loading subsequent pages |
| `pagination` | `object` | snake_case pagination object (semantically identical to `page`, kept for backward compatibility) |
| `feed` | `array<object>` | List of recommended thread cards |

#### Pagination Object Field Mapping (`page` / `pagination`)

| `page` (camelCase) | `pagination` (snake_case) | Type | Description |
| :--- | :--- | :--- | :--- |
| `currentPage` | `current_page` | `int` | Current page number |
| `lastPage` | `last_page` | `int` | Total number of pages (`1` when `total = 0`) |
| `perPage` | `per_page` | `int` | Effective page size for this request |
| `shown` | `shown` | `int` | Actual number of items returned on this page |
| `total` | `total` | `int` | Total candidate count visible to the current visitor |
| `hasMore` | `has_more` | `bool` | Whether more pages are available (`currentPage < lastPage`) |

### 6.3 `feed[]` Card Fields

| Field | Type | Nullable | Description |
| :--- | :--- | :---: | :--- |
| `thread_id` | `int` | No | Thread ID |
| `title` | `string` | No | Thread title |
| `excerpt` | `string` | No | Portal article excerpt (`ewr_porta_articles.article_excerpt`); empty string `""` if unconfigured or not a portal article |
| `date` | `int` | No | Thread creation time (Unix timestamp in seconds, `post_date`) |
| `score` | `float` | No | Composite recommendation score (sum of `score_detail` factors, rounded to 2 decimal places) |
| `score_detail` | `object` | No | Per-factor score breakdown (`freshness`, `featured`, `article`, `sticky`, `usergroup`, `engagement`, `jitter`, `interest`) |
| `is_featured` | `bool` | No | Whether the thread is in the XenPorta featured carousel |
| `is_article` | `bool` | No | Whether the thread is a non-excluded XenPorta portal article |
| `is_sticky` | `bool` | No | Whether the article is pinned on the portal |
| `icon` | `string \| null` | Yes | Public URL of the portal icon attachment; `null` if unconfigured or lacking attachment permission |
| `cover` | `string \| null` | Yes | Waterfall cover image URL (3-tier fallback); `null` if no image or lacking attachment permission |
| `node_id` | `int` | No | Forum node ID |
| `author` | `object` | No | Author info object (see below) |
| `stats` | `object` | No | Engagement statistics object (see below) |
| `url` | `string` | No | Canonical web URL of the thread |

#### Nested Object Fields

| Parent Object | Field | Type | Description |
| :--- | :--- | :--- | :--- |
| `author` | `user_id` | `int` | Author user ID |
| `author` | `username` | `string` | Author username |
| `author` | `avatar` | `string \| null` | Canonical URL of the author's small avatar (`s`); `null` if none |
| `author` | `user_group_id` | `int` | Author primary user group ID |
| `author` | `user_group_title` | `string` | Author primary user group title |
| `stats` | `views` | `int` | View count (`view_count`) |
| `stats` | `replies` | `int` | Reply count (`reply_count`) |
| `stats` | `likes` | `int` | First post reaction score (`first_post_reaction_score`) |

### 6.4 Success Response Example

```json
{
  "status": "success",
  "userId": 10086,
  "data": {
    "page": {
      "currentPage": 1,
      "lastPage": 12,
      "perPage": 20,
      "shown": 1,
      "total": 228,
      "hasMore": true
    },
    "seed": 499138,
    "pagination": {
      "current_page": 1,
      "last_page": 12,
      "per_page": 20,
      "shown": 1,
      "total": 228,
      "has_more": true
    },
    "feed": [
      {
        "thread_id": 1024,
        "title": "Xiaomi Pad 7 Flashing & Kernel Tuning Hands-On Guide",
        "excerpt": "A step-by-step walkthrough covering partition backups and kernel tuning after unlocking the bootloader...",
        "date": 1796800000,
        "score": 1442.85,
        "score_detail": {
          "freshness": 92.35,
          "featured": 1000,
          "article": 300,
          "sticky": 0,
          "usergroup": 40,
          "engagement": 22.18,
          "jitter": -11.68,
          "interest": 0
        },
        "is_featured": true,
        "is_article": true,
        "is_sticky": false,
        "icon": "https://example.com/data/attachments/0/102-xxx.jpg",
        "cover": "https://example.com/data/attachments/0/102-xxx.jpg",
        "node_id": 12,
        "author": {
          "user_id": 88,
          "username": "UotanCreator",
          "avatar": "https://example.com/data/avatars/s/0/88.jpg",
          "user_group_id": 17,
          "user_group_title": "Creator"
        },
        "stats": {
          "views": 1842,
          "replies": 36,
          "likes": 29
        },
        "url": "https://example.com/threads/1024/"
      }
    ]
  }
}
```

---

## 7. Client Pagination & `seed` Rotation Best Practices

To balance fresh content on every pull-to-refresh with minimal duplicates or skipped items during infinite scroll, clients should manage `seed` and `exclude_thread_ids` following this sequence:

<div style="margin: 20px 0; overflow-x: auto;">
<svg viewBox="0 0 860 290" width="100%" style="max-width: 860px; display: block; margin: 0 auto; font-family: var(--vp-font-family-base, system-ui, sans-serif);" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="App and API seed rotation sequence diagram">
  <defs>
    <marker id="arrow-seq" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--vp-c-brand-1, #3451b2)" />
    </marker>
    <marker id="arrow-seq-ret" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--vp-c-tip-1, #10b981)" />
    </marker>
  </defs>

  <!-- Actors -->
  <rect x="60" y="14" width="150" height="36" rx="8" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="135" y="37" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">Client App</text>

  <rect x="650" y="14" width="150" height="36" rx="8" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="725" y="37" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">Recommend API</text>

  <!-- Lifelines -->
  <line x1="135" y1="50" x2="135" y2="274" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" stroke-dasharray="5 4" />
  <line x1="725" y1="50" x2="725" y2="274" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" stroke-dasharray="5 4" />

  <!-- Step 1 -->
  <line x1="135" y1="82" x2="718" y2="82" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" marker-end="url(#arrow-seq)" />
  <text x="430" y="75" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-1, #1f2937)">① Initial load: GET /api/app-recommend/feed?page=1&amp;per_page=20 (no seed)</text>

  <!-- Step 2 -->
  <line x1="725" y1="118" x2="142" y2="118" stroke="var(--vp-c-tip-1, #10b981)" stroke-width="1.5" stroke-dasharray="6 3" marker-end="url(#arrow-seq-ret)" />
  <text x="430" y="111" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-2, #6b7280)">② Returns feed + seed = 499138 (hourly seed) + hasMore = true</text>

  <!-- Step 3 -->
  <line x1="135" y1="164" x2="718" y2="164" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" marker-end="url(#arrow-seq)" />
  <text x="430" y="157" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-1, #1f2937)">③ Load more: page=2&amp;seed=499138&amp;exclude_thread_ids=&lt;loaded IDs&gt; (max 200)</text>

  <!-- Step 4 -->
  <line x1="725" y1="200" x2="142" y2="200" stroke="var(--vp-c-tip-1, #10b981)" stroke-width="1.5" stroke-dasharray="6 3" marker-end="url(#arrow-seq-ret)" />
  <text x="430" y="193" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-2, #6b7280)">④ Same seed preserves jitter; returns stable page 2 results</text>

  <!-- Step 5 -->
  <line x1="135" y1="246" x2="718" y2="246" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" marker-end="url(#arrow-seq)" />
  <text x="430" y="239" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-1, #1f2937)">⑤ Pull-to-refresh: page=1&amp;seed=&lt;new random int&gt; (clear excludes, reshuffle)</text>
</svg>
</div>

::: tip Pagination Notes
- **Cross-Hour Boundary Protection**: If the client does not persist `data.seed` from the first page, crossing an hour boundary changes `floor(now / 3600)` and reshuffles the jitter mid-session. Always pass `data.seed` forward within the same browsing session.
- **Dynamic Content Drift**: Even with a fixed `seed`, newly published threads, edits, or rapid engagement spikes can still cause minor `OFFSET` shifts. Combine `exclude_thread_ids` (up to 200 IDs) with local client-side deduplication by `thread_id`.
:::

---

## 8. Error Responses

Authentication and business errors return a standard error envelope along with the corresponding HTTP status code:

```json
{
  "status": "error",
  "userId": 0,
  "data": {
    "httpCode": 401,
    "errorCode": "token_invalid",
    "message": "Token is expired or invalid"
  }
}
```

| HTTP Status | `errorCode` | Cause | Recommended Handling |
| :---: | :--- | :--- | :--- |
| `401` | `token_invalid` | Expired, invalid, revoked, or non-Access Token was provided | Trigger silent token refresh; if refresh fails, downgrade to guest request or prompt re-login |
| `403` | `account_unavailable` | The account associated with the token is banned or inactive | Clear local auth state and notify the user that the account is unavailable |
| `503` | — | Required XenPorta tables (`ewr_porta_articles` / `ewr_porta_features` / `ewr_porta_catlinks`) are missing; `RecommendService` throws `DomainException('门户推荐依赖未安装', 503)` | Verify the XenPorta addon installation and database tables on the server |
