import { RefObject, useEffect, useState } from 'react';

interface UseElementVisibleInContainerProps {
    targetRef: RefObject<Element | null>;
    rootRef?: RefObject<Element | null>;
    rootMargin?: string;
    threshold?: number;
    enabled?: boolean;
}

export const useElementVisibleInContainer = ({
    targetRef,
    rootRef,
    rootMargin = '0px',
    threshold = 0,
    enabled = true,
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
                setIsVisible(entry.isIntersecting);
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
    }, [enabled, rootRef, rootMargin, targetRef, threshold]);

    return isVisible;
};
