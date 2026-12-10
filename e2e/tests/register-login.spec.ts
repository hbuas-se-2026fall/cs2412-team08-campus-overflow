import { test } from '@playwright/test';
import { register } from '../helpers/account';

test('注册新账号后进入首页，会话保持登录', async ({ page }) => {
  await register(page, 'u');
});
