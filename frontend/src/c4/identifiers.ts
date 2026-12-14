const INVALID_CHARACTERS = /[^A-Za-z0-9_]/g;
const STARTS_WITH_DIGIT = /^[0-9]/;
const DIGIT_PREFIX = 'n_';
const EMPTY_ALIAS = 'item';

function sanitize(name: string): string {
  const alias = name.replace(INVALID_CHARACTERS, '_') || EMPTY_ALIAS;
  return STARTS_WITH_DIGIT.test(alias) ? `${DIGIT_PREFIX}${alias}` : alias;
}

function uniqueAlias(base: string, used: Set<string>): string {
  let alias = base;
  for (let suffix = 2; used.has(alias); suffix += 1) {
    alias = `${base}_${suffix}`;
  }
  return alias;
}

export function toAliases(names: string[]): string[] {
  const used = new Set<string>();
  return names.map((name) => {
    const alias = uniqueAlias(sanitize(name), used);
    used.add(alias);
    return alias;
  });
}
