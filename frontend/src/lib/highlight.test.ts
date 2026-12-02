import { describe, expect, it } from 'vitest';
import { highlightCode } from './highlight';

function codeBlock() {
  const root = document.createElement('div');
  root.innerHTML = '<pre><code class="language-ts">const a: number = 1;</code></pre>';
  return root;
}

describe('highlightCode', () => {
  it('为代码块添加高亮标记', () => {
    const root = codeBlock();
    highlightCode(root);
    const code = root.querySelector('code');
    expect(code?.dataset.highlighted).toBe('yes');
  });

  it('重复调用不重复处理', () => {
    const root = codeBlock();
    highlightCode(root);
    const code = root.querySelector('code');
    const first = code?.innerHTML;
    highlightCode(root);
    expect(code?.innerHTML).toBe(first);
  });
});
