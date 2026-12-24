import { QueryClient, QueryKey } from '@tanstack/react-query';

export const invalidateQueryKeys = (
    queryClient: QueryClient,
    queryKeys: readonly QueryKey[],
) =>
    Promise.all(
        queryKeys.map((queryKey) =>
            queryClient.invalidateQueries({ queryKey }),
        ),
    );
