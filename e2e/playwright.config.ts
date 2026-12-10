import { defineConfig } from '@playwright/test';

// compose 默认 WEB_PORT=80；本地 .env 改过端口时用 E2E_BASE_URL 覆盖
const baseURL = process.env.E2E_BASE_URL || 'http://localhost';

// 默认用本机 Edge；非 Windows 或想换浏览器时用 E2E_CHANNEL 覆盖（如 chrome）
const channel = process.env.E2E_CHANNEL || 'msedge';

export default defineConfig({
  testDir: './tests',
  // 三条用例写同一个空库，串行跑，避免两个用例同时注册把列表断言搅在一起
  workers: 1,
  timeout: 30_000,
  retries: 0,
  use: {
    baseURL,
    channel,
    headless: true,
    actionTimeout: 5_000,
  },
});
