import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateForkliftComponentDto,
    ForkliftComponentDto,
    UpdateForkliftComponentDto,
} from 'features/domain/forklift-component';
import { historyKeysFactory } from 'features/domain/history';
import { CustomAxiosError } from 'features/errors';

import { forkliftComponentApi } from './forklift-component.api';
import { forkliftComponentKeysFactory } from './forklift-component.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    component: ForkliftComponentDto,
) => {
    queryClient.setQueryData(
        forkliftComponentKeysFactory.forkliftComponent(component.id),
        component,
    );
    queryClient.invalidateQueries({
        queryKey: forkliftComponentKeysFactory.all(),
    });
};

export const useForkliftComponentCreateMutation = (): UseMutationResult<
    ForkliftComponentDto,
    CustomAxiosError,
    CreateForkliftComponentDto
> => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: forkliftComponentApi.create,
        onSuccess: (component) => {
            updateCache(queryClient, component);
        },
    });
};

export const useForkliftComponentUpdateMutation = (): UseMutationResult<
    ForkliftComponentDto,
    CustomAxiosError,
    UpdateEntity<UpdateForkliftComponentDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: forkliftComponentApi.update,
        onSuccess: (component) => {
            updateCache(queryClient, component);
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};

export const useForkliftComponentDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: forkliftComponentApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: forkliftComponentKeysFactory.forkliftComponent(id),
            });
            queryClient.invalidateQueries({
                queryKey: forkliftComponentKeysFactory.all(),
            });
        },
    });
};
