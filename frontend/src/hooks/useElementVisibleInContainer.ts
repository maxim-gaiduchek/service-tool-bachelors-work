import { RefObject, useEffect, useState } from 'react';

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
}: UseElementVisibleInContainerProps): boolean => {
    const [isVisible, setIsVisible] = useState(false);

    useEffect(() => {
        if (!enabled) {
            setIsVisible(false);
            return;
        }

        const target = targetRef.current;
        if (!target) {
            setIsVisible(false);
            return;
        }

        const observer = new IntersectionObserver(
            ([entry]) => {
                const visible = entry.isIntersecting;
                setIsVisible((prev) => {
                    if (!prev && visible) {
                        onVisible?.();
                    }
                    return visible;
                });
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
            setIsVisible(false);
        };
    }, [enabled, rootRef, rootMargin, targetRef, threshold, onVisible]);

    return isVisible;
};
