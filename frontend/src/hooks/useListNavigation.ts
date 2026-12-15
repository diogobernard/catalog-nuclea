import { type KeyboardEvent, useState } from 'react';

const NO_ACTIVE_OPTION = -1;

export type ListNavigation = {
  open: boolean;
  activeIndex: number;
  show: () => void;
  close: () => void;
  onKeyDown: (event: KeyboardEvent<HTMLInputElement>, choose: (index: number) => void) => void;
};

function shouldIgnoreKey(key: string, open: boolean, activeIndex: number): boolean {
  if (key === 'Enter') {
    return !open || activeIndex === NO_ACTIVE_OPTION;
  }
  return key === 'Escape' && !open;
}

export function useListNavigation(optionCount: number): ListNavigation {
  const [open, setOpen] = useState(false);
  const [requestedIndex, setRequestedIndex] = useState(NO_ACTIVE_OPTION);
  const activeIndex = requestedIndex < optionCount ? requestedIndex : NO_ACTIVE_OPTION;
  const reset = (isOpen: boolean) => {
    setOpen(isOpen);
    setRequestedIndex(NO_ACTIVE_OPTION);
  };
  const show = () => reset(true);
  const close = () => reset(false);
  const move = (step: number) => {
    setOpen(true);
    setRequestedIndex(optionCount === 0 ? NO_ACTIVE_OPTION : (activeIndex + step + optionCount) % optionCount);
  };
  const onKeyDown: ListNavigation['onKeyDown'] = (event, choose) => {
    const handlers: Record<string, () => void> = {
      ArrowDown: () => move(1),
      ArrowUp: () => move(NO_ACTIVE_OPTION),
      Escape: close,
      Enter: () => choose(activeIndex),
    };
    if (!(event.key in handlers) || shouldIgnoreKey(event.key, open, activeIndex)) {
      return;
    }
    event.preventDefault();
    handlers[event.key]();
  };
  return { open, activeIndex, show, close, onKeyDown };
}
