import { Boxes, ChevronDown, Package, type LucideIcon } from 'lucide-react';
import { Link } from 'react-router-dom';
import { ARCHITECTURE } from '../../components/architecture';

type Step = { path: string; label: string; icon: LucideIcon; hint: string };
const STEPS: Step[] = [
  { path: '/products/new', label: 'Produto', icon: Package, hint: 'Cadastre a sigla e o nome.' },
  { path: '/components', label: 'Componentes', icon: Boxes, hint: 'Registre aplicações, bancos e outros recursos.' },
  { ...ARCHITECTURE[0], hint: 'Associe os componentes ao produto.' },
  { ...ARCHITECTURE[1], hint: 'Defina as conexões e os protocolos.' },
  { ...ARCHITECTURE[2], hint: 'Visualize e exporte a arquitetura.' },
];

function StepLink({ step }: { step: Step }) {
  return (
    <li className="group relative">
      <div aria-hidden className="absolute top-5 -bottom-5 left-5 w-0.5 bg-route/30 group-last:hidden group-hover:bg-brand group-focus-within:bg-brand md:right-0 md:bottom-auto md:w-full md:h-0.5" />
      <Link to={step.path} aria-label={`${step.label}. ${step.hint}`} className="relative flex items-start gap-3 rounded-md pb-5 group-last:pb-0 md:flex-col md:pr-4 md:pb-0">
        <span className="grid size-10 shrink-0 place-items-center rounded-full border-2 border-route/30 bg-surface text-route transition-colors duration-200 ease-out group-focus-within:border-brand group-focus-within:bg-brand group-focus-within:text-white group-hover:border-brand group-hover:bg-brand group-hover:text-white">
          <step.icon size={20} aria-hidden />
        </span>
        <span className="flex flex-col gap-1">
          <strong className="group-hover:underline">{step.label}</strong>
          <span className="text-xs leading-relaxed text-ink-muted">{step.hint}</span>
        </span>
      </Link>
    </li>
  );
}

export function ArchitectureGuide() {
  return (
    <details open className="group/guide mt-3 rounded-2xl bg-route-tint px-6 py-5">
      <summary className="flex list-none items-center justify-between gap-3 rounded-sm text-lg font-extrabold tracking-tight [&::-webkit-details-marker]:hidden">
        Do cadastro ao desenho C4
        <ChevronDown aria-hidden size={20} className="transition-transform group-open/guide:rotate-180" />
      </summary>
      <ol className="mt-6 grid md:grid-cols-5">
        {STEPS.map((step) => <StepLink key={step.path} step={step} />)}
      </ol>
    </details>
  );
}
