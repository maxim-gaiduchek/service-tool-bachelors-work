import { rootClient } from 'features/api';
import { UpdateEntity } from 'features/common';
import {
    UserDto,
    UserRoleChangeDto,
    UserSettingsDto,
} from 'features/domain/user';

export const userApi = {
    get: async (userId: number) => {
        const { data } = await rootClient.get<UserDto>(`/users/${userId}`);
        return data;
    },

    updateCurrentRole: async ({ userId, role }: UserRoleChangeDto) => {
        const { data } = await rootClient.put<UserDto>(
            `/users/${userId}/current-role`,
            undefined,
            {
                params: {
                    role,
                },
            },
        );
        return data;
    },

    updateSettings: async ({ id, entity }: UpdateEntity<UserSettingsDto>) => {
        const { data } = await rootClient.put<UserDto>(
            `/users/${id}/settings`,
            entity,
        );
        return data;
    },
};
