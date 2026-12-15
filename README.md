# CampusOverflow · Team 08（Java / Spring Boot 3）

> 校园问答平台：提问、回答、投票、采纳、声誉、悬赏、搜索、通知。
> 从课程骨架出发，五个 Sprint 做到可运行交付。当前状态：**`v1.0-final` 已冻结，`main` 上全链路可跑**。
> 所有变更走 PR 合入 `main`，分支保护要求 1 名非作者批准。

[![CI](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/actions/workflows/ci.yml/badge.svg)](https://github.com/hbuas-se-2026fall/cs2412-team08-campus-overflow/actions/workflows/ci.yml)

## 这个仓库现在是什么状态

| 维度 | 数字 | 说明 |
| --- | --- | --- |
| 后端 | 27 个 Maven 模块、4 个限界上下文 | `co-identity` / `co-qa` / `co-reputation` / `co-discovery` + 共享内核 + 启动装配 |
| 代码 | 0 个 `TODO(Sx)` | 起始框架留的 107 个方法在 Sprint 3 末全部实现 |
| 测试 | 264 个测试方法（261 个 `@Test` + 3 个 `@ParameterizedTest`），本地 263 例通过、0 失败 | 集成测试另计，无 Docker 时按设计跳过，CI 上真跑 |
| 文档 | 73 个文件：57 份 Markdown、8 个 feature、5 张图、2 份 PDF、1 个 CSV，13 个一级目录 | 入口见 [docs/00-导航.md](docs/00-导航.md) |
| 决策 | 11 条 ADR | 每条含背景、决策、后果与被否决方案 |
| 发布 | `v1.0-final` + GHCR 双镜像 + Release | 后端、前端镜像由标签事件构建并推送 |

## 一次请求怎么走

```text
浏览器
  │  Vite 开发期 /api 代理，部署期 Nginx 反代
  ▼
Spring Boot 单进程（co-bootstrap）
  ├─ co-qa         提问 / 回答 / 投票 / 采纳 / 评论 / 悬赏
  ├─ co-reputation 账本记账、徽章、排行榜
  ├─ co-discovery  中文全文检索、相关推荐
  ├─ co-identity   注册、登录、课程、角色
  └─ co-shared-kernel  领域异常、Actor、事件契约、分页
  │
  ├─ MySQL 8（表名前缀隔离：id_ / qa_ / rep_ / dis_）
  ├─ Redis（会话、登录限流）
  └─ outbox_event ──► OutboxRelay ──► 进程内事件总线 ──► 各上下文事件处理器
```

跨上下文只允许依赖对方的 `*-api` 模块或订阅其事件，领域层零框架依赖。约束由 ArchUnit 守着，不靠自觉。

## 三分钟跑起来

**路线 A：只想看效果**（需要 Docker，根目录一条命令起全栈）

```bash
docker compose up -d --build
# 前端 http://localhost    后端 http://localhost:8080
```

不用先写 `.env`：根 compose 默认 `dev,demo`，空库起来后自动写入 20 个问题、5 类标签、3 类账号，前端首页直接有内容。要换端口或按生产口径跑，把 `.env.example` 复制成 `.env` 再改：

```bash
copy .env.example .env      # PowerShell；Linux/macOS 用 cp
```

`prod` 段缺 `CO_FIELD_KEY` 会直接启动失败，这是故意的快速失败，不是 bug；`.env.example` 里写了生成命令。

监控三件套不在根 compose 里，要一起起用 `deploy/` 那份：

```bash
docker compose -f deploy/docker-compose.yml --env-file deploy/.env --profile observability up -d
# 监控 http://localhost:3000    告警 http://localhost:9093
```

**路线 B：要改代码**

```bash
docker compose -f deploy/docker-compose.yml up -d mysql redis

cd backend
mvn -B verify -DskipITs -Djacoco.skip=false          # 263 例 + 覆盖率门禁 + ArchUnit
mvn spring-boot:run -pl co-bootstrap -Dspring-boot.run.profiles=dev,demo

cd ../frontend
npm ci && npm run dev                                 # http://localhost:5173
```

接口文档 http://localhost:8080/swagger-ui.html ，健康检查 `/actuator/health/readiness`。

两套 profile 差别很大，联调前先看清：

| profile | 账号 | 库 |
| --- | --- | --- |
| `dev` | 没有预置账号，只能走注册接口自建学生 | 干净 |
| `dev,demo` | 6 个预置账号 + 1 门课 + 20 个问题 + 完整互动链路 | 会被种子数据填充 |

## 演示账号

密码统一 `Campus2026`，由 `DemoDataSeeder` 通过应用服务创建（bcrypt、密码策略、发件箱事件都走正常链路），不要用 SQL 直接插表——绕过领域校验的数据能查不能用。

| 角色 | 工号 / 学号 | 邮箱 |
| --- | --- | --- |
| ADMIN | `admin01` | admin@campus.edu.cn |
| TEACHER | `T2001` | wang@campus.edu.cn |
| TA | `TA3001` | li@campus.edu.cn |
| STUDENT | `2023001` / `2023002` / `2023003` | ming@ / hong@ / gang@campus.edu.cn |

种子数据里已经有一条完整链路：小红回答红黑树问题 → 两个学生投票 → 教师认证 → 提问者采纳 → 评论 @ 提醒 → 悬赏结算。演示时直接顺着这条链讲，不用现场造数据。

## 质量门禁

| 项目 | 命令 | 现状 |
| --- | --- | --- |
| 单元测试 | `mvn -B test` | 263 例通过 |
| 领域覆盖率 | `mvn -B verify -DskipITs -Djacoco.skip=false` | 阈值 `domain.coverage.minimum=0.70`，四个 domain 模块实际：qa 99.0%、reputation 89.3%、discovery 79.6%、identity 72.0% |
| 架构约束 | `mvn -B test -pl co-bootstrap -Dtest=ArchitectureTest` | 领域层零框架依赖、跨上下文只经 api、无环、表名前缀 |
| 集成测试 | `mvn -B verify`（需 Docker） | CI 上真跑，Testcontainers 起 MySQL + Redis |
| 前端 | `npm test && npm run typecheck && npm run build` | Vitest 6 例 + 类型检查 + 生产构建 |
| 部署配置 | `docker compose ... config -q` | PR 上自动校验，改 `deploy/**` 就触发 |
| 镜像与发布 | push `v*` 标签 | GHCR 双镜像 + 自动 Release |

覆盖率是**会失败的**门禁，不是报告：把阈值调到 0.95，`co-discovery-domain` 会以 0.79 的比例直接把构建打红。

## 版本账本

| 标签 | 时间 | 打在哪 | 说明 |
| --- | --- | --- | --- |
| `v0.1.0` | 10-31 | 骨架收口 | 环境跑通、Identity 参考实现读懂 |
| `v0.3.0` | 11-18 | 声誉与激励收口 | 打在当日最后一个提交，不是特性验收点 |
| `v0.9.0` | 11-19 | 内容发现收口 | 早于特性合入日，属于补打 |
| `v1.0.0` | 12-02 | 最终交付 | 质量门禁全部生效、集成测试在 CI 真跑、`mvn verify` 全绿后打 |
| `v1.0-final` | 12-14 | 答辩冻结 | 根目录 `docker compose up -d --build` 一键启动、种子补到 20 题 5 类标签、README 口径对齐后打；此后只修缺陷 |
| `v0.2.0` | 缺 | — | Sprint 1 代码写完但 PR 拖到 11-18 才合，闭环顺延 |

`v0.2.0` 的缺口如实留着，不补打一个假时间点的标签——过程记录见 [docs/scrum/](docs/scrum/)。

## 目录往哪看

| 目录 | 内容 |
| --- | --- |
| `backend/` | 27 个 Maven 模块，六模块 × 五层 |
| `frontend/` | React 18 + TS + Vite + antd + TanStack Query + zustand，11 个页面 |
| `deploy/` | Dockerfile、compose（含 observability profile）、Nginx、Prometheus、Grafana、Alertmanager；根目录 `docker-compose.yml` 是给验收用的精简版 |
| `docs/ddd/` | 上下文映射、事件风暴、45 条术语、聚合清单 |
| `docs/adr/` | 11 条架构决策 |
| `docs/scrum/` | Sprint 0–4 逐份记录 + 会议材料 |
| `docs/quality/` | 回归方案、67 条用例、缺陷台账 |
| `docs/ops/` | 运维手册、上线验收、监控清单与验收步骤 |
| `docs/final/` | 演示脚本、个人总结 |

## 团队

| 姓名 | GitHub | 角色 | 主要职责 |
| --- | --- | --- | --- |
| 邹园园 | zouyuanyuan27 | PO | 需求与优先级、验收标准、上线协调 |
| 李增艳 | LZY901-art | SM | 看板与流程、PR 合并把关、运维手册 |
| 秦悦 | qy2026932 | Dev | 前后端开发、质量工具链、监控告警 |
| 张嘉雨 | ember216 | Dev | 开发与测试、评审记录、集成验证 |
| 王钰滢 | wtr999-jpg | Dev | 开发与文档、Gherkin 与术语表 |

## 已知缺口

| 事项 | 现状 | 什么时候能补 |
| --- | --- | --- |
| 常驻公网地址 | 没有课程测试服务器子域名；`deploy/` 的 compose 可在测试机起全栈，但没有对外 URL | 拿到子域名后起 compose，补一份带时间的访问记录；在此之前演示口径统一写「本机 compose 验证」 |
| 演示录屏 | `docs/final/` 只有演示脚本 | 按脚本录一条不超过 5 分钟的片子放进去 |

## 红线

- 不改已有测试的断言、不删测试、不加 `@Disabled` 求绿；
- 不经 PR 直接推 `main`，包括用 admin 权限关掉保护；
- 不把密钥、真实学号手机号提交进仓库。

CI 的历史记录会保留每一次改动，这几条都属于学术诚信范畴。

## 先读这四份

1. [docs/00-导航.md](docs/00-导航.md)：全部文档入口；
2. [docs/team/charter-v1.0.md](docs/team/charter-v1.0.md)：分支规约、评审要求、完成的定义；
3. [docs/adr/](docs/adr/)：11 条决策，理解「为什么」比读代码快；
4. [docs/错误码.md](docs/错误码.md)：错误码分段与 HTTP 状态映射，写异常前必看。
