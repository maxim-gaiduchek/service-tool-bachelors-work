import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { UseEntitiesQueryByIds } from 'features/api';
import { CustomAxiosError } from 'features/errors';

import {
    AttachmentDto,
    AttachmentsPageDto,
    AttachmentsSearchParams,
} from 'features/domain/attachment';

import { attachmentApi } from './attachment.api';
import { attachmentKeysFactory } from './attachment.keys';

export const useAttachmentQuery = (
    attachmentId: number | undefined,
): UseQueryResult<AttachmentDto, CustomAxiosError> =>
    useQuery({
        queryKey: attachmentKeysFactory.attachment(attachmentId),
        placeholderData: undefined,
        queryFn: () => attachmentApi.get(attachmentId!),
        enabled: !!attachmentId,
    });

export const useAttachmentsQuery = (
    params: AttachmentsSearchParams,
    enabled = true,
    refetchOnMount?: boolean | 'always',
): UseQueryResult<AttachmentsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: attachmentKeysFactory.attachments(params),
        queryFn: () => attachmentApi.getAll(params),
        enabled,
        refetchOnMount,
    });

export const useAttachmentsQueryByIds: UseEntitiesQueryByIds<AttachmentDto> = (
    ids,
    enabled,
) => {
    const { data: attachmentsPage, isLoading } = useAttachmentsQuery(
        {
            ids,
            pageSize: ids.length,
        },
        enabled,
    );
    return {
        data: attachmentsPage?.attachments ?? [],
        isLoading,
    };
};
