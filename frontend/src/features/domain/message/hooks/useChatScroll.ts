import { RefObject, useCallback, useEffect, useRef, useState } from 'react';

import { UUID } from 'node:crypto';

interface UseChatScrollProps {
    containerRef: RefObject<HTMLDivElement | null>;

    hasOlder: boolean;
    hasNewer: boolean;

    isLoadingOlder: boolean;
    isLoadingNewer: boolean;

    loadOlder: () => Promise<void>;
    loadNewer: () => Promise<void>;
}

interface UseChatScrollResult {
    isAtBottom: boolean;
    showScrollToBottom: boolean;

    scrollToBottom: (behavior?: ScrollBehavior) => void;
    scrollToUnread: (messageId: UUID) => void;
}

export const useChatScroll = ({
    containerRef,
    hasOlder,
    hasNewer,
    isLoadingOlder,
    isLoadingNewer,
    loadOlder,
    loadNewer,
}: UseChatScrollProps): UseChatScrollResult => {
    const [isAtBottom, setIsAtBottom] = useState(true);

    const previousScrollHeightRef = useRef<number | null>(null);
    const shouldRestoreScrollRef = useRef(false);

    const updateScrollState = useCallback(() => {
        const container = containerRef.current;

        if (!container) {
            return;
        }

        const threshold = 100;

        const distanceFromBottom =
            container.scrollHeight -
            container.scrollTop -
            container.clientHeight;

        setIsAtBottom(distanceFromBottom <= threshold);
    }, [containerRef]);

    const scrollToBottom = useCallback(
        (behavior: ScrollBehavior = 'smooth') => {
            const container = containerRef.current;

            if (!container) {
                return;
            }

            container.scrollTo({
                top: container.scrollHeight,
                behavior,
            });

            updateScrollState();
        },
        [containerRef, updateScrollState],
    );

    const scrollToUnread = useCallback(
        (messageId: UUID) => {
            const container = containerRef.current;

            if (!container) {
                return;
            }

            const element = container.querySelector<HTMLElement>(
                `[data-message-id="${messageId}"]`,
            );

            if (!element) {
                return;
            }

            element.scrollIntoView({
                behavior: 'auto',
                block: 'center',
            });

            updateScrollState();
        },
        [containerRef, updateScrollState],
    );

    const handleScroll = useCallback(() => {
        const container = containerRef.current;

        if (!container) {
            return;
        }

        const threshold = 100;

        const distanceFromBottom =
            container.scrollHeight -
            container.scrollTop -
            container.clientHeight;

        setIsAtBottom(distanceFromBottom <= threshold);

        if (container.scrollTop <= threshold && hasOlder && !isLoadingOlder) {
            previousScrollHeightRef.current = container.scrollHeight;
            shouldRestoreScrollRef.current = true;

            loadOlder();
        }

        if (distanceFromBottom <= threshold && hasNewer && !isLoadingNewer) {
            loadNewer();
        }
    }, [
        containerRef,
        hasOlder,
        hasNewer,
        isLoadingOlder,
        isLoadingNewer,
        loadOlder,
        loadNewer,
    ]);

    useEffect(() => {
        const container = containerRef.current;

        if (!container) {
            return;
        }

        container.addEventListener('scroll', handleScroll);

        return () => {
            container.removeEventListener('scroll', handleScroll);
        };
    }, [containerRef, handleScroll]);

    useEffect(() => {
        const frame = requestAnimationFrame(() => {
            updateScrollState();
        });

        return () => cancelAnimationFrame(frame);
    }, [hasOlder, hasNewer, isLoadingOlder, isLoadingNewer, updateScrollState]);

    useEffect(() => {
        if (!shouldRestoreScrollRef.current) {
            return;
        }

        const container = containerRef.current;
        const previousScrollHeight = previousScrollHeightRef.current;

        if (!container || previousScrollHeight === null) {
            return;
        }

        const scrollHeightDifference =
            container.scrollHeight - previousScrollHeight;

        container.scrollTop += scrollHeightDifference;

        previousScrollHeightRef.current = null;
        shouldRestoreScrollRef.current = false;

        updateScrollState();
    }, [isLoadingOlder, containerRef, updateScrollState]);

    return {
        isAtBottom,
        showScrollToBottom: !isAtBottom,
        scrollToBottom,
        scrollToUnread,
    };
};
