import type { Integration } from './Integration';

export type IntegrationInput = Omit<Integration, 'id'>;
