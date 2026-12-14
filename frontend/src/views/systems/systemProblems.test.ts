import { describe, expect, it } from 'vitest';
import { ApiError } from '../../services/httpClient';
import { problemFor, problemsFromError } from './systemProblems';

describe('systemProblems', () => {
  it('ignora recusas que não são de versão', () => {
    expect(problemsFromError(new ApiError(409, 'Conflito', 'product-inactive'))).toEqual([]);
    expect(problemsFromError(undefined)).toEqual([]);
  });

  it('ignora missing-version-choice sem a lista de pendências', () => {
    expect(problemsFromError(new ApiError(422, 'Escolha', 'missing-version-choice'))).toEqual([]);
  });

  it('só considera o problema enquanto o valor recusado continua no campo', () => {
    const error = new ApiError(422, 'Versão', 'version-not-available', { component: 'a', technology: 'atlante', version: '4', available_versions: ['1'] });
    const problems = problemsFromError(error);

    expect(problemFor(problems, 'a', 'atlante', '4')?.message).toBe('A versão 4 não está entre as disponíveis: 1.');
    expect(problemFor(problems, 'a', 'atlante', '1')).toBeUndefined();
  });
});
