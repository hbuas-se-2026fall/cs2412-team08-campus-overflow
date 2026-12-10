import { test, expect } from '@playwright/test';
import { register } from '../helpers/account';

test('另一名用户回答后，提问者采纳该回答并标记已采纳', async ({ browser }) => {
  const asker = await browser.newContext();
  const answerer = await browser.newContext();
  const askerPage = await asker.newPage();
  const answererPage = await answerer.newPage();

  await register(askerPage, 'q');
  await askerPage.goto('/ask');
  const title = 'e2e 采纳链路：递归深度过大时栈溢出怎么排查';
  const body =
    '项目里一个递归方法没写出口条件，调用几层之后就抛栈溢出。想知道怎么先把调用深度打出来、从哪一层开始收敛比较合适。';
  await askerPage.getByLabel(/标题/).fill(title);
  await askerPage.locator('textarea').first().fill(body);
  await askerPage.getByLabel(/标签/).fill('递归 栈溢出');
  await askerPage.getByRole('button', { name: '发布问题' }).click();
  await expect(askerPage).toHaveURL(/\/questions\/\d+/);
  const questionId = askerPage.url().match(/\/questions\/(\d+)/)?.[1];
  expect(questionId).toBeTruthy();

  await register(answererPage, 'a');
  await answererPage.goto(`/questions/${questionId}`);
  const answerBody =
    '可以先在递归入口打印当前层数，看是不是缺少终止条件。把基准情况写在最前面，每进一层计数加一、回到上一层减一，深度超过阈值就直接抛出提示。';
  await answererPage.locator('textarea[placeholder*="Markdown"]').fill(answerBody);
  await answererPage.getByRole('button', { name: '提交回答' }).click();
  await answererPage.getByText(answerBody.slice(0, 12)).waitFor();

  // 已知前端缺陷：停在同一路由上不会重新拉数据，合并后单开 issue 跟进。
  // 用例这里新开一个页面看详情，避开旧页面的残留状态。
  const askerView = await asker.newPage();
  await askerView.goto(`/questions/${questionId}`);
  await expect(askerView.getByRole('button', { name: '采纳此回答' })).toBeVisible({ timeout: 15_000 });
  await askerView.getByRole('button', { name: '采纳此回答' }).click();
  await expect(askerView.locator('.check-mark[title="已采纳"]')).toBeVisible();

  await asker.close();
  await answerer.close();
});
