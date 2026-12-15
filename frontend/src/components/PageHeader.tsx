import type { ReactNode } from 'react';

type PageHeaderProps = { title: string; description?: string; mono?: boolean; children?: ReactNode; id?: string };

export function PageHeader({ title, description, mono = false, children, id }: PageHeaderProps) {
  return (
    <header className="mb-3 flex flex-wrap items-center justify-between gap-4">
      <div className="min-w-0">
        <h1 id={id} className={mono ? 'page-title font-mono' : 'page-title'}>{title}</h1>
        {description && <p className="mt-2 max-w-prose wrap-anywhere text-ink-muted">{description}</p>}
      </div>
      {children}
    </header>
  );
}
