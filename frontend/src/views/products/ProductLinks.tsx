import { LinkButton } from '../../components/LinkButton';

export function ProductLinks({ name }: { name: string }) {
  const base = `/products/${encodeURIComponent(name)}`;
  return (
    <nav aria-label="Relacionados ao produto" className="flex flex-wrap gap-2">
      <LinkButton to={`${base}/system`} label="Sistema" variant="secondary" />
      <LinkButton to={`${base}/integrations`} label="Integrações" variant="secondary" />
      <LinkButton to={`${base}/diagram`} label="Desenho C4" variant="secondary" />
    </nav>
  );
}
