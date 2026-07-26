import { EquipmentTypesSearchParams } from 'features/domain/equipment-type';

export const equipmentTypeKeysFactory = {
    all: () => ['equipmentTypes'] as const,
    equipmentTypes: (params: EquipmentTypesSearchParams | undefined) =>
        [
            ...equipmentTypeKeysFactory.all(),
            ...(params ? [params] : []),
        ] as const,
    equipmentType: (id: number) => ['equipmentType', id] as const,
};
