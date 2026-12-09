import { Page, expect } from '@playwright/test';

// 每条用例新建账号，避免和演示种子数据或上一次跑的数据撞账号
export async function register(page: Page, tag: string) {
  const stamp = Date.now().toString(36) + Math.floor(Math.random() * 1e3).toString(36);
  const username = `e2e${tag}${stamp}`.slice(0, 20);
  const password = `Pass${stamp.slice(-6)}1`;

  await page.goto('/login');
  await page.getByRole('button', { name: '注册' }).click();
  await page.getByLabel('学号 / 工号').fill(username);
  await page.getByLabel('密码').fill(password);
  await page.getByLabel('昵称').fill(`E2E${tag}${stamp.slice(-4)}`);
  await page.getByLabel('校园邮箱').fill(`${username}@campus.edu.cn`);
  await page.getByLabel('学院').fill('计算机学院');
  await page.getByLabel('班级').fill('计科2412');
  await page.getByRole('button', { name: '注册并登录' }).click();

  // 登录成功后首页才会出现“我要提问”入口，用它判断会话已经建立
  await expect(page.getByRole('link', { name: '我要提问' })).toBeVisible();
  return { username, password };
}
