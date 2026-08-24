import React, { type PropsWithChildren, useEffect } from 'react';

import {
    keepPreviousData,
    MutationCache,
    QueryCache,
    QueryClient,
    QueryClientProvider,
} from '@tanstack/react-query';
import type { NotificationInstance } from 'antd/es/notification/interface';
import { handleError } from 'features/errors';

import { useApp } from 'components/antd';

let notificationInstance!: NotificationInstance;

const handleReactQueryError = (error: Error) =>
    handleError(error, notificationInstance);

const queryClient = new QueryClient({
    queryCache: new QueryCache({
        onError: (error, query) => {
            if (!query.meta?.silent) {
                handleReactQueryError(error);
            }
        },
    }),
    mutationCache: new MutationCache({
        onError: (error, _variables, _context, mutation) => {
            if (!mutation.meta?.silent) {
                handleReactQueryError(error);
            }
        },
    }),
    defaultOptions: {
        queries: {
            staleTime: 5 * 60 * 1000,
            placeholderData: keepPreviousData,
        },
    },
});

const Provider: React.FC<PropsWithChildren> = ({ children }) => {
    const { notification } = useApp();

    useEffect(() => {
        notificationInstance = notification;
    }, [notification]);

    return (
        <QueryClientProvider client={queryClient}>
            {children}
        </QueryClientProvider>
    );
};

export { Provider as QueryClientProvider };
