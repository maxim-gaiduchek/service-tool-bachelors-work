import {
    type MutationMeta,
    useMutation,
    UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import {
    CreateManufacturerDto,
    manufacturerApi,
    ManufacturerDto,
    UpdateManufacturerDto,
} from 'features/domain/manufacturer';

import { manufacturerKeysFactory } from './manufacturer.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    manufacturer: ManufacturerDto,
) => {
    queryClient.setQueryData(
        manufacturerKeysFactory.manufacturer(manufacturer.id),
        manufacturer,
    );
    queryClient.invalidateQueries({
        queryKey: manufacturerKeysFactory.all(),
    });
};

export const useManufacturerCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ManufacturerDto,
    CustomAxiosError,
    CreateManufacturerDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: manufacturerApi.create,
        onSuccess: (manufacturer) => {
            updateCache(queryClient, manufacturer);
        },
    });
};

export const useManufacturerUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ManufacturerDto,
    CustomAxiosError,
    UpdateEntity<UpdateManufacturerDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: manufacturerApi.update,
        onSuccess: (manufacturer) => {
            updateCache(queryClient, manufacturer);
        },
    });
};

export const useManufacturerDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: manufacturerApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: manufacturerKeysFactory.manufacturer(id),
            });

            queryClient.invalidateQueries({
                queryKey: manufacturerKeysFactory.all(),
            });
        },
    });
};
