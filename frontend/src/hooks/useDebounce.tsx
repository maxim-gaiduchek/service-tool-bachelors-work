import { useCallback, useEffect, useRef } from 'react';

type AnyFn = (...args: never[]) => void;

export function useDebounce<T extends AnyFn>(callback: T, delay: number) {
    const timer = useRef<ReturnType<typeof setTimeout> | null>(null);

    const debounced = useCallback(
        (...args: Parameters<T>) => {
            if (timer.current) {
                clearTimeout(timer.current);
            }
            timer.current = setTimeout(() => {
                callback(...args);
            }, delay);
        },
        [callback, delay],
    );

    useEffect(
        () => () => {
            if (timer.current) {
                clearTimeout(timer.current);
            }
        },
        [],
    );

    return debounced;
}
