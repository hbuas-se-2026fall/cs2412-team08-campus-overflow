# 燃尽图与数据底稿

> 生成日期：2026-12-10　维护：李增艳（SM）

## 一、文件清单

| 文件 | 内容 |
| --- | --- |
| `s0-burndown.png` | Sprint 0 燃尽图（10-22 至 10-31） |
| `s1-burndown.png` | Sprint 1 燃尽图（11-01 至 11-06） |
| `s2-burndown.png` | Sprint 2 燃尽图（11-07 至 11-18） |
| `s3-burndown.png` | Sprint 3 燃尽图（11-19 至 11-26） |
| `s4-burndown.png` | Sprint 4 燃尽图（11-27 至 12-02） |
| `all-burndown.png` | 项目总燃尽图（35 条故事 / 149 故事点） |
| `velocity.png` | 各 Sprint 纳入点与 Sprint 内完成点对比 |
| `burndown-data.csv` | 可核验底稿，每行一条故事 |

## 二、数据底稿说明

`burndown-data.csv` 字段：

- `故事编号`：交付口径的 PB 编号，与 `product-backlog.md` 一致。
- `故事点`：Planning Poker 估算值。
- `纳于Sprint`：该故事首次纳入的 Sprint。
- `完成日期`：承载该故事的 PR 合并日期，取自 GitHub，可逐条核对。
- `承载PR`：实现该故事的 PR 编号，文档类故事给出对应材料。

## 三、Sprint 汇总

| Sprint | 纳入故事点 | Sprint 内完成 | Sprint 结束时剩余 |
| --- | --- | --- | --- |
| S0 | 13 | 11 | 2 |
| S1 | 38 | 6 | 32 |
| S2 | 49 | 46 | 3 |
| S3 | 28 | 28 | 0 |
| S4 | 21 | 21 | 0 |

说明：

- S0 的 2 点为 PB-04（渐进式质量门禁），实际于 11-17 由 PR #67 合入，属于跨 Sprint 完成。
- S1 纳入 38 点，Sprint 内仅完成 6 点，其余 32 点顺延至 Sprint 2 集中合入。该现象与 `sprint-1.md` 记录的「交付延期」一致，未作美化。
- S2 至 S4 的 Sprint 内完成率分别为 93.9%、100%、100%。
- 全部 35 条故事最终均已完成，按最终口径完成率为 100%。

## 四、复现方式

数据为手工从 GitHub PR 列表提取后固化为 CSV。核对方法：

```bash
# 查看每个 Sprint 的合并 PR，与 CSV 的完成日期对照
gh pr list --state merged --limit 100 --json number,title,mergedAt
```

图中理想线按 Sprint 内工作日线性递减，实际线按当日累计已合并故事点计算，完成日期落在周末时归入之前最近的工作日。