import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';

import {
    AttachmentDto,
    AttachmentsPageDto,
    AttachmentsSearchParams,
    CreateAttachmentDto,
    UpdateAttachmentDto,
} from 'features/domain/attachment';

const URL = '/trucks/attachments';

export const attachmentApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<AttachmentDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params: AttachmentsSearchParams) => {
        const { data } = await rootClient.get<AttachmentsPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateAttachmentDto) => {
        const { data } = await rootClient.post<AttachmentDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateAttachmentDto>) => {
        const { data } = await rootClient.put<AttachmentDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
