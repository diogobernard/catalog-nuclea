export type VersionSource = 'component' | 'product';

export type TechnologyVersion = {
  name: string;
  version?: string;
  source: VersionSource;
};
