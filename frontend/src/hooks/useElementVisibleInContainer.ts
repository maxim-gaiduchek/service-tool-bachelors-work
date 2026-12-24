import { RefObject, useEffect, useRef } from 'react';

interface UseElementVisibleInContainerProps {
    targetRef: RefObject<Element | null>;
    rootRef?: RefObject<Element | null>;
    rootMargin?: string;
    threshold?: number;
    enabled?: boolean;
    onVisible?: () => void;
}

export const useElementVisibleInContainer = ({
    targetRef,
    rootRef,
    rootMargin = '0px',
    threshold = 0,
    enabled = true,
    onVisible,
}: UseElementVisibleInContainerProps): void => {
    const onVisibleRef = useRef(onVisible);

    useEffect(() => {
        onVisibleRef.current = onVisible;
    }, [onVisible]);

    useEffect(() => {
        if (!enabled) {
            return undefined;
        }

        const target = targetRef.current;

        if (!target) {
            return undefined;
        }

        const observer = new IntersectionObserver(
            ([entry]) => {
                if (!entry.isIntersecting) {
                    return;
                }
                onVisibleRef.current?.();
            },
            {
                root: rootRef?.current ?? null,
                rootMargin,
                threshold,
            },
        );

        observer.observe(target);

        return () => {
            observer.disconnect();
        };
    }, [enabled, rootRef, rootMargin, targetRef, threshold]);
};
