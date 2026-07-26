import { rootClient } from 'features/api';
import {
    AvatarDto,
    CreateAvatarDto,
    DeleteAvatarDto,
} from 'features/domain/avatar/dto';

export const avatarApi = {
    create: async ({ userId, file }: CreateAvatarDto) => {
        const formData = new FormData();
        formData.append('file', file);
        const { data } = await rootClient.post<AvatarDto>(
            `/users/${userId}/avatars`,
            formData,
            {
                headers: {
                    'Content-Type': 'multipart/form-data',
                },
            },
        );
        return data;
    },

    delete: async ({ userId }: DeleteAvatarDto) => {
        const { data } = await rootClient.delete<AvatarDto>(
            `/users/${userId}/avatars`,
        );
        return data;
    },
};
