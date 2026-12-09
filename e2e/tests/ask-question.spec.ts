import { test, expect } from '@playwright/test';
import { register } from '../helpers/account';

test('已登录用户发布问题，跳转到对应问题详情页', async ({ page }) => {
  await register(page, 'q');

  await page.goto('/ask');
  const title = 'e2e 提问：数组下标越界时为什么会报空指针';
  const body =
    '我在本地写了一段遍历代码，下标跑到数组长度之外时直接抛空指针，不确定是越界本身出的错，还是取值那一行触发的。想知道复现思路和定位办法，麻烦帮忙看一下。';

  await page.getByLabel(/标题/).fill(title);
  await page.locator('textarea').first().fill(body);
  await page.getByLabel(/标签/).fill('数组 空指针');
  await page.getByRole('button', { name: '发布问题' }).click();

  await expect(page).toHaveURL(/\/questions\/\d+/);
  await expect(page.locator('h1')).toHaveText(title);
});
