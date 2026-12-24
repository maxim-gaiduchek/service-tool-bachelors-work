import { rootClient } from 'features/api';

import { UnitDto } from 'features/domain/unit';

const URL = '/units';

export const unitApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<UnitDto>(`${URL}/${id}`);
        return data;
    },
};
