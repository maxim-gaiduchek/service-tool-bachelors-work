import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateForkliftDto,
    ForkliftDto,
    UpdateComponentsOfForkliftDto,
    UpdateForkliftDto,
} from 'features/domain/forklift';
import { forkliftComponentKeysFactory } from 'features/domain/forklift-component';
import { historyKeysFactory } from 'features/domain/history';
import { CustomAxiosError } from 'features/errors';

import { forkliftApi } from './forklift.api';
import { forkliftKeysFactory } from './forklift.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    forklift: ForkliftDto,
) => {
    queryClient.setQueryData(
        forkliftKeysFactory.forklift(forklift.id),
        forklift,
    );
    queryClient.invalidateQueries({
        queryKey: forkliftKeysFactory.all(),
    });
};

export const useForkliftCreateMutation = (): UseMutationResult<
    ForkliftDto,
    CustomAxiosError,
    CreateForkliftDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: forkliftApi.create,
        onSuccess: (forklift) => {
            updateCache(queryClient, forklift);
        },
    });
};

export const useForkliftUpdateMutation = (): UseMutationResult<
    ForkliftDto,
    CustomAxiosError,
    UpdateEntity<UpdateForkliftDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: forkliftApi.update,
        onSuccess: (forklift) => {
            updateCache(queryClient, forklift);
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};

export const useForkliftDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: forkliftApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: forkliftKeysFactory.forklift(id),
            });
            queryClient.invalidateQueries({
                queryKey: forkliftKeysFactory.all(),
            });
        },
    });
};

export const useAttachComponentsToForkliftUpdateMutation =
    (): UseMutationResult<
        ForkliftDto,
        CustomAxiosError,
        UpdateEntity<UpdateComponentsOfForkliftDto>
    > => {
        const queryClient = useQueryClient();
        return useMutation({
            mutationFn: forkliftApi.updateComponents,
            onSuccess: (forklift) => {
                updateCache(queryClient, forklift);
                queryClient.invalidateQueries({
                    queryKey: forkliftComponentKeysFactory.all(),
                });
                queryClient.invalidateQueries({
                    queryKey: historyKeysFactory.all(),
                });
            },
        });
    };
