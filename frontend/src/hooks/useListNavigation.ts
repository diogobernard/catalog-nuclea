import { type KeyboardEvent, useState } from 'react';

const NO_ACTIVE_OPTION = -1;

export type ListNavigation = {
  open: boolean;
  activeIndex: number;
  show: () => void;
  close: () => void;
  onKeyDown: (event: KeyboardEvent<HTMLInputElement>, choose: (index: number) => void) => void;
};

export function useListNavigation(optionCount: number): ListNavigation {
  const [open, setOpen] = useState(false);
  const [requestedIndex, setRequestedIndex] = useState(NO_ACTIVE_OPTION);
  const activeIndex = requestedIndex < optionCount ? requestedIndex : NO_ACTIVE_OPTION;

  const show = () => {
    setOpen(true);
    setRequestedIndex(NO_ACTIVE_OPTION);
  };
  const close = () => {
    setOpen(false);
    setRequestedIndex(NO_ACTIVE_OPTION);
  };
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
    const unavailable = event.key === 'Enter' && (!open || activeIndex === NO_ACTIVE_OPTION);
    if (!(event.key in handlers) || unavailable || (event.key === 'Escape' && !open)) {
      return;
    }
    event.preventDefault();
    handlers[event.key]();
  };

  return { open, activeIndex, show, close, onKeyDown };
}
