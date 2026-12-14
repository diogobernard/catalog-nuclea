import type { ApiError } from '../../services/httpClient';
import type { PendingChoice } from '../../types/PendingChoice';
import type { SystemComponent } from '../../types/SystemComponent';
import { chosenVersion } from './systemDraft';

export type Problem = { component: string; technology: string; refused: string; message: string };

const MISSING_CHOICE = 'missing-version-choice';
const NOT_AVAILABLE = 'version-not-available';

function describePending(choice: PendingChoice): Problem {
  const versions = choice.available_versions.join(', ');
  const message = `Escolha a versão do ${choice.technology}. Disponíveis: ${versions}.`;
  return { component: choice.component, technology: choice.technology, refused: '', message };
}

export function problemsFromPending(pending: PendingChoice[]): Problem[] {
  return pending.map(describePending);
}

function isPendingList(value: unknown): value is PendingChoice[] {
  return Array.isArray(value);
}

function notAvailable(error: ApiError): Problem[] {
  const { component, technology, version, available_versions: available } = error.extensions as Record<string, unknown>;
  const versions = Array.isArray(available) ? available.join(', ') : '';
  const message = `A versão ${String(version)} não está entre as disponíveis: ${versions}.`;
  return [{ component: String(component), technology: String(technology), refused: String(version), message }];
}

export function problemsFromError(error?: ApiError): Problem[] {
  if (error?.code === MISSING_CHOICE && isPendingList(error.extensions.pending)) {
    return problemsFromPending(error.extensions.pending);
  }
  return error?.code === NOT_AVAILABLE ? notAvailable(error) : [];
}

export function problemFor(problems: Problem[], component: string, technology: string, chosen: string): Problem | undefined {
  return problems.find((problem) => problem.component === component && problem.technology === technology && problem.refused === chosen);
}

export function unresolved(problems: Problem[], draft: SystemComponent[]): Problem[] {
  return problems.filter((problem) => {
    const item = draft.find((candidate) => candidate.component === problem.component);
    return item !== undefined && chosenVersion(item, problem.technology) === problem.refused;
  });
}
