import { defineConfig } from '@playwright/test';

// 本机 compose 起来的前端地址；端口被 .env 改掉时用 E2E_BASE_URL 覆盖
const baseURL = process.env.E2E_BASE_URL || 'http://localhost:8081';

export default defineConfig({
  testDir: './tests',
  // 三条用例写同一个空库，串行跑，避免两个用例同时注册把列表断言搅在一起
  workers: 1,
  timeout: 30_000,
  retries: 0,
  use: {
    baseURL,
    // 复用本机已装的 Edge，不额外下载 chromium
    channel: 'msedge',
    headless: true,
    actionTimeout: 5_000,
  },
});
