import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import {
    ContactPersonDto,
    CreateContactPersonDto,
    UpdateContactPersonDto,
} from 'features/domain/contact-person';
import { historyKeysFactory } from 'features/domain/history';
import { userKeysFactory } from 'features/domain/user';

import { contactPersonApi } from './contact-person.api';
import { contactPersonKeysFactory } from './contact-person.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    contactPerson: ContactPersonDto,
) => {
    queryClient.setQueryData(
        contactPersonKeysFactory.contactPerson(contactPerson.id),
        contactPerson,
    );
    queryClient.invalidateQueries({
        queryKey: contactPersonKeysFactory.all(),
    });
    queryClient.invalidateQueries({
        queryKey: historyKeysFactory.all(),
    });
};

export const useContactPersonCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ContactPersonDto,
    CustomAxiosError,
    CreateContactPersonDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: contactPersonApi.create,
        onSuccess: (contactPerson) => {
            updateCache(queryClient, contactPerson);
        },
    });
};

export const useContactPersonUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ContactPersonDto,
    CustomAxiosError,
    UpdateEntity<UpdateContactPersonDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: contactPersonApi.update,
        onSuccess: (contactPerson) => {
            updateCache(queryClient, contactPerson);
        },
    });
};

export const useContactPersonDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: contactPersonApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.invalidateQueries({
                queryKey: contactPersonKeysFactory.contactPerson(id),
            });
            queryClient.invalidateQueries({
                queryKey: userKeysFactory.user(id),
            });
            queryClient.invalidateQueries({
                queryKey: contactPersonKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};
