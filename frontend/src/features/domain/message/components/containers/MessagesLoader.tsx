import React, {
    RefObject,
    useEffect,
    useLayoutEffect,
    useRef,
    useState,
} from 'react';

import { MessageDto, useChatHistoryQuery } from 'features/domain/message';
import { compareDates } from "features/domain/user";
import { UUID } from "node:crypto";
import { useTranslation } from 'react-i18next';

import { LoadingLayout } from 'components/layout';
import { useElementVisibleInContainer } from 'hooks';

import { ChatSystemMessage } from './ChatSystemMessage';
import { MessagesDisplay } from './MessagesDisplay';

interface CurrentMessagesLoaderProps {
    chatId: UUID;
    rootRef?: RefObject<HTMLElement | null>;
    onInitialAnchorReady?: (element: HTMLElement | null) => void;
    appendedEvent?: AppendedMessageEvent;
}

const MAX_MESSAGES = 20;
const BOTTOM_STICKY_THRESHOLD = 16;

type LoadDirection = 'OLDER' | 'NEWER' | null;

type ScrollAnchorSnapshot = {
    direction: Exclude<LoadDirection, null> | 'QUEUE_FLUSH';
    messageId: UUID;
    topOffset: number;
};

type AppendedMessageSource = 'REMOTE' | 'LOCAL';

interface AppendedMessageEvent {
    message: MessageDto;
    source: AppendedMessageSource;
}

type AppendScrollMode = 'NONE' | 'TO_BOTTOM';

export const MessagesLoader: React.FC<CurrentMessagesLoaderProps> = ({
    chatId,
    rootRef,
    onInitialAnchorReady,
    appendedEvent,
}) => {
    const { t } = useTranslation();

    const topSentinelRef = useRef<HTMLDivElement | null>(null);
    const bottomSentinelRef = useRef<HTMLDivElement | null>(null);
    const newMessagesRef = useRef<HTMLDivElement | null>(null);
    const bottomAnchorRef = useRef<HTMLDivElement | null>(null);

    const scrollAnchorRef = useRef<ScrollAnchorSnapshot | null>(null);
    const initialScrollDoneRef = useRef(false);

    const topLoadArmedRef = useRef(true);
    const bottomLoadArmedRef = useRef(true);

    const appendScrollModeRef = useRef<AppendScrollMode>('NONE');

    const [allMessages, setAllMessages] = useState<MessageDto[]>([]);
    const [queuedAppendedMessages, setQueuedAppendedMessages] = useState<
        AppendedMessageEvent[]
    >([]);

    const [olderOffset, setOlderOffset] = useState<string | undefined>(
        undefined,
    );
    const [newerOffset, setNewerOffset] = useState<string | undefined>(
        undefined,
    );

    const [olderEnabled, setOlderEnabled] = useState(false);
    const [newerEnabled, setNewerEnabled] = useState(false);

    const [hasOlder, setHasOlder] = useState(false);
    const [hasNewer, setHasNewer] = useState(false);

    const [firstUnseenMessageId, setFirstUnseenMessageId] = useState<
        UUID | undefined
    >(undefined);
    const [showNewMessagesDivider, setShowNewMessagesDivider] = useState<
        boolean | undefined
    >(false);

    const { data: currentMessages, isPending: currentLoading } =
        useChatHistoryQuery(chatId, 'CURRENT');
    const { data: olderMessages, isFetching: olderLoading } =
        useChatHistoryQuery(chatId, 'OLDER', olderOffset, olderEnabled);
    const { data: newerMessages, isFetching: newerLoading } =
        useChatHistoryQuery(chatId, 'NEWER', newerOffset, newerEnabled);

    const isNearBottom = () => {
        const root = rootRef?.current;
        if (!root) {
            return false;
        }

        return (
            root.scrollHeight - root.clientHeight - root.scrollTop <=
            BOTTOM_STICKY_THRESHOLD
        );
    };

    const captureBoundaryAnchor = (
        direction: Exclude<LoadDirection, null> | 'QUEUE_FLUSH',
    ) => {
        const root = rootRef?.current;
        if (!root) {
            return;
        }

        const messageNodes =
            root.querySelectorAll<HTMLElement>('[data-message-id]');

        if (messageNodes.length === 0) {
            return;
        }

        const anchorNode =
            direction === 'OLDER'
                ? messageNodes[0]
                : messageNodes[messageNodes.length - 1];

        const { messageId } = anchorNode.dataset;
        if (!messageId) {
            return;
        }

        const rootRect = root.getBoundingClientRect();
        const anchorRect = anchorNode.getBoundingClientRect();

        scrollAnchorRef.current = {
            direction,
            messageId: messageId as UUID,
            topOffset: anchorRect.top - rootRect.top,
        };
    };

    const mergeUniqueMessages = (
        prev: MessageDto[],
        next: MessageDto[],
    ): MessageDto[] => {
        if (next.length === 0) {
            return prev;
        }

        const map = new Map<UUID, MessageDto>();

        [...prev, ...next]
            .sort((a, b) => compareDates(a.createdAt, b.createdAt))
            .forEach((message) => {
                map.set(message.id, message);
            });

        return [...map.values()].sort((a, b) =>
            compareDates(a.createdAt, b.createdAt),
        );
    };

    useEffect(() => {
        setAllMessages([]);
        setQueuedAppendedMessages([]);
        setOlderOffset(undefined);
        setNewerOffset(undefined);
        setOlderEnabled(false);
        setNewerEnabled(false);
        setHasOlder(false);
        setHasNewer(false);
        setFirstUnseenMessageId(undefined);
        setShowNewMessagesDivider(undefined);

        scrollAnchorRef.current = null;
        initialScrollDoneRef.current = false;
        appendScrollModeRef.current = 'NONE';

        topLoadArmedRef.current = true;
        bottomLoadArmedRef.current = true;
    }, [chatId]);

    useEffect(() => {
        if (!currentMessages) {
            return;
        }

        const sorted = [...currentMessages].sort((a, b) =>
            compareDates(a.createdAt, b.createdAt),
        );
        setAllMessages(sorted);

        if (sorted.length > 0) {
            setOlderOffset(sorted[0].createdAt);
            setNewerOffset(sorted[sorted.length - 1].createdAt);
        }

        const firstUnseenMessageIndex = sorted.findIndex(
            (message) => !message.seen,
        );
        const seenMessages =
            firstUnseenMessageIndex === -1
                ? sorted
                : sorted.slice(0, firstUnseenMessageIndex);
        const unseenMessages =
            firstUnseenMessageIndex === -1
                ? []
                : sorted.slice(firstUnseenMessageIndex);

        setHasOlder(seenMessages.length === MAX_MESSAGES);
        setHasNewer(unseenMessages.length === MAX_MESSAGES);
        if (firstUnseenMessageIndex === -1) {
            setFirstUnseenMessageId(undefined);
            setShowNewMessagesDivider(undefined);
        } else {
            setFirstUnseenMessageId(sorted[firstUnseenMessageIndex].id);
            setShowNewMessagesDivider(
                firstUnseenMessageIndex > 0 &&
                    firstUnseenMessageIndex < allMessages.length,
            );
        }
    }, [currentMessages]);

    useEffect(() => {
        if (!olderEnabled || olderLoading) {
            return;
        }

        const sortedOlder = [...(olderMessages ?? [])].sort((a, b) =>
            compareDates(a.createdAt, b.createdAt),
        );

        if (sortedOlder.length === 0) {
            setHasOlder(false);
            setOlderEnabled(false);
            scrollAnchorRef.current = null;
            return;
        }

        setAllMessages((prev) => mergeUniqueMessages(prev, sortedOlder));
        setOlderOffset(sortedOlder[0].createdAt);
        setHasOlder(sortedOlder.length === MAX_MESSAGES);
        setOlderEnabled(false);
    }, [olderEnabled, olderLoading, olderMessages]);

    useEffect(() => {
        if (!newerEnabled || newerLoading) {
            return;
        }

        const sortedNewer = [...(newerMessages ?? [])].sort((a, b) =>
            compareDates(a.createdAt, b.createdAt),
        );

        if (sortedNewer.length === 0) {
            setHasNewer(false);
            setNewerEnabled(false);
            scrollAnchorRef.current = null;
            return;
        }

        setAllMessages((prev) => mergeUniqueMessages(prev, sortedNewer));
        setNewerOffset(sortedNewer[sortedNewer.length - 1].createdAt);
        setHasNewer(sortedNewer.length === MAX_MESSAGES);
        setNewerEnabled(false);
    }, [newerEnabled, newerLoading, newerMessages]);

    useLayoutEffect(() => {
        const root = rootRef?.current;
        const snapshot = scrollAnchorRef.current;

        if (!root || !snapshot) {
            return;
        }

        if (
            (snapshot.direction === 'OLDER' && olderLoading) ||
            (snapshot.direction === 'NEWER' && newerLoading)
        ) {
            return;
        }

        const anchorNode = root.querySelector<HTMLElement>(
            `[data-message-id="${snapshot.messageId}"]`,
        );

        if (!anchorNode) {
            return;
        }

        const rootRect = root.getBoundingClientRect();
        const anchorRect = anchorNode.getBoundingClientRect();
        const currentTopOffset = anchorRect.top - rootRect.top;
        const delta = currentTopOffset - snapshot.topOffset;

        root.scrollTop += delta;

        scrollAnchorRef.current = null;
    }, [allMessages, olderLoading, newerLoading, rootRef]);

    useLayoutEffect(() => {
        const root = rootRef?.current;
        if (!root) {
            return;
        }

        if (appendScrollModeRef.current !== 'TO_BOTTOM') {
            return;
        }

        root.scrollTop = root.scrollHeight;
        appendScrollModeRef.current = 'NONE';
    }, [allMessages, rootRef]);

    const topVisible = useElementVisibleInContainer({
        targetRef: topSentinelRef,
        rootRef,
        rootMargin: '120px 0px 0px 0px',
        threshold: 0,
        enabled: hasOlder && !olderEnabled && !olderLoading,
    });

    const bottomVisible = useElementVisibleInContainer({
        targetRef: bottomSentinelRef,
        rootRef,
        rootMargin: '0px 0px 120px 0px',
        threshold: 0,
        enabled: hasNewer && !newerEnabled && !newerLoading,
    });

    useEffect(() => {
        if (!topVisible) {
            topLoadArmedRef.current = true;
        }
    }, [topVisible]);

    useEffect(() => {
        if (!bottomVisible) {
            bottomLoadArmedRef.current = true;
        }
    }, [bottomVisible]);

    useEffect(() => {
        if (
            !topVisible ||
            !hasOlder ||
            olderEnabled ||
            olderLoading ||
            !topLoadArmedRef.current
        ) {
            return;
        }

        captureBoundaryAnchor('OLDER');
        topLoadArmedRef.current = false;
        setOlderEnabled(true);
    }, [topVisible, hasOlder, olderEnabled, olderLoading]);

    useEffect(() => {
        if (
            !bottomVisible ||
            !hasNewer ||
            newerEnabled ||
            newerLoading ||
            !bottomLoadArmedRef.current
        ) {
            return;
        }

        captureBoundaryAnchor('NEWER');
        bottomLoadArmedRef.current = false;
        setNewerEnabled(true);
    }, [bottomVisible, hasNewer, newerEnabled, newerLoading]);

    useEffect(() => {
        console.log('HERERE', 'appendedEvent', appendedEvent, hasNewer);
        if (!appendedEvent) {
            return;
        }

        const { message, source } = appendedEvent;

        if (hasNewer) {
            setQueuedAppendedMessages((prev) =>
                [...prev, appendedEvent].sort((a, b) =>
                    compareDates(a.message.createdAt, b.message.createdAt),
                ),
            );
            return;
        }

        const shouldStickToBottom =
            source === 'LOCAL' || (source === 'REMOTE' && isNearBottom());

        if (shouldStickToBottom) {
            appendScrollModeRef.current = 'TO_BOTTOM';
        }

        setAllMessages((prev) =>
            [...prev, message].sort((a, b) =>
                compareDates(a.createdAt, b.createdAt),
            ),
        );

        setNewerOffset((prevOffset) => {
            if (!prevOffset) {
                return message.createdAt;
            }
            return compareDates(prevOffset, message.createdAt) < 0
                ? message.createdAt
                : prevOffset;
        });
    }, [appendedEvent, hasNewer]);

    useEffect(() => {
        if (hasNewer || queuedAppendedMessages.length === 0) {
            return;
        }

        const hasLocal = queuedAppendedMessages.some(
            (item) => item.source === 'LOCAL',
        );

        if (hasLocal) {
            appendScrollModeRef.current = 'TO_BOTTOM';
        } else {
            captureBoundaryAnchor('QUEUE_FLUSH');
        }

        const flushedMessages = queuedAppendedMessages.map(
            (item) => item.message,
        );

        setAllMessages((prev) => mergeUniqueMessages(prev, flushedMessages));
        setQueuedAppendedMessages([]);

        const lastQueuedMessage = flushedMessages[flushedMessages.length - 1];

        if (lastQueuedMessage) {
            setNewerOffset((prevOffset) => {
                if (!prevOffset) {
                    return lastQueuedMessage.createdAt;
                }

                return compareDates(prevOffset, lastQueuedMessage.createdAt) < 0
                    ? lastQueuedMessage.createdAt
                    : prevOffset;
            });
        }
    }, [hasNewer, queuedAppendedMessages]);

    useEffect(() => {
        if (
            currentLoading ||
            allMessages.length === 0 ||
            initialScrollDoneRef.current
        ) {
            return;
        }

        const target = showNewMessagesDivider
            ? newMessagesRef.current
            : bottomAnchorRef.current;

        onInitialAnchorReady?.(target);
        initialScrollDoneRef.current = true;
    }, [
        currentLoading,
        allMessages.length,
        showNewMessagesDivider,
        onInitialAnchorReady,
    ]);

    if (currentLoading) {
        return <LoadingLayout />;
    }

    if (allMessages.length === 0) {
        return <ChatSystemMessage>Chat created</ChatSystemMessage>;
    }

    return (
        <>
            <div ref={topSentinelRef} style={{ height: 1, width: '100%' }} />

            {olderLoading && <LoadingLayout style={{ height: '10%' }} />}

            {!hasOlder && (
                <ChatSystemMessage>
                    {t('chat.page.root.message.container.chatCreated')}
                </ChatSystemMessage>
            )}

            <MessagesDisplay
                messages={allMessages}
                firstUnseenMessageId={firstUnseenMessageId}
                newMessagesDividerRef={newMessagesRef}
            />

            {newerLoading && <LoadingLayout style={{ height: '10%' }} />}

            <div ref={bottomSentinelRef} style={{ height: 1, width: '100%' }} />
            <div ref={bottomAnchorRef} />
        </>
    );
};
