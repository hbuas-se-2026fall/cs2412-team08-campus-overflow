import { describe, expect, it } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MarkdownPreview } from './MarkdownPreview';

describe('MarkdownPreview', () => {
  it('渲染基础 Markdown', () => {
    render(<MarkdownPreview text={'**加粗**'} />);
    expect(screen.getByText('加粗').tagName).toBe('STRONG');
  });

  it('过滤脚本与事件属性', () => {
    const { container } = render(
      <MarkdownPreview text={'<img src=x onerror="alert(1)"><script>alert(2)</script>'} />,
    );
    expect(container.querySelector('script')).toBeNull();
    const img = container.querySelector('img');
    expect(img?.getAttribute('onerror')).toBeNull();
  });

  it('空内容展示提示语', () => {
    render(<MarkdownPreview text="   " emptyHint="暂无可预览内容" />);
    expect(screen.getByText('暂无可预览内容')).toBeInTheDocument();
  });
});
