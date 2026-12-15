# D4 覆盖率报告 · 使用与口径说明

本目录是 D4「测试报告」的覆盖率附录，不是完整报告。完整的测试报告见 `docs/defense/D4-测试报告.pdf`。

## 怎么打开

**GitHub 不渲染 `.html` 文件**，在网页上点模块名只会触发下载或显示空白页，这不是死链。

正确方式是把 `docs/defense/D4-coverage/` 整个目录下载到本地，用浏览器打开根目录的 `index.html`，再从那里点进各模块。

命令行一次拉全：

```bash
git sparse-checkout set docs/defense/D4-coverage
git checkout main
```

或直接下载 zip：仓库页面 → `docs/defense/D4-coverage` → 右上角 `Download raw file` 旁的三点菜单 → `Download directory`（GitHub 新版支持目录下载）。

流水线每次运行也会把同样的报告归档为 artifact `jacoco-html-report`，从 Actions 页面可直接下载。

## 统计口径

后端共 22 个正式代码模块，本报告只统计写了单元测试的 9 个模块，合计 1532 行有效代码：

| 指标 | 数值 |
| --- | --- |
| 纳入模块 | 9 / 22 |
| 行覆盖 | 1420 / 1532 = 92.7% |
| 分支覆盖 | 502 / 614 = 81.8% |

**这个 92.7% 不等于「后端覆盖率」**，只代表领域层与应用服务层的测试充分性。未纳入的 13 个模块及理由，见根目录 `index.html` 第二张表。

> 口径说明：主 README 所称「27 个 Maven 模块」是仓库整体模块拆分口径；本附录的「22 个正式代码模块」指 `backend/` 下含方法体、可被覆盖率统计的模块（四个限界上下文各五层，加共享内核与启动装配），纯接口契约 record 等无方法体的单元不计入。两套数字统计范围不同，不能直接比较。

## 采集方法

```bash
# 关键：先删历史 exec，否则 JaCoCo 默认 append 会把多次运行的数据合并，读数偏高
find backend -name 'jacoco.exec' -delete

cd backend
mvn -B test
mvn -B jacoco:report
```

采集时间 2026-12-10，对应 main 分支提交 `2f11d98`。

## 与旧文档的差异

`identity-domain` 行覆盖为 **75.0%（117/156）**。README 与答辩 PPT 曾使用的 72.0% 属更早版本数据，已过时，两处需同步。

分支覆盖是短板：`identity-domain` 66.3%、`discovery-domain` 68.9%，均低于 70%。项目门禁 `domain.coverage.minimum=0.70` 卡的是行覆盖而非分支覆盖，两模块行覆盖达标（75.0%、79.6%）。此缺口如实保留，未做调参。

## 目录结构

```
D4-coverage/
├── index.html              # 汇总页：口径说明 + 9 个纳入模块 + 13 个未纳入模块
├── jacoco-resources/       # 全部模块共享一份样式与脚本（原先是 9 份重复）
├── co-qa-domain/
│   └── index.html          # 该模块的包级、类级明细
├── co-qa-application/
└── ...                     # 共 9 个模块
```