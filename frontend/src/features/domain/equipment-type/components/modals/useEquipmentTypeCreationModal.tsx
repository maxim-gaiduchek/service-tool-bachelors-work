import { App } from 'antd';
import {
    CreateEquipmentTypeDto,
    useEquipmentTypeCreateMutation,
} from 'features/domain/equipment-type';
import { UnitType } from 'features/domain/unit';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useEquipmentTypeFormModal } from './useEquipmentTypeFormModal';

interface UseEquipmentTypeCreationModalHook {
    defaultUnitType?: UnitType;
}

export const useEquipmentTypeCreationModal = ({
    defaultUnitType,
}: UseEquipmentTypeCreationModalHook = {}) => {
    const { notification } = App.useApp();
    const { mutateAsync: createEquipmentType, isPending: loading } =
        useEquipmentTypeCreateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'equipmentType.modal.create';

    const onFinish = async (dto: CreateEquipmentTypeDto) => {
        try {
            const resultDto = await createEquipmentType(dto);
            notification.success({
                description: t(`${ns}.success`, {
                    name: fetchTranslationOrFallback(resultDto.names, lang),
                }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    return useEquipmentTypeFormModal<CreateEquipmentTypeDto>({
        defaultValue: {
            unitType: defaultUnitType,
        },
        modalProps: {
            title: t(`${ns}.title`),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
