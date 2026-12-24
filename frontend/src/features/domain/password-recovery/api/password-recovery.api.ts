import { securityClient } from 'features/api';

import {
    PasswordRecoveryInfoDto,
    PasswordRecoveryInfoParams,
    PasswordRecoveryPasswordDto,
    PasswordRecoveryRequestDto,
} from 'features/domain/password-recovery';

const URL = '/users/auth/password-recovery';

export const passwordRecoveryApi = {
    getRequestInfo: async (params: PasswordRecoveryInfoParams) => {
        const { data } = await securityClient.get<PasswordRecoveryInfoDto>(
            URL,
            { params },
        );
        return data;
    },

    createRequest: async (dto: PasswordRecoveryRequestDto) => {
        await securityClient.post(URL, dto);
    },

    resetPassword: async (dto: PasswordRecoveryPasswordDto) => {
        await securityClient.post(`${URL}/reset`, dto);
    },
};
