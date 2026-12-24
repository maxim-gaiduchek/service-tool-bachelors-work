import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import {
    ContactPeoplePageDto,
    ContactPeopleSearchParams,
    ContactPersonDto,
} from 'features/domain/contact-person';

import { contactPersonApi } from './contact-person.api';
import { contactPersonKeysFactory } from './contact-person.keys';

export const useContactPersonQuery = (
    contactPersonId: number | undefined,
): UseQueryResult<ContactPersonDto, CustomAxiosError> =>
    useQuery({
        queryKey: contactPersonKeysFactory.contactPerson(contactPersonId),
        placeholderData: undefined,
        queryFn: () => contactPersonApi.get(contactPersonId!),
        enabled: !!contactPersonId,
    });

export const useContactPeopleQuery = (
    params: ContactPeopleSearchParams,
    enabled = true,
    refetchOnMount?: boolean | 'always',
): UseQueryResult<ContactPeoplePageDto, CustomAxiosError> =>
    useQuery({
        queryKey: contactPersonKeysFactory.contactPeople(params),
        queryFn: () => contactPersonApi.getAll(params),
        enabled,
        refetchOnMount,
    });
