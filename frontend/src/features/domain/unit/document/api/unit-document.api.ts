import { rootClient } from 'features/api';
import { IdDto } from 'features/common';
import {
    CreateUnitDocumentDto,
    UnitDocumentDto,
} from 'features/domain/unit/document';

const URL = '/units';

export const unitDocumentApi = {
    getAll: async (unitId: number) => {
        const { data } = await rootClient.get<UnitDocumentDto[]>(
            `${URL}/${unitId}/documents`,
        );
        return data;
    },

    create: async ({
        unitId,
        dto,
        file,
    }: {
        unitId: number;
        dto: CreateUnitDocumentDto;
        file?: File;
    }) => {
        const formData = new FormData();
        formData.append(
            'dto',
            new Blob([JSON.stringify(dto)], {
                type: 'application/json',
            }),
        );
        if (file) {
            formData.append('file', file);
        }
        const { data } = await rootClient.post<UnitDocumentDto>(
            `${URL}/${unitId}/documents`,
            formData,
            {
                headers: {
                    'Content-Type': 'multipart/form-data',
                },
            },
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/documents/${id}`);
    },
};
