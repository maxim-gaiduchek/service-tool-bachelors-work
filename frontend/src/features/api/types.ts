import { IdDto } from 'features/common';

import 'axios';

declare module 'axios' {
    interface AxiosRequestConfig {
        isTokenRefresh?: boolean;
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
