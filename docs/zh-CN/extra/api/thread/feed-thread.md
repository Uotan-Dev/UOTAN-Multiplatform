---
title: 首页瀑布流推荐 (Feed)
description: Uotan Extra 首页瀑布流推荐接口 GET /api/app-recommend/feed 的完整协议说明、打分模型、封面兜底机制与客户端翻页最佳实践
---

# 首页瀑布流推荐 (`GET /api/app-recommend/feed`)

首页瀑布流推荐接口用于向 App 首页提供**翻页式**帖子推荐流。接口综合 **XenPorta 推荐位与门户状态、作者用户组、发布新鲜度、互动热度与小时级随机扰动** 进行排序，并按当前访客身份严格执行 XenForo 板块、主题与附件可见性校验。

::: info 接口概览
- **请求方式**：`GET`
- **接口路径**：`/api/app-recommend/feed`
- **路由前缀**：`app-recommend`
- **控制器入口**：`UotanExtra\Api\Controller\RecommendController::actionGetFeed()`
- **鉴权策略**：`#[AccessToken(TokenPolicy::OPTIONAL)]`（公开接口，游客无需登录即可访问；若携带 Token 则必须为有效 Access Token）
:::

---

## 1. 鉴权与访问策略

| 场景 | 请求头 `Authorization` | 绑定身份 | 响应结果 |
| :--- | :--- | :--- | :--- |
| 游客访问 | 不携带 | XenForo 游客 (`userId = 0`) | 正常返回游客可见的公开帖子 |
| 登录用户访问 | `Bearer <access_token>`（有效） | 对应注册用户 (`userId > 0`) | 正常返回该用户有权限查看的帖子 |
| 无效 / 过期 / 非 Access Token | `Bearer <invalid_token>` | 拒绝绑定 | `401` (`token_invalid`) |
| 账号封禁或状态异常 | `Bearer <banned_user_token>` | 拒绝绑定 | `403` (`account_unavailable`) |

::: warning 安全约束
1. 请勿在 URL Query 中传递 JWT，始终使用请求头 `Authorization: Bearer <access_token>`。
2. `Refresh Token`、`TFA Token` 或已吊销的 `Access Token` 均无法通过校验。
3. 服务端在绑定访客前会显式关闭 XenForo 原生 API 超级密钥的权限绕过，所有可见性与附件访问严格按真实访客权限计算。
:::

---

## 2. 请求处理全链路

<div style="margin: 20px 0; overflow-x: auto;">
<svg viewBox="0 0 920 260" width="100%" style="max-width: 920px; display: block; margin: 0 auto; font-family: var(--vp-font-family-base, system-ui, sans-serif);" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="请求处理全链路流程图">
  <defs>
    <marker id="arrow-pipe" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--vp-c-text-3, #9ca3af)" />
    </marker>
  </defs>

  <!-- Row 1 -->
  <rect x="16" y="24" width="150" height="72" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="91" y="52" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">1. 鉴权与身份绑定</text>
  <text x="91" y="72" text-anchor="middle" font-size="11" fill="var(--vp-c-text-2, #6b7280)">TokenPolicy::OPTIONAL</text>
  <text x="91" y="86" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">无 Token 绑定游客</text>

  <line x1="166" y1="60" x2="200" y2="60" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="204" y="24" width="156" height="72" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" />
  <text x="282" y="52" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">2. 参数清洗与兜底</text>
  <text x="282" y="72" text-anchor="middle" font-size="11" fill="var(--vp-c-text-2, #6b7280)">边界裁剪 / 枚举校验</text>
  <text x="282" y="86" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">exclude 去重上限 200</text>

  <line x1="360" y1="60" x2="394" y2="60" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="398" y="24" width="156" height="72" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" />
  <text x="476" y="52" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">3. 依赖与条件筛选</text>
  <text x="476" y="72" text-anchor="middle" font-size="11" fill="var(--vp-c-text-2, #6b7280)">校验 XenPorta 3 张表</text>
  <text x="476" y="86" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">visible + 时间/板块/分类</text>

  <line x1="554" y1="60" x2="588" y2="60" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="592" y="24" width="176" height="72" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-warning-1, #d97706)" stroke-width="1.5" />
  <text x="680" y="52" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">4. 权限白名单前置过滤</text>
  <text x="680" y="72" text-anchor="middle" font-size="11" fill="var(--vp-c-text-2, #6b7280)">先于 total 与 LIMIT 执行</text>
  <text x="680" y="86" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">canView() + nodeVisible()</text>

  <!-- Connector down -->
  <path d="M 680 96 L 680 124 L 220 124 L 220 152" fill="none" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <!-- Row 2 -->
  <rect x="110" y="156" width="220" height="76" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="220" y="184" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">5. 综合打分与分页查询</text>
  <text x="220" y="204" text-anchor="middle" font-size="11" fill="var(--vp-c-text-2, #6b7280)">按 recommend / latest / hot 排序</text>
  <text x="220" y="218" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">附加 thread_id DESC 保底稳定</text>

  <line x1="330" y1="194" x2="372" y2="194" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="376" y="156" width="220" height="76" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" />
  <text x="486" y="184" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">6. 批量组装卡片与封面兜底</text>
  <text x="486" y="204" text-anchor="middle" font-size="11" fill="var(--vp-c-text-2, #6b7280)">批量拉取作者、附件与三级封面</text>
  <text x="486" y="218" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">无附件权限时 cover / icon 置 null</text>

  <line x1="596" y1="194" x2="638" y2="194" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-pipe)" />

  <rect x="642" y="156" width="176" height="76" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-tip-1, #10b981)" stroke-width="1.5" />
  <text x="730" y="184" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">7. 封装标准响应体</text>
  <text x="730" y="204" text-anchor="middle" font-size="11" fill="var(--vp-c-text-2, #6b7280)">uotanSuccess()</text>
  <text x="730" y="218" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">page + pagination + seed + feed</text>
</svg>
</div>

---

## 3. 请求参数（Query Parameters）

所有参数均通过 URL Query 传递，全部可选，非法或越界值按对应规则自动裁剪或回退至兜底值：

| 参数名 | 类型 | 必填 | 默认 / 兜底值 | 取值范围 / 枚举 | 说明 |
| :--- | :--- | :---: | :--- | :--- | :--- |
| `page` | `int` | 否 | `1` (`DEFAULT_PAGE`) | `>= 1`（服务端上限 `1000000`） | 页码；小于 `1` 时裁剪为 `1` |
| `per_page` | `int` | 否 | `20` (`DEFAULT_PER_PAGE`) | `1 ~ 50` (`MAX_PER_PAGE`) | 每页数量；小于 `1` 取 `1`，大于 `50` 裁剪为 `50` |
| `days` | `int` | 否 | `90` (`DEFAULT_DAYS`) | `>= 0` | 候选时间窗口（只看最近 `x` 天内发布的帖子）；传 `0` 表示不限时间 |
| `sort` | `string` | 否 | `recommend` | `recommend` \| `latest` \| `hot` | 排序方式：`recommend`（综合推荐，默认）、`latest`（最新）、`hot`（热门）；非法值回退为 `recommend` |
| `type` | `string` | 否 | `all` | `all` \| `article` \| `featured` | 内容类型：`all`（全部，默认）、`article`（仅门户文章且未排除）、`featured`（仅推荐位）；非法值回退为 `all` |
| `node_id` | `int` | 否 | `0`（不限） | `>= 0` | 按板块过滤（仅匹配指定板块 ID，不自动包含子板块） |
| `category_id` | `int` | 否 | `0`（不限） | `>= 0` | 按分区分类过滤（对应 XenPorta 门户分类 `ewr_porta_catlinks.category_id`） |
| `user_id` | `int` | 否 | `0`（不限） | `>= 0` | 只看某位作者发布的帖子 |
| `exclude_thread_ids` | `string` | 否 | `""` | 逗号分隔正整数，最多 `200` 个 | 排除的帖子 ID 列表（如 `101,102,103`）；App 将已加载帖子传回避免重复推荐；服务端自动过滤非正整数、去重并截断至前 `200` 项 |
| `seed` | `int` | 否 | 当前小时种子 | `>= 0` | 排序随机种子（仅 `sort=recommend` 生效）。不传或 `0` 时默认使用 `floor(now / 3600)` 每小时自动轮换；下拉刷新传任意新正整数可强制换序；**翻页时保持同一 `seed` 以减少重漏** |

### 请求示例

::: code-group

```bash [默认综合推荐（游客）]
curl -X GET "https://example.com/api/app-recommend/feed?page=1&per_page=20"
```

```bash [登录用户翻页（携带 seed 与排重）]
curl -X GET "https://example.com/api/app-recommend/feed?page=2&per_page=20&sort=recommend&seed=499138&exclude_thread_ids=1024,1025,1026" \
  -H "Authorization: Bearer <access_token>"
```

```bash [按门户文章 + 分类 + 热门排序]
curl -X GET "https://example.com/api/app-recommend/feed?type=article&category_id=3&sort=hot&days=0"
```

:::

---

## 4. 排序与推荐打分模型

### 4.1 三种排序策略对比

| `sort` 取值 | 排序表达式 | 说明 |
| :--- | :--- | :--- |
| `recommend`（默认） | `(sc_freshness + sc_featured + sc_article + sc_sticky + sc_usergroup + sc_engagement + sc_jitter) DESC, thread_id DESC` | 综合推荐分倒序，同分按 `thread_id` 倒序保证分页稳定 |
| `latest` | `post_date DESC, thread_id DESC` | 按帖子发布时间从新到旧排序 |
| `hot` | `(view_count + reply_count * 10 + first_post_reaction_score * 20) DESC, thread_id DESC` | 按互动热度线性加权倒序 |

### 4.2 综合推荐打分构成（`sort = recommend`）

综合推荐分由 **7 个实时计算分项 + 1 个预留分项** 相加构成，总分与每项明细均会随 `score` / `score_detail` 返回：

<div style="margin: 20px 0; overflow-x: auto;">
<svg viewBox="0 0 880 340" width="100%" style="max-width: 880px; display: block; margin: 0 auto; font-family: var(--vp-font-family-base, system-ui, sans-serif);" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="综合推荐各维度分值范围图">
  <!-- Title -->
  <text x="20" y="26" font-size="14" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">综合推荐分项量级对比（score_detail）</text>
  <text x="20" y="44" font-size="11.5" fill="var(--vp-c-text-2, #6b7280)">零基准线左侧表示负向降权，右侧表示正向加权（对数/非线性刻度示意）</text>

  <!-- Zero axis -->
  <line x1="270" y1="62" x2="270" y2="316" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" stroke-dasharray="4 3" />
  <text x="270" y="332" text-anchor="middle" font-size="11" fill="var(--vp-c-text-3, #9ca3af)">0 分基准</text>

  <!-- Row 1: featured -->
  <text x="20" y="86" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">featured（推荐位）</text>
  <rect x="270" y="71" width="440" height="22" rx="5" fill="#4f46e5" opacity="0.88" />
  <text x="720" y="86" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">+1000（固定）</text>

  <!-- Row 2: article -->
  <text x="20" y="122" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">article（门户文章）</text>
  <rect x="270" y="107" width="250" height="22" rx="5" fill="#2563eb" opacity="0.85" />
  <text x="530" y="122" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">+300（未排除）</text>

  <!-- Row 3: sticky -->
  <text x="20" y="158" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">sticky（门户置顶）</text>
  <rect x="270" y="143" width="170" height="22" rx="5" fill="#0891b2" opacity="0.85" />
  <text x="450" y="158" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">+150（置顶叠加）</text>

  <!-- Row 4: freshness -->
  <text x="20" y="194" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">freshness（新鲜度）</text>
  <rect x="270" y="179" width="130" height="22" rx="5" fill="#059669" opacity="0.85" />
  <text x="410" y="194" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">0 ~ +100（指数衰减）</text>

  <!-- Row 5: usergroup -->
  <text x="20" y="230" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">usergroup（用户组）</text>
  <rect x="190" y="215" width="80" height="22" rx="5" fill="#dc2626" opacity="0.8" />
  <rect x="270" y="215" width="110" height="22" rx="5" fill="#d97706" opacity="0.85" />
  <text x="390" y="230" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">-100 ~ +80（多组取最高档）</text>

  <!-- Row 6: engagement -->
  <text x="20" y="266" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">engagement（互动）</text>
  <rect x="270" y="251" width="90" height="22" rx="5" fill="#7c3aed" opacity="0.85" />
  <text x="370" y="266" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">0 ~ +60（对数加权封顶）</text>

  <!-- Row 7: jitter -->
  <text x="20" y="302" font-size="12.5" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">jitter（随机扰动）</text>
  <rect x="242" y="287" width="28" height="22" rx="4" fill="#6b7280" opacity="0.7" />
  <rect x="270" y="287" width="28" height="22" rx="4" fill="#6b7280" opacity="0.7" />
  <text x="308" y="302" font-size="12" font-weight="600" fill="var(--vp-c-text-1, #1f2937)">-20.00 ~ +19.99（CRC32 种子稳定扰动）</text>
</svg>
</div>

| 维度 (`score_detail`) | 分值范围 | 计算公式 / 规则 |
| :--- | :--- | :--- |
| `featured` | `0` 或 `+1000` | 帖子存在于 `ewr_porta_features`（XenPorta 轮播推荐位）加 `1000` |
| `article` | `0` 或 `+300` | 帖子存在于 `ewr_porta_articles` 且 `article_exclude = 0` 加 `300` |
| `sticky` | `0` 或 `+150` | `ewr_porta_articles.article_sticky = 1` 加 `150` |
| `usergroup` | `-100 ~ +80` | 同时匹配主用户组 `user_group_id` 与附加组 `secondary_group_ids`，命中多组取最高权重档（见下表） |
| `freshness` | `0.00 ~ 100.00` | `ROUND(EXP(-(now - post_date) / 2592000) * 100, 2)`，时间常数 30 天（30 天后约为 `36.79` 分，90 天后约为 `4.98` 分） |
| `engagement` | `0.00 ~ 60.00` | `LEAST(ROUND(LOG10(1 + views) * 3 + LOG10(1 + replies) * 8 + LOG10(1 + likes) * 10, 2), 60)` |
| `jitter` | `-20.00 ~ +19.99` | `ROUND((CRC32(CONCAT(thread_id, '-', seed)) % 4000) / 100 - 20, 2)`，同一 `seed` 下顺序稳定，打破固定列表观感 |
| `interest` | `0`（预留） | 用户兴趣推荐预留位，当前恒为 `0` |

::: details 点击查看用户组加权明细表（USER_GROUP_WEIGHTS）

| 用户组 ID | 角色说明 | 权重分值 |
| :---: | :--- | :---: |
| `3` | 站长 | `+80` |
| `20` | 副站长 | `+80` |
| `4` | 内容管理 | `+60` |
| `18` | 超级版主 | `+60` |
| `22` | 技术部门 | `+60` |
| `17` | 创作者 | `+40` |
| `23` | VIP | `+40` |
| `26` | ROM 作者 | `+40` |
| `27` | 社区 ROM 内测组 | `+40` |
| `2` | 已注册用户（基础） | `+10` |
| `25` | 小黑屋（降权） | `-100` |
| 其他 | 未配置用户组 | `0` |

> 服务端按权重降序生成 `CASE WHEN`，因此当用户同时属于多个用户组时，总是命中分值最高的那一档。

:::

---

## 5. 封面（`cover`）与图标（`icon`）生成规则

瀑布流卡片同时提供 `cover`（卡片主封面）和 `icon`（门户文章独立图标），两者在服务端经过三级兜底与附件权限校验后输出：

<div style="margin: 20px 0; overflow-x: auto;">
<svg viewBox="0 0 880 275" width="100%" style="max-width: 880px; display: block; margin: 0 auto; font-family: var(--vp-font-family-base, system-ui, sans-serif);" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="封面三级兜底与附件权限校验流程">
  <defs>
    <marker id="arrow-cov" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--vp-c-text-3, #9ca3af)" />
    </marker>
  </defs>

  <!-- Step 1 -->
  <rect x="16" y="28" width="176" height="74" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="104" y="54" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">优先级 1：DC 缩略图</text>
  <text x="104" y="73" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">DC_ThreadThumbnail_tempThumbUrl</text>
  <text x="104" y="89" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">非空且不含 no_image</text>

  <line x1="192" y1="65" x2="232" y2="65" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-cov)" />
  <text x="212" y="57" text-anchor="middle" font-size="10" fill="var(--vp-c-text-3, #9ca3af)">缺失</text>

  <!-- Step 2 -->
  <rect x="236" y="28" width="184" height="74" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="328" y="54" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">优先级 2：门户图标</text>
  <text x="328" y="73" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">ewr_porta_articles.article_icon</text>
  <text x="328" y="89" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">解析 type = attach 的附件 ID</text>

  <line x1="420" y1="65" x2="460" y2="65" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-cov)" />
  <text x="440" y="57" text-anchor="middle" font-size="10" fill="var(--vp-c-text-3, #9ca3af)">缺失</text>

  <!-- Step 3 -->
  <rect x="464" y="28" width="188" height="74" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="558" y="54" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">优先级 3：首楼图片附件</text>
  <text x="558" y="73" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">first_post_id 关联的首张图片</text>
  <text x="558" y="89" text-anchor="middle" font-size="10.5" fill="var(--vp-c-text-2, #6b7280)">jpg / jpeg / png / gif / webp</text>

  <line x1="652" y1="65" x2="692" y2="65" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-cov)" />
  <text x="672" y="57" text-anchor="middle" font-size="10" fill="var(--vp-c-text-3, #9ca3af)">缺失</text>

  <!-- Null -->
  <rect x="696" y="40" width="144" height="50" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" />
  <text x="768" y="70" text-anchor="middle" font-size="12.5" font-weight="700" fill="var(--vp-c-text-2, #6b7280)">cover = null</text>

  <!-- Merge lines to permission gate -->
  <path d="M 104 102 L 104 134 L 440 134" fill="none" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" />
  <path d="M 328 102 L 328 134" fill="none" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" />
  <path d="M 558 102 L 558 134 L 440 134" fill="none" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" />
  <line x1="440" y1="134" x2="440" y2="162" stroke="var(--vp-c-text-3, #9ca3af)" stroke-width="1.5" marker-end="url(#arrow-cov)" />

  <!-- Permission gate -->
  <rect x="260" y="166" width="360" height="84" rx="10" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-warning-1, #d97706)" stroke-width="1.5" />
  <text x="440" y="192" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">附件权限闸门：$thread-&gt;canViewAttachments()</text>
  <text x="440" y="213" text-anchor="middle" font-size="11.5" fill="var(--vp-c-tip-1, #10b981)">通过：返回 cover（三级兜底）与 icon（门户图标附件 URL）</text>
  <text x="440" y="233" text-anchor="middle" font-size="11.5" fill="var(--vp-c-danger-1, #ef4444)">未通过：cover 与 icon 统一置为 null，防止受限图片泄漏</text>
</svg>
</div>

::: tip `cover` 与 `icon` 的区别
- `cover` 按 **DC 缩略图 -> 门户图标 -> 首楼第一张图片附件** 三级兜底，适合直接作为瀑布流卡片大图展示。
- `icon` 仅来源于 `ewr_porta_articles.article_icon`（且仅限 `type = "attach"` 的附件 URL），可用于角标或门户专属标识。
:::

---

## 6. 响应结构

### 6.1 顶层响应包体

| 字段 | 类型 | 说明 |
| :--- | :--- | :--- |
| `status` | `string` | 响应状态：成功为 `"success"`，失败为 `"error"` |
| `userId` | `int` | 当前请求绑定的访客用户 ID；游客访问时为 `0` |
| `data` | `object` | 业务数据体（结构见下表） |

### 6.2 `data` 字段说明

| 字段 | 类型 | 说明 |
| :--- | :--- | :--- |
| `page` | `object` | 驼峰风格分页对象（`currentPage`, `lastPage`, `perPage`, `shown`, `total`, `hasMore`） |
| `seed` | `int` | 本次实际生效的随机种子；翻页时建议回传此值 |
| `pagination` | `object` | 下划线风格分页对象（与 `page` 语义一致，保留历史兼容） |
| `feed` | `array<object>` | 推荐列表（瀑布流卡片数据数组） |

#### 分页对象字段对照（`page` / `pagination`）

| `page`（驼峰） | `pagination`（下划线） | 类型 | 说明 |
| :--- | :--- | :--- | :--- |
| `currentPage` | `current_page` | `int` | 当前页码 |
| `lastPage` | `last_page` | `int` | 总页数（当 `total = 0` 时为 `1`） |
| `perPage` | `per_page` | `int` | 本次请求生效的每页数量 |
| `shown` | `shown` | `int` | 本页实际返回的条目数 |
| `total` | `total` | `int` | 当前访客权限下可见的候选总数 |
| `hasMore` | `has_more` | `bool` | 是否还有下一页（`currentPage < lastPage`） |

### 6.3 `feed[]` 单条卡片字段说明

| 字段 | 类型 | 可为 `null` | 说明 |
| :--- | :--- | :---: | :--- |
| `thread_id` | `int` | 否 | 帖子 ID |
| `title` | `string` | 否 | 帖子标题 |
| `excerpt` | `string` | 否 | 门户文章摘要（`ewr_porta_articles.article_excerpt`）；未配置或非门户帖为空字符串 `""` |
| `date` | `int` | 否 | 发帖时间（Unix 秒级时间戳，`post_date`） |
| `score` | `float` | 否 | 综合推荐总分（等于 `score_detail` 各分项之和，保留 2 位小数） |
| `score_detail` | `object` | 否 | 推荐分项明细（含 `freshness`, `featured`, `article`, `sticky`, `usergroup`, `engagement`, `jitter`, `interest`） |
| `is_featured` | `bool` | 否 | 是否在 XenPorta 推荐位（轮播）中 |
| `is_article` | `bool` | 否 | 是否为 XenPorta 门户文章（且未被排除） |
| `is_sticky` | `bool` | 否 | 是否在门户置顶 |
| `icon` | `string \| null` | 是 | 门户图标附件公网 URL；无配置或无附件查看权限时为 `null` |
| `cover` | `string \| null` | 是 | 瀑布流封面图 URL（三级兜底）；无图或无附件查看权限时为 `null` |
| `node_id` | `int` | 否 | 所属板块 ID |
| `author` | `object` | 否 | 作者信息对象（见下表） |
| `stats` | `object` | 否 | 帖子互动统计对象（见下表） |
| `url` | `string` | 否 | 帖子规范化网页链接 |

#### 嵌套对象字段说明

| 所属对象 | 字段 | 类型 | 说明 |
| :--- | :--- | :--- | :--- |
| `author` | `user_id` | `int` | 作者用户 ID |
| `author` | `username` | `string` | 作者用户名 |
| `author` | `avatar` | `string \| null` | 作者小尺寸头像规范化 URL（`s`），无头像时为 `null` |
| `author` | `user_group_id` | `int` | 作者主用户组 ID |
| `author` | `user_group_title` | `string` | 作者主用户组名称 |
| `stats` | `views` | `int` | 浏览量（`view_count`） |
| `stats` | `replies` | `int` | 回复数（`reply_count`） |
| `stats` | `likes` | `int` | 首楼点赞/回应分（`first_post_reaction_score`） |

### 6.4 成功响应示例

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
        "title": "小米平板 7 刷机与内核调优实战指南",
        "excerpt": "本文详细介绍 Bootloader 解锁后的分区备份与内核调优步骤...",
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
          "user_group_title": "创作者"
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

## 7. 客户端翻页与 `seed` 轮换最佳实践

为了在兼顾“每次刷新有新鲜感”与“向下翻页尽量不重不漏”之间取得平衡，客户端推荐按以下时序管理 `seed` 与 `exclude_thread_ids`：

<div style="margin: 20px 0; overflow-x: auto;">
<svg viewBox="0 0 860 290" width="100%" style="max-width: 860px; display: block; margin: 0 auto; font-family: var(--vp-font-family-base, system-ui, sans-serif);" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="App 与服务端 seed 轮换交互时序图">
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
  <text x="135" y="37" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">客户端 App</text>

  <rect x="650" y="14" width="150" height="36" rx="8" fill="var(--vp-c-bg-soft, #f6f6f7)" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" />
  <text x="725" y="37" text-anchor="middle" font-size="13" font-weight="700" fill="var(--vp-c-text-1, #1f2937)">Recommend API</text>

  <!-- Lifelines -->
  <line x1="135" y1="50" x2="135" y2="274" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" stroke-dasharray="5 4" />
  <line x1="725" y1="50" x2="725" y2="274" stroke="var(--vp-c-divider, #d1d5db)" stroke-width="1.5" stroke-dasharray="5 4" />

  <!-- Step 1 -->
  <line x1="135" y1="82" x2="718" y2="82" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" marker-end="url(#arrow-seq)" />
  <text x="430" y="75" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-1, #1f2937)">① 首次进入首页：GET /api/app-recommend/feed?page=1&amp;per_page=20（不传 seed）</text>

  <!-- Step 2 -->
  <line x1="725" y1="118" x2="142" y2="118" stroke="var(--vp-c-tip-1, #10b981)" stroke-width="1.5" stroke-dasharray="6 3" marker-end="url(#arrow-seq-ret)" />
  <text x="430" y="111" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-2, #6b7280)">② 返回 feed + seed = 499138（当前小时种子）+ hasMore = true</text>

  <!-- Step 3 -->
  <line x1="135" y1="164" x2="718" y2="164" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" marker-end="url(#arrow-seq)" />
  <text x="430" y="157" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-1, #1f2937)">③ 上拉加载下一页：page=2&amp;seed=499138&amp;exclude_thread_ids=已加载ID（上限200）</text>

  <!-- Step 4 -->
  <line x1="725" y1="200" x2="142" y2="200" stroke="var(--vp-c-tip-1, #10b981)" stroke-width="1.5" stroke-dasharray="6 3" marker-end="url(#arrow-seq-ret)" />
  <text x="430" y="193" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-2, #6b7280)">④ 同一种子保持 jitter 一致，返回稳定第 2 页数据</text>

  <!-- Step 5 -->
  <line x1="135" y1="246" x2="718" y2="246" stroke="var(--vp-c-brand-1, #3451b2)" stroke-width="1.5" marker-end="url(#arrow-seq)" />
  <text x="430" y="239" text-anchor="middle" font-size="11.5" fill="var(--vp-c-text-1, #1f2937)">⑤ 用户下拉刷新：page=1&amp;seed=随机新正整数（清空排重列表，强制换序）</text>
</svg>
</div>

::: tip 翻页注意事项
- **跨整点翻页保护**：如果不记录服务端返回的 `seed`，恰好跨整点翻页时会触发 `floor(now / 3600)` 变更，导致随机扰动变化、列表重新洗牌。务必在同一次浏览会话内透传 `data.seed`。
- **动态内容提示**：即使固定 `seed`，若翻页期间有新帖发布、帖子被编辑或互动数显著变化，偏移分页（`OFFSET`）仍可能出现轻微位移，建议配合 `exclude_thread_ids`（最多 200 个）与客户端本地 `thread_id` 去重。
:::

---

## 8. 错误响应说明

鉴权与业务错误统一返回标准错误包体并附带对应 HTTP 状态码：

```json
{
  "status": "error",
  "userId": 0,
  "data": {
    "httpCode": 401,
    "errorCode": "token_invalid",
    "message": "Token 已过期或无效"
  }
}
```

| HTTP 状态码 | `errorCode` | 触发原因 | 处理建议 |
| :---: | :--- | :--- | :--- |
| `401` | `token_invalid` | 携带了过期、无效、已吊销或非 Access 类型的 Token | 触发客户端静默刷新 Token，刷新失败后降级为游客请求或引导重新登录 |
| `403` | `account_unavailable` | 当前 Token 对应账号已被封禁或未处于有效状态 | 清理本地登录态并提示账号不可用 |
| `503` | — | 服务端缺少 XenPorta 依赖表（`ewr_porta_articles` / `ewr_porta_features` / `ewr_porta_catlinks`），`RecommendService` 抛出 `DomainException('门户推荐依赖未安装', 503)` | 检查服务端 XenPorta 插件安装与数据库状态 |
