export type ButtonVariant = 'primary' | 'secondary' | 'danger';

const BASE =
  'inline-flex min-h-9 items-center justify-center rounded-md px-4 py-1.5 font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-50';

const VARIANTS: Record<ButtonVariant, string> = {
  primary: 'bg-brand text-white hover:bg-brand-strong',
  secondary: 'border border-line bg-surface text-ink hover:bg-chrome',
  danger: 'bg-danger text-white hover:opacity-90',
};

export function buttonClass(variant: ButtonVariant): string {
  return `${BASE} ${VARIANTS[variant]}`;
}

export const INPUT_CLASS =
  'w-full rounded-md border border-line bg-surface px-3 py-2 aria-[invalid=true]:border-danger [&:is(input):read-only]:bg-chrome';
