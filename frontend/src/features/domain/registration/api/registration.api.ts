import { securityClient } from 'features/api';

import {
    UserRegistrationDto,
    UserRegistrationInfoDto,
    UserRegistrationInfoParams,
} from 'features/domain/registration';

const URL = '/users/auth/registration';

export const userRegistrationApi = {
    getRegistrationInfo: async (params: UserRegistrationInfoParams) => {
        const { data } = await securityClient.get<UserRegistrationInfoDto>(
            URL,
            { params },
        );
        return data;
    },

    registerUser: async (dto: UserRegistrationDto) => {
        await securityClient.post(URL, dto);
    },
};
