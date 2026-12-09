# 端到端用例

浏览器里跑三条主链路，对应答辩材料里的 e2e 清单：

| 文件 | 链路 | 断言点 |
| --- | --- | --- |
| `tests/register-login.spec.ts` | 注册 → 登录 | 进入首页后出现“我要提问”入口，说明会话已建立 |
| `tests/ask-question.spec.ts` | 登录 → 发布问题 | 跳到问题详情页，标题与填写的一致 |
| `tests/answer-accept.spec.ts` | 回答 → 提问者采纳 | 回答出现在详情页，提问者点“采纳此回答”后出现已采纳标记 |

## 怎么跑

先按根目录 README 把 compose 全栈起来，前端能在浏览器打开。

```bash
cd e2e
# 复用本机 Edge，跳过 chromium 下载
PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1 npm install
npm test
```

Windows PowerShell 下安装：

```powershell
$env:PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD="1"
npm install
npm test
```

前端端口被 `deploy/.env` 改掉时，用环境变量指过去：

```bash
# Windows PowerShell
$env:E2E_BASE_URL="http://localhost:8081"; npm test
```

## 几点说明

- 用本机安装的 Edge 跑（`channel: 'msedge'`），不需要再下载 chromium。装依赖时浏览器下载默认跳过。
- 每条用例自己注册账号，账号名带时间戳，不依赖演示种子数据，空库也能跑。
- 用例串行执行（`workers: 1`），避免同时注册把问题列表搅在一起。
- 这里只覆盖上面三条主链路；管理员下架、认证、悬赏这类功能不在这批用例里。
