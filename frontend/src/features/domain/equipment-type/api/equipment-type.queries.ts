import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import {
    EquipmentTypeDto,
    EquipmentTypesSearchParams,
} from 'features/domain/equipment-type';

import { equipmentTypeApi } from './equipment-type.api';
import { equipmentTypeKeysFactory } from './equipment-type.keys';

export const useEquipmentTypeQuery = (
    equipmentTypeId: number,
): UseQueryResult<EquipmentTypeDto, CustomAxiosError> =>
    useQuery({
        queryKey: equipmentTypeKeysFactory.equipmentType(equipmentTypeId),
        placeholderData: undefined,
        queryFn: () => equipmentTypeApi.get(equipmentTypeId),
    });

export const useEquipmentTypesQuery = (
    params?: EquipmentTypesSearchParams,
): UseQueryResult<EquipmentTypeDto[], CustomAxiosError> =>
    useQuery({
        queryKey: equipmentTypeKeysFactory.equipmentTypes(params),
        queryFn: () => equipmentTypeApi.getAll(params),
    });
