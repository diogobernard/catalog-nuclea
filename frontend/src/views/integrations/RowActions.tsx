import { ActionButton } from '../../components/ActionButton';
import type { Integration } from '../../types/Integration';

type RowActionsProps = {
  integration: Integration;
  confirming: boolean;
  onEdit: (integration: Integration) => void;
  onAskDelete: (id?: string) => void;
  onDelete: (id: string) => void;
};

export function RowActions({ integration, confirming, onEdit, onAskDelete, onDelete }: RowActionsProps) {
  const route = `${integration.origin_id} → ${integration.destination_id}`;
  if (confirming) {
    return (
      <div className="flex gap-2">
        <ActionButton variant="danger" label="Confirmar exclusão" accessibleName={`Confirmar exclusão de ${route}`} onClick={() => onDelete(integration.id)} />
        <ActionButton label="Cancelar" onClick={() => onAskDelete(undefined)} />
      </div>
    );
  }
  return (
    <div className="flex gap-2">
      <ActionButton label="Editar" accessibleName={`Editar ${route}`} onClick={() => onEdit(integration)} />
      <ActionButton label="Excluir" accessibleName={`Excluir ${route}`} onClick={() => onAskDelete(integration.id)} />
    </div>
  );
}
