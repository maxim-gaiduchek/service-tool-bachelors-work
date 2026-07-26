import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    ContactPersonDto,
    CreateContactPersonDto,
    UpdateContactPersonDto,
} from 'features/domain/contact-person';
import { CustomAxiosError } from 'features/errors';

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
};

export const useContactPersonCreateMutation = (): UseMutationResult<
    ContactPersonDto,
    CustomAxiosError,
    CreateContactPersonDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: contactPersonApi.create,
        onSuccess: (contactPerson) => {
            updateCache(queryClient, contactPerson);
        },
    });
};

export const useContactPersonUpdateMutation = (): UseMutationResult<
    ContactPersonDto,
    CustomAxiosError,
    UpdateEntity<UpdateContactPersonDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: contactPersonApi.update,
        onSuccess: (contactPerson) => {
            updateCache(queryClient, contactPerson);
        },
    });
};

export const useContactPersonDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: contactPersonApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: contactPersonKeysFactory.contactPerson(id),
            });
            queryClient.invalidateQueries({
                queryKey: contactPersonKeysFactory.all(),
            });
        },
    });
};
