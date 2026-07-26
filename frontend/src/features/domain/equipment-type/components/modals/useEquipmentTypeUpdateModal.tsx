import { App } from 'antd';
import {
    EquipmentTypeDto,
    UpdateEquipmentTypeDto,
    useEquipmentTypeUpdateMutation,
} from 'features/domain/equipment-type';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useEquipmentTypeFormModal } from './useEquipmentTypeFormModal';

interface UseEquipmentTypeUpdateModalProps {
    equipmentType: EquipmentTypeDto;
}

export const useEquipmentTypeUpdateModal = ({
    equipmentType,
}: UseEquipmentTypeUpdateModalProps) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateEquipmentType, isPending: loading } =
        useEquipmentTypeUpdateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'equipmentType.modal.update';

    const onFinish = async (dto: UpdateEquipmentTypeDto) => {
        try {
            const resultDto = await updateEquipmentType({
                id: equipmentType.id,
                entity: dto,
            });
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

    return useEquipmentTypeFormModal<UpdateEquipmentTypeDto>({
        defaultValue: equipmentType,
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
