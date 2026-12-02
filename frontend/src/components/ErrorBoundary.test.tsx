import { describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import { ErrorBoundary } from './ErrorBoundary';

function Boom(): never {
  throw new Error('渲染失败');
}

describe('ErrorBoundary', () => {
  it('捕获渲染异常并展示兜底页', () => {
    const spy = vi.spyOn(console, 'error').mockImplementation(() => {});
    render(
      <ErrorBoundary>
        <Boom />
      </ErrorBoundary>,
    );
    expect(screen.getByText('页面出了点问题')).toBeInTheDocument();
    expect(screen.getByText('渲染失败')).toBeInTheDocument();
    spy.mockRestore();
  });
});
