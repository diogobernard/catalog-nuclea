import type { ReactNode } from 'react';

type PageHeaderProps = { title: string; mono?: boolean; children?: ReactNode };

export function PageHeader({ title, mono = false, children }: PageHeaderProps) {
  return (
    <header className="flex flex-wrap items-center justify-between gap-3">
      <h1 className={`text-xl font-semibold ${mono ? 'font-mono' : ''}`}>{title}</h1>
      <div className="flex flex-wrap gap-2">{children}</div>
    </header>
  );
}
