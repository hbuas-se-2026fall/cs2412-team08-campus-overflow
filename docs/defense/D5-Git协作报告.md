# D5 · Git/GitHub 协作报告

- 仓库：`hbuas-se-2026fall/cs2412-team08-campus-overflow`
- 负责人：张嘉雨（`ember216`）
- 统计时间：PR 合并 / 开放状态刷新至 2026-12-15；提交数、Review 条数与日期分布为 2026-12-10 快照；数据来源：GitHub REST API + 本地 `git log`
- 对应上台讲稿：第 10 页「Git 协作」，0.5 分钟

## 一、仓库基本信息

| 项 | 内容 |
| --- | --- |
| 仓库地址 / 最终标签 | `https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow`；标签 `v1.0.0`（任务口径 `v1.0-final`），Release 2026-12-02 发布 |
| main 分支保护规则 | 分支名 `main`；合并前必须发起 PR；要求 **1** 名 Approve；合并前对话须解决（Require conversation resolution）；未在规则层强制状态检查（CI）通过，未要求 Code Owner 评审 |
| 总提交数（不含合并提交，现行版本，12-10 快照） | **154** |
| 合并 PR 数 / 关闭 Issue 数 | **56** / **47**（普通 Issue 共 53：关闭 47、开放 6；Issue 由 PO / SM 统一建卡，对应用户故事与任务） |

![main 分支保护规则](branch-protection.png)

图 1-1　main 分支保护规则（Require approvals = 1；Require conversation resolution 已勾选；Require status checks 未勾选）

## 二、协作流程与分支策略

全队变更统一走 GitHub Flow，不在主干直接提交：

1. 从 `main` 拉短生命周期功能分支，命名按类型 + 上下文：`feature/US-xx-xxx`、`fix/xx-xxx`、`test/xxx`、`docs/xxx`；
2. 提交后发起 Pull Request，分支保护要求 **1 名 Approve**、合并前对话解决；团队流程上要求 CI 后端构建、前端构建、发布作业跑绿后再合并（规则层未强制状态检查）；
3. 评审意见分「阻塞项 / 建议项」：阻塞项必须改完复核，建议项不挡合并、登记到后续收口；
4. 合入方式为 Merge Commit；文档与代码分支按内容拆分，避免一个 PR 混多类变更。

### 提交规范

采用约定式提交（Conventional Commits），类型前缀 `feat / fix / test / docs / chore / refactor`，必要时关联 Issue / 用户故事编号：

```
feat(question): 支持为问题添加 1–5 个标签 (#12)
fix(vote): 修复重复投票导致票数错误 (#45)
test(answer): 补充非提问者采纳答案的越权测试
docs(readme): 补充 docker compose 启动说明
```

## 三、PR 总体统计

截至 2026-12-15，现行版本远端 PR 共 **69** 个（56 已合并 + 7 开放 + 6 关闭未合并）：

| 状态 | 数量 | 说明 |
| --- | --- | --- |
| 已合并 | **56** | 进入 `main` |
| 开放（open） | 7 | 均为答辩过程文档 PR，待评审合并：#125（D4 测试报告）、#134（D3）、#135（D5 本报告）、#139（D8 个人贡献）、#140（D2）、#141（D8 个人贡献）、#142（D8 个人贡献） |
| 关闭未合并 | 6 | 拆分稿、被后续 PR 替代或分支偏差，未合入主干（#22、#23、#27、#29、#92、#100） |

### 按作者分布（PR / 合并）

| 成员 | GitHub | PR 数 | 已合并 |
| --- | --- | --- | --- |
| 邹园园 | `zouyuanyuan27` | 22 | 20 |
| 张嘉雨 | `ember216` | 11 | 9 |
| 秦悦 | `qy2026932` | 11 | 10 |
| 王钰滢 | `wtr999-jpg` | 10 | 11 |
| 李增艳 | `LZY901-art` | 7 | 6 |

> 五人合并数合计 56，与总合并数一致。PR 发起数为 12-10 快照；已合并数按 12-15 状态更新（新增 #137 邹园园、#138 王钰滢）。

## 四、成员贡献统计

| 成员 | 提交数（不含合并） | 合并 PR | 参与 Review 的 PR 数 | 评审条数 | 关闭 Issue | 主要负责模块 / 目录 |
| --- | --- | --- | --- | --- | --- | --- |
| 邹园园 | 50 | 20 | 22 | 32 | 0 | PO：Backlog / 用户故事地图 / 看板、仓库初始化与分支保护 |
| 张嘉雨 | 29 | 9 | 18 | 22 | 0 | co-qa 问答上下文、reputation 声誉、前端工程初始化、CI 镜像发布 |
| 秦悦 | 39 | 10 | 17 | 27 | 2 | 投票 / 采纳 / 评论 / 热门标签应用层与单测、质量工具链与监控 |
| 王钰滢 | 18 | 11 | 20 | 31 | 0 | 后端业务、SonarQube / JaCoCo 质量门禁、部署编排 |
| 李增艳 | 18 | 6 | 11 | 12 | 45 | Scrum 流程 / 看板 / 过程文档、跨模块 Bug 修复与 ADR |
| **合计** | **154** | **56** | — | — | **47** | — |

> 表注：评审条数含 APPROVED、CHANGES_REQUESTED 与 COMMENTED 三类；COMMENTED / CHANGES_REQUESTED 为先提修改意见、计入实质意见。本人 22 条评审中 COMMENTED 4 条（#118 ×3、#119 ×1），其余 18 条为 APPROVED。关闭 Issue 按 Issue 创建者统计（Issue 多由 SM / PO 统一建卡后关闭）。代码行数受格式化、自动生成代码与依赖文件影响较大，只作参考，不作为主要贡献依据。本表提交数、评审条数为 12-10 快照，合并 PR 列已刷新至 12-15。

![成员提交贡献](insights-contributors.png)

图 4-1　成员提交贡献（Insights Contributors，时间范围 All、指标 commits；截图为仓库全历史画面，表内五人提交 50 / 39 / 29 / 18 / 18 为现行版本口径）

### 统计命令

下列命令在仓库根目录运行（PR / Review 统计需 GitHub CLI `gh`；Review 与 Issue 数另经 GitHub REST API 复核）。本仓经历 #13 reset，提交与 PR 均按现行版本分界（reset 之后、#18 起）过滤，第一版作废内容不计入。

```bash
# 每人提交数（不含合并提交）
git shortlog -sne --no-merges main

# 已合并 PR 按作者统计
gh pr list --state merged --limit 500 \
  --json author --jq '.[].author.login' | sort | uniq -c

# 每人提交的 Review 次数
gh pr list --state merged --limit 500 --json number --jq '.[].number' \
  | xargs -I % gh api repos/hbuas-se-2026fall/cs2412-team08-campus-overflow/pulls/%/reviews \
      --jq '.[].user.login' | sort | uniq -c

# 按日期统计提交分布
git log --no-merges --date=short --pretty=format:'%ad' main | sort | uniq -c
```

## 五、本人现行版本贡献 PR

> **版本分界**：项目在 2026-10-30 经 #13「reset to course framework」清空仓库、回到空仓库状态，第一版内容全部作废；自 #18（2026-10-31）起为现行版本。下表只列现行版本合入主干、属于答辩交付范围的 PR。
>
> **现行口径**（见第三、四节）：本人现行共发起 11 个 PR、合并 9 个。其余 3 个未列入本表：#22、#23 为关闭未合并的早期拆分稿；#24 为 Lab1 自我介绍过程稿，已合并但非答辩交付物，故未列入（表内 8 条 + #24，合计合并 9 个）。

| PR | 状态 | 标题 |
| --- | --- | --- |
| [#25](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/25) | 已合并 | docs(backlog): 用户故事地图 v3.0 基于 PB 编号重制 |
| [#30](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/30) | 已合并 | docs(ddd): Lab3 上下文映射图 Context Map |
| [#58](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/58) | 已合并 | feat(frontend): Lab5 前端工程初始化与 API 封装 |
| [#66](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/66) | 已合并 | [PB-07] 个人资料更新 + [PB-09] 禁用违规账号 |
| [#87](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/87) | 已合并 | [PB-19~PB-25] Reputation 声誉与激励：领域模型 + application 用例骨架 |
| [#103](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/103) | 已合并 | docs(team): 团队代码评审清单 v1.0（Lab 7） |
| [#115](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/115) | 已合并 | ci(cicd): Lab8 Step4 —— v* 标签推送镜像至 GHCR 并自动创建 Release |
| [#116](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/116) | 已合并 | chore(ci): release 触发条件对齐 ref_type=='tag' |

## 六、Code Review 示例

选取归档最完整的两条有实质意见的评审，按表 20 回填作者后续修改与提交。

| PR | 作者 | 评审人 | 评审意见摘要 | 作者的修改 | 修改提交 |
| --- | --- | --- | --- | --- | --- |
| [#106](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/106) | 邹园园 | 张嘉雨、王钰滢 | 建议补缺账户口径：`summary` 缺失补 0、`reputations` 批量不补默认值，两者差异应有用例覆盖 | 补充声誉批量查询缺失用户用例，补齐缺账户口径 | `b1b16a5` |
| [#119](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/pull/119) | 邹园园 | 张嘉雨 | README 三处口径建议：ADR 条数与索引死链、文档计数核不到对应口径、测试方法数与运行用例数混写 | 按意见修正 README：测试口径改为 264 个测试方法（261 `@Test` + 3 `@ParameterizedTest`），文档计数细化分类，ADR 索引补 010/011 | `d16c3b7` |

### 示例一：PR #106（声誉模块边界测试）

- 结论：**APPROVED**，未发现阻塞问题；本地复跑声誉模块 56 例全绿（0 失败 / 错误 / 跳过），本 PR 新增 28 例。

**评审意见摘录（本人）**

> 总体：通过（APPROVED），未发现阻塞问题。本地复跑声誉模块单测 56 例全绿（0 失败 / 错误 / 跳过），编译通过；本 PR 新增 28 例。断言都落到具体状态、winnerId、余额数值、过期时间、异常类型或 Mockito 交互，与生产实现逐条比对一致（账户不存在 REP-4001、流水越权 REP-3002、悬赏角色 / 关闭 / 积分 10~500 / 天数 1~14、重复结算 REP-2002、自领自赏 REP-1007、冻结 / 支出 / 退款余额推演、徽章阈值、学期划分、排行榜幂等、总榜 / 周期榜读取来源等）。
>
> 建议级（不阻塞合并）：
> 1. `ReputationApiImplTest` 偏薄：未覆盖缺账户口径——`summary` 缺失补 0、`reputations` 批量不补默认值，两者差异未测；
> 2. `BadgeServiceTest` 仅授予 + 幂等两条，阈值匹配由领域 `BadgePolicy` 测试兜底，可接受；
> 3. PR 描述的应用层 91.7%、领域 89.3% 覆盖率与全仓 182 例口径，本地仅复跑声誉模块 56 例，覆盖率数字与全仓用例未复算。

> 后续核对：建议 1 的两组口径在作者提交 `b1b16a5` 已补齐（缺账户记零、批量不补默认值均有用例覆盖）。

### 示例二：PR #119（README 交付状态重写）

- 结论：**APPROVED**；纯文档改动，方向可合；作者按意见回填三处统计口径后通过。

**评审意见摘录（本人）**

> 总体：纯文档改动，方向可合；3 处统计数字建议回填准确后再定。已核对一致：演示账号 6 个与 `DemoDataSeeder` 一致；前端 6 例 Vitest、11 个页面；覆盖率 qa 99.0 / reputation 89.3 / discovery 79.6 / identity 72.0 与 `sprint-4` 记录一致；标签账本与远端 tag 一致；路线 A/B 命令与 compose、`.env.example` 一致。
>
> 建议修正（非代码阻塞）：
> 1. ADR 条数与死链：正文三处「11 条」与索引 9 条、实际落盘口径互不一致，001–008 链接点开 404，010 未进索引；
> 2. 文档计数：73 份 / 13 目录在仓库核不到对应口径，建议按 `docs/` 实际重新统计回填；
> 3. 测试口径：「265 个 `@Test`」把测试方法数与运行用例数混写，建议分开写。

> 后续核对：作者在提交 `d16c3b7` 修正 README——测试口径改为「264 个测试方法（261 `@Test` + 3 `@ParameterizedTest`）」，文档计数按 Markdown / feature / 图 / PDF / CSV 分类细化，并在 ADR 索引补齐 010、011；本人复核后结论为 APPROVED。

## 七、提交时间分布

按提交日期统计（不含合并提交，现行版本合计 154，12-10 快照）：

| 日期 | 提交数 | 日期 | 提交数 |
| --- | --- | --- | --- |
| 2026-10-31 | 35 | 2026-11-18 | 9 |
| 2026-11-01 | 3 | 2026-11-19 | 8 |
| 2026-11-05 | 7 | 2026-11-25 | 6 |
| 2026-11-06 | 13 | 2026-11-26 | 18 |
| 2026-11-12 | 5 | 2026-11-28 | 28 |
| 2026-11-13 | 1 | 2026-11-29 | 3 |
| 2026-11-16 | 1 | 2026-12-02 | 11 |
| 2026-11-17 | 5 | 2026-12-03 | 1 |

![提交活动分布](insights-commit-activity.png)

图 7-1　提交活动分布（Insights Commits，按周统计；截图为仓库全历史画面，上表按日期数字为现行版本口径）

> 提交集中在各 Sprint 收尾与 Lab 节点（10-31、11-26、11-28、12-02），与迭代节奏一致。

## 八、协作问题复盘

**返工案例：版本重置与 Sprint 1 问答模块拆分过细。** 项目先经历一次整体重置（#13 清空仓库回空框架，第一版作废）；重置后又把问答模块拆成 #14（问题发布领域工厂）、#15（回答提交领域工厂）、#16（应用层用例）等多个小 PR，领域工厂与应用用例的边界在迭代中反复调整，这批分支与主干出现偏差，最终关闭未合并，由后续合入版本统一承接。教训：用户故事拆分到可独立验收的粒度即可，领域对象相关的工厂 / 用例不宜拆得过碎，避免同一聚合内多次返工。

**集成偏差处理：#107 分支落后主干同步对齐。** 该质量门禁分支开发期间，主干连续合入 #102/#103/#105/#106，分支与主干出现差异；合入前通过 `chore: 同步 main（合并 #102/#103/#105/#106）` 对齐主干，再走 CI 与评审。预防措施：长周期分支定期同步主干，PR 描述用 `Closes #` 关联 Issue，保证故事、代码、测试可互相追溯。

## 九、质量门禁与 CI 配合

- 主干保护：分支规则要求 1 名 Approve、合并前对话解决；CI 状态检查未在规则层强制，团队约定 CI 作业跑绿后再合并；
- 后端：多模块 `mvn verify` 单测与覆盖率门禁（门槛 0.70）、ArchUnit 守分层依赖方向；集成测试按 ADR-010 本阶段 `continue-on-error`，未在容器环境实跑的状态如实登记为观察项；
- 前端：`typecheck` 与生产 `build` 通过；
- 发布：标签 `v*` 触发 GHCR 双镜像构建与 Release（#115 / #116）。

## 十、上台讲稿（第 10 页 · Git 协作 · 0.5 分钟）

> 协作上全队走 GitHub Flow：所有改动开 feature 分支、提 PR，经一名非作者评审 Approve 后合主干，不直推 main。现行版本累计 150 余次提交、50 余个合并 PR；我本人发起 11 个 PR、合并 9 个，并在 18 个 PR 上提交了 22 条评审，重点核对领域层边界、事务与异常码、测试断言是否落到具体状态。评审意见分阻塞与建议两级，阻塞项改完复核，建议项登记到收口清单跟进。
