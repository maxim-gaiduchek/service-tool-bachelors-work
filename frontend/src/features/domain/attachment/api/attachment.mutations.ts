import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import {
    AttachmentDto,
    CreateAttachmentDto,
    UpdateAttachmentDto,
} from 'features/domain/attachment';
import { historyKeysFactory } from 'features/domain/history';
import { modelKeysFactory } from 'features/domain/model';

import { attachmentApi } from './attachment.api';
import { attachmentKeysFactory } from './attachment.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    component: AttachmentDto,
) => {
    queryClient.setQueryData(
        attachmentKeysFactory.attachment(component.id),
        component,
    );
    queryClient.invalidateQueries({
        queryKey: attachmentKeysFactory.all(),
    });
};

export const useAttachmentCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<AttachmentDto, CustomAxiosError, CreateAttachmentDto> => {
    const queryClient = useQueryClient();

    return useMutation({
        meta,
        mutationFn: attachmentApi.create,
        onSuccess: (component) => {
            updateCache(queryClient, component);
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: modelKeysFactory.all(),
            });
        },
    });
};

export const useAttachmentUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    AttachmentDto,
    CustomAxiosError,
    UpdateEntity<UpdateAttachmentDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: attachmentApi.update,
        onSuccess: (component) => {
            updateCache(queryClient, component);
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: modelKeysFactory.all(),
            });
        },
    });
};

export const useAttachmentDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: attachmentApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: attachmentKeysFactory.attachment(id),
            });
            queryClient.invalidateQueries({
                queryKey: attachmentKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};
