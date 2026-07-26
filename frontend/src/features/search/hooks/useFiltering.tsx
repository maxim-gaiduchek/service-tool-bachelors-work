import { Dispatch, SetStateAction, useState } from 'react';

import { useSearchParams } from 'react-router-dom';

export interface UseFilteringProps<TSearchParams extends object> {
    initParams?: TSearchParams;
    mapper?: (searchParams: URLSearchParams) => TSearchParams;
}

export interface FilteringConfig<TSearchParams> {
    filterParams: TSearchParams;
    setFilterParams: Dispatch<SetStateAction<TSearchParams>>;
}

export const useFiltering = <TSearchParams extends object>({
    initParams = {} as TSearchParams,
    mapper,
}: UseFilteringProps<TSearchParams> = {}): FilteringConfig<TSearchParams> => {
    const [searchParams] = useSearchParams();

    const [filterParams, setFilterParams] = useState<TSearchParams>(() => {
        if (initParams) {
            return initParams;
        }
        return mapper ? mapper(searchParams) : ({} as TSearchParams);
    });

    return {
        filterParams,
        setFilterParams,
    };
};
