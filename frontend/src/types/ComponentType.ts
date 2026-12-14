export const COMPONENT_TYPES = ['application', 'database', 'messaging', 'external'] as const;

export type ComponentType = (typeof COMPONENT_TYPES)[number];
