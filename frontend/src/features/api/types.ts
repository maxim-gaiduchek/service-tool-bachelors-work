import { IdDto } from 'features/common';
import { type ErrorText } from 'features/errors';

import 'axios';
import '@tanstack/react-query';

declare module 'axios' {
    interface AxiosRequestConfig {
        skipTokenRefresh?: boolean;
        csrfRetried?: boolean;
        tokenRefreshed?: boolean;
    }
}

export interface AppRequestMeta extends Record<string, unknown> {
    silent?: boolean;
    errorTitle?: ErrorText;
}

declare module '@tanstack/react-query' {
    interface Register {
        queryMeta: AppRequestMeta;
        mutationMeta: AppRequestMeta;
    }
}

export interface UseEntitiesQueryByIdsResult<TEntity extends IdDto> {
    data?: TEntity[];
    isLoading: boolean;
}

export type UseEntitiesQueryByIds<TEntity extends IdDto> = (
    ids: number[],
    enabled: boolean,
) => UseEntitiesQueryByIdsResult<TEntity>;
