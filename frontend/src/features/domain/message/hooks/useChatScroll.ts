import {
    RefObject,
    useCallback,
    useEffect,
    useLayoutEffect,
    useRef,
    useState,
} from 'react';

import type { UUID } from 'features/common';

const EDGE_THRESHOLD = 100;

interface ScrollRestore {
    scrollHeight: number;
    scrollTop: number;
}

interface UseChatScrollProps {
    containerRef: RefObject<HTMLDivElement | null>;
    contentRef: RefObject<HTMLDivElement | null>;

    isReady: boolean;
    unreadMessageId?: UUID;
    firstMessageKey?: string;
    lastMessageKey?: string;
    isLastMessageOwn: boolean;

    hasOlder: boolean;
    hasNewer: boolean;
    isLoadingOlder: boolean;
    isLoadingNewer: boolean;
    loadOlder: () => unknown;
    loadNewer: () => unknown;
}

const getDistanceFromBottom = (container: HTMLElement) =>
    container.scrollHeight - container.scrollTop - container.clientHeight;

export const useChatScroll = ({
    containerRef,
    contentRef,
    isReady,
    unreadMessageId,
    firstMessageKey,
    lastMessageKey,
    isLastMessageOwn,
    hasOlder,
    hasNewer,
    isLoadingOlder,
    isLoadingNewer,
    loadOlder,
    loadNewer,
}: UseChatScrollProps) => {
    const [isAtBottom, setIsAtBottom] = useState(true);

    const isAtBottomRef = useRef(true);
    const restoreRef = useRef<ScrollRestore | null>(null);
    const initializedRef = useRef(false);
    const loadingRef = useRef({
        hasOlder,
        hasNewer,
        isLoadingOlder,
        isLoadingNewer,
    });

    useEffect(() => {
        loadingRef.current = {
            hasOlder,
            hasNewer,
            isLoadingOlder,
            isLoadingNewer,
        };
    }, [hasOlder, hasNewer, isLoadingOlder, isLoadingNewer]);

    const updateIsAtBottom = useCallback((value: boolean) => {
        isAtBottomRef.current = value;
        setIsAtBottom(value);
    }, []);

    const scrollToBottom = useCallback(
        (behavior: ScrollBehavior = 'auto') => {
            const container = containerRef.current;
            if (!container) {
                return;
            }
            container.scrollTo({ top: container.scrollHeight, behavior });
            updateIsAtBottom(true);
        },
        [containerRef, updateIsAtBottom],
    );

    const loadOlderKeepingPosition = useCallback(() => {
        const container = containerRef.current;
        const state = loadingRef.current;
        if (!container || !state.hasOlder || state.isLoadingOlder) {
            return;
        }
        restoreRef.current = {
            scrollHeight: container.scrollHeight,
            scrollTop: container.scrollTop,
        };
        loadOlder();
    }, [containerRef, loadOlder]);

    const checkEdges = useCallback(() => {
        const container = containerRef.current;
        if (!container || !initializedRef.current) {
            return;
        }
        const state = loadingRef.current;
        const distanceFromBottom = getDistanceFromBottom(container);
        updateIsAtBottom(
            distanceFromBottom <= EDGE_THRESHOLD && !state.hasNewer,
        );

        if (container.scrollTop <= EDGE_THRESHOLD) {
            loadOlderKeepingPosition();
        }
        if (
            distanceFromBottom <= EDGE_THRESHOLD &&
            state.hasNewer &&
            !state.isLoadingNewer
        ) {
            loadNewer();
        }
    }, [containerRef, loadNewer, loadOlderKeepingPosition, updateIsAtBottom]);

    useEffect(() => {
        const container = containerRef.current;
        if (!container) {
            return undefined;
        }
        container.addEventListener('scroll', checkEdges, { passive: true });
        return () => container.removeEventListener('scroll', checkEdges);
    }, [checkEdges, containerRef, isReady]);

    useLayoutEffect(() => {
        const container = containerRef.current;
        if (!isReady || initializedRef.current || !container) {
            return;
        }
        initializedRef.current = true;
        const unreadElement =
            unreadMessageId &&
            container.querySelector<HTMLElement>(
                `[data-message-id="${unreadMessageId}"]`,
            );
        if (unreadElement) {
            unreadElement.scrollIntoView({ block: 'center' });
            updateIsAtBottom(
                getDistanceFromBottom(container) <= EDGE_THRESHOLD &&
                    !loadingRef.current.hasNewer,
            );
        } else {
            scrollToBottom();
        }
    }, [
        isReady,
        scrollToBottom,
        unreadMessageId,
        updateIsAtBottom,
        containerRef,
    ]);

    useLayoutEffect(() => {
        const container = containerRef.current;
        const restore = restoreRef.current;
        if (!container || !restore) {
            return;
        }
        restoreRef.current = null;
        container.scrollTop =
            container.scrollHeight - restore.scrollHeight + restore.scrollTop;
    }, [firstMessageKey, containerRef]);

    useLayoutEffect(() => {
        if (!initializedRef.current) {
            return;
        }
        if (isLastMessageOwn || isAtBottomRef.current) {
            scrollToBottom(isLastMessageOwn ? 'auto' : 'smooth');
        }
    }, [lastMessageKey, isLastMessageOwn, scrollToBottom]);

    useEffect(() => {
        const content = contentRef.current;
        if (!content) {
            return undefined;
        }
        const observer = new ResizeObserver(() => {
            if (initializedRef.current && isAtBottomRef.current) {
                scrollToBottom();
            }
        });
        observer.observe(content);
        return () => observer.disconnect();
    }, [contentRef, scrollToBottom, isReady]);

    useEffect(() => {
        const container = containerRef.current;
        if (
            isReady &&
            container &&
            container.scrollHeight <= container.clientHeight
        ) {
            loadOlderKeepingPosition();
        }
    }, [
        containerRef,
        firstMessageKey,
        isReady,
        loadOlderKeepingPosition,
        hasOlder,
    ]);

    return {
        isAtBottom,
        scrollToBottom,
    };
};
