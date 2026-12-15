import { AppWindow, Database, MessagesSquare, Waypoints } from 'lucide-react';
import { TYPE_LABELS } from './componentLabels';
import type { ComponentType } from '../types/ComponentType';

const TYPES = {
  application: { icon: AppWindow, color: 'text-route' },
  database: { icon: Database, color: 'text-brand' },
  messaging: { icon: MessagesSquare, color: 'text-violet-700' },
  external: { icon: Waypoints, color: 'text-ink-muted' },
};

export function ComponentTypeLabel({ type }: { type: ComponentType }) {
  const { icon: Icon, color } = TYPES[type];
  return (
    <span className="inline-flex items-center gap-2 align-middle">
      <Icon size={18} className={`shrink-0 ${color}`} aria-hidden /> {TYPE_LABELS[type]}
    </span>
  );
}
