import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    CreateEquipmentTypeDto,
    useEquipmentTypeCreateMutation,
} from 'features/domain/equipment-type';
import { UnitType } from 'features/domain/unit';

import { useEquipmentTypeFormModal } from './useEquipmentTypeFormModal';

interface UseEquipmentTypeCreationModalHook {
    defaultUnitType?: UnitType;
}

export const useEquipmentTypeCreationModal = ({
    defaultUnitType,
}: UseEquipmentTypeCreationModalHook = {}) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('equipmentType', {
        keyPrefix: 'modal.create',
    });
    const { mutateAsync: createEquipmentType, isPending: loading } =
        useEquipmentTypeCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateEquipmentTypeDto) => {
        const resultDto = await createEquipmentType(dto);
        notification.success({
            description: t('success', {
                name: fetchTranslationOrFallback(resultDto.names, lang),
            }),
        });
    };

    return useEquipmentTypeFormModal<CreateEquipmentTypeDto>({
        defaultValue: {
            unitType: defaultUnitType,
        },
        modalProps: {
            title: t('title'),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
