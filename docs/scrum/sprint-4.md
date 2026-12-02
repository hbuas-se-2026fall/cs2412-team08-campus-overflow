# Sprint 4 过程记录：稳定化与发布

- 周期：2026-11-27 ~ 2026-12-02（第 8 周）
- 版本标签：**未打 `v1.0.0`**（计划项，待收口）
- 记录人：李增艳（SM）｜整理：邹园园（PO）
- 关联材料：`docs/scrum/sprint-4-planning.md`、`docs/scrum/sprint-4-review.md`、`docs/retro/sprint-4.md`（本地待提交）

## 一、Sprint 目标

在不破坏任何质量门禁的前提下打磨体验、补齐可观测性，完成 `v1.0.0` 发布与最终答辩；按剩余容量完成 PO 选定的 Identity 扩展。

## 二、范围与纳入项

| 编号 | 内容 | 负责人 | 计划 | 实际 |
| --- | --- | --- | --- | --- |
| PB-40 | 管理员禁用账号（含会话清理与审计） | 王钰滢/李增艳 | 完成 | 部分（禁用入口在 #66/#101，会话清理按主体名索引在后续 ADR 记录） |
| PB-42 | 前端分页、骨架屏、错误重试、Markdown 预览与代码高亮 | 邹园园 | 完成 | 完成（#101/#105） |
| PB-44 | Grafana 面板（积压、死信、对账不一致、p95、5xx） | 李增艳 | 完成 | 完成（#114，6 面板） |
| PB-46 | Release（镜像 + 部署说明） | 张嘉雨 | 完成 | 完成（#115/#116，GHCR + Release） |
| PB-47 | 管理页：待认证学生列表、创建教职工账号 | 邹园园 | 完成 | 完成（#101） |
| — | 质量：测试补齐、覆盖率、Sonar | 秦悦 | 完成 | 完成（#102/#106/#107/#110） |
| — | 回归方案、缺陷台账、环境就绪报告 | 秦悦 | 完成 | 完成（#108/#109/#111） |
| — | 容器化与编排 | 王钰滢 | 完成 | 完成（#113） |
| — | 监控告警、看板与运维手册 v1.0 | 李增艳 | 完成 | 完成（#114） |
| — | Lab7 评审记录归档 | 李增艳 | 完成 | 完成（#112） |
| — | 最终演示脚本 | 邹园园 | 完成 | 完成，本地未提交（`docs/final/demo-script.md`） |
| — | `v1.0.0` 标签与 Release Notes | 张嘉雨 | 完成 | **未完成** |

## 三、执行时间线

| 日期 | 事件 |
| --- | --- |
| 11-28 | 共享内核与问答测试补齐（#102，qa-domain 99.0%）；团队评审清单 v1.0（#103）；声誉边界测试（#106） |
| 11-28 | SonarQube 质量门禁与 JaCoCo 报告（#107）；修复门禁扫出的 3 个缺陷（#110） |
| 11-28 | 回归方案/用例/缺陷登记（#108）、D-08 失败点核实（#109）、环境就绪报告（#111） |
| 11-29 | Lab7 评审记录归档（#112）；容器化 Step1-3（#113）；CI 镜像推 GHCR + Release（#115/#116） |
| 12-02 | 监控告警、Grafana 看板与运维手册 v1.0（#114）合入主干 |

本轮合并 14 个 PR、48 次提交，是五个 Sprint 中合并密度最高的一轮。

## 四、交付物与证据

| 交付物 | 位置 | 证据 |
| --- | --- | --- |
| 后端镜像（多阶段、非 root、jar 修正） | `deploy/backend.Dockerfile` | #113 |
| 前端镜像（node 构建 → nginx） | `deploy/frontend.Dockerfile` | #113 |
| 全栈编排（mysql/redis/backend/web + observability） | `deploy/docker-compose.yml` | #113/#114 |
| 反向代理与 actuator 白名单 | `deploy/nginx.conf` | #113 |
| 监控规则（5 条）与看板（6 面板） | `deploy/prometheus/alerts.yml`、`deploy/grafana/` | #114 |
| 运维手册 v1.0 与验收清单 | `docs/ops/` | #114 |
| CI：镜像推送 GHCR、tag 发 Release | `.github/workflows/ci.yml` | #115/#116 |
| 质量：263 例单测、Sonar 门禁、缺陷台账 | `backend/`、`docs/quality/` | #102/#106/#107/#108 |
| 部署与健康检查证据 | `docs/reports/lab8-compose-ps.png`、`lab8-actuator-health.png` | #113 |
| Lab7 评审归档 | `docs/review/lab7-review-archive.md` | #112 |

## 五、验收核对

| 目标项 | 结果 | 证据 |
| --- | --- | --- |
| 单测全绿（263 例） | 达成 | 本机 `mvn verify -DskipITs` 复跑 0 失败；CI 后端 job success |
| 覆盖率门禁真实生效 | **部分达成** | JaCoCo 仅出报告，根 `domain.coverage.minimum` 仍为 0，无 `check` 执行 |
| 集成测试成为硬门禁 | **未达成** | `continue-on-error: true` 仍在，D-05/D-08 未关闭 |
| 前端自动化测试 | **未达成** | `package.json` 无 `test` 脚本，CI 前端仅类型检查与构建 |
| 容器化一键起栈 | 达成 | compose 四容器 healthy，`/actuator/health` 返回 UP |
| 镜像推送与 Release | 达成 | tag 触发 GHCR 推送并创建 Release，CI 三项 success |
| 监控指标与告警 | 达成（配置） | 5 条规则、6 面板，指标名与后端埋点一致 |
| 告警通知渠道 | 未达成 | `prometheus.yml` 无 `alerting` 段，未接 Alertmanager |
| 线上可访问 URL | **未达成** | 课程环境子域名未下发；仅有本地与 CI 起栈证据 |
| `v1.0.0` 发布 | **未达成** | 现有标签止于 `v0.9.0` |
| 最终答辩演示材料 | 部分达成 | 演示脚本本地成稿未提交；答辩 PPT 按团队决定不做 |

## 六、偏差与遗留

1. **版本收口未完成**：`v1.0.0` 标签与 Release Notes 未创建，版本线为 `v0.1.0 → v0.3.0 → v0.9.0`，缺 `v0.2.0` 与 `v1.0.0`。
2. **门禁三类缺口**：集成测试被 `continue-on-error` 掩盖、覆盖率门槛为 0 且未绑定 `check`、前端无单测——三项均已在缺陷台账登记（D-04/D-05/D-06）。
3. **外部资源依赖**：线上 URL、真实流量看板截图、告警通知渠道均需服务器与网络条件，仓库侧只做到「可部署可起栈」。
4. **文档未入库**：Sprint 4 规划/评审/回顾与演示脚本在本地工作区，未提交；`personal-summary.md` 仍含明文敏感信息待清理。

## 七、回顾（Start / Stop / Continue）

- Start：质量整改与交付物并行，先补测试再谈部署。
- Stop：用 `continue-on-error` 换绿灯，把真实失败留在 CI 里。
- Continue：每个 PR 先自检 compose 配置与测试，再请评审；证据截图随文档入库。

## 八、收口清单（Sprint 4 之后）

| 项 | 动作 |
| --- | --- |
| `v1.0.0` | 主干打标签，补 Release Notes（新功能、已知问题、部署步骤） |
| 集成测试 | 去掉 `continue-on-error`，补全 `SPRINT_MODULES`，任一 PR 实跑 |
| 覆盖率 | 根 POM 设阈值并补 `jacoco:check` |
| 前端测试 | 接入 Vitest，覆盖分页、渲染转义、表单校验 |
| 文档 | 提交 Sprint 4 三份记录与演示脚本，补 Sprint 1/2 记录 |
| 合规 | 清理 `personal-summary.md` 中的个人敏感信息 |
