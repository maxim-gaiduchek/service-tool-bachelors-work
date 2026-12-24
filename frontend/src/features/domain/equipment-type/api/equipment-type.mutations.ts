import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import {
    CreateEquipmentTypeDto,
    EquipmentTypeDto,
    UpdateEquipmentTypeDto,
} from 'features/domain/equipment-type';

import { equipmentTypeApi } from './equipment-type.api';
import { equipmentTypeKeysFactory } from './equipment-type.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    equipmentType: EquipmentTypeDto,
) => {
    queryClient.setQueryData(
        equipmentTypeKeysFactory.equipmentType(equipmentType.id),
        equipmentType,
    );
    queryClient.invalidateQueries({
        queryKey: equipmentTypeKeysFactory.all(),
    });
};

export const useEquipmentTypeCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    EquipmentTypeDto,
    CustomAxiosError,
    CreateEquipmentTypeDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: equipmentTypeApi.create,
        onSuccess: (equipmentType) => {
            updateCache(queryClient, equipmentType);
        },
    });
};

export const useEquipmentTypeUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    EquipmentTypeDto,
    CustomAxiosError,
    UpdateEntity<UpdateEquipmentTypeDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: equipmentTypeApi.update,
        onSuccess: (equipmentType) => {
            updateCache(queryClient, equipmentType);
        },
    });
};

export const useEquipmentTypeDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: equipmentTypeApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: equipmentTypeKeysFactory.equipmentType(id),
            });
            queryClient.invalidateQueries({
                queryKey: equipmentTypeKeysFactory.all(),
            });
        },
    });
};
