import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    EquipmentTypeDto,
    UpdateEquipmentTypeDto,
    useEquipmentTypeUpdateMutation,
} from 'features/domain/equipment-type';

import { useEquipmentTypeFormModal } from './useEquipmentTypeFormModal';

interface UseEquipmentTypeUpdateModalProps {
    equipmentType: EquipmentTypeDto;
}

export const useEquipmentTypeUpdateModal = ({
    equipmentType,
}: UseEquipmentTypeUpdateModalProps) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('equipmentType', {
        keyPrefix: 'modal.update',
    });
    const { mutateAsync: updateEquipmentType, isPending: loading } =
        useEquipmentTypeUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateEquipmentTypeDto) => {
        const resultDto = await updateEquipmentType({
            id: equipmentType.id,
            entity: dto,
        });
        notification.success({
            description: t('success', {
                name: fetchTranslationOrFallback(resultDto.names, lang),
            }),
        });
    };

    return useEquipmentTypeFormModal<UpdateEquipmentTypeDto>({
        defaultValue: equipmentType,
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
