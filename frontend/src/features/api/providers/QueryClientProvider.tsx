import React, { type PropsWithChildren, useEffect } from 'react';

import {
    keepPreviousData,
    MutationCache,
    QueryCache,
    QueryClient,
    QueryClientProvider,
} from '@tanstack/react-query';
import type { NotificationInstance } from 'antd/es/notification/interface';
import { isAxiosError } from 'axios';

import { useApp } from 'components/antd';

import { AppRequestMeta } from 'features/api/types';
import { processError } from 'features/errors';

let notificationInstance!: NotificationInstance;

const handleReactQueryError = (error: Error, meta?: AppRequestMeta) => {
    if (!meta?.silent) {
        processError(error, notificationInstance, { title: meta?.errorTitle });
    }
};

const MAX_QUERY_RETRIES = 3;

const shouldRetryQuery = (failureCount: number, error: Error) => {
    const status = isAxiosError(error) ? error.response?.status : undefined;
    if (status !== undefined && status >= 400 && status < 500) {
        return false;
    }
    return failureCount < MAX_QUERY_RETRIES;
};

const queryClient = new QueryClient({
    queryCache: new QueryCache({
        onError: (error, query) => handleReactQueryError(error, query.meta),
    }),
    mutationCache: new MutationCache({
        onError: (error, _variables, _context, mutation) =>
            handleReactQueryError(error, mutation.meta),
    }),
    defaultOptions: {
        queries: {
            staleTime: 5 * 60 * 1000,
            placeholderData: keepPreviousData,
            retry: shouldRetryQuery,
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
