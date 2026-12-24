import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    TruckDto,
    UpdateTruckDto,
    useTruckUpdateMutation,
} from 'features/domain/truck';
import { toUnitWriteDto } from 'features/domain/unit';

import { useTruckFormModal } from './useTruckFormModal';

interface UseTruckUpdateModalHook {
    truck: TruckDto;
}

export const useTruckUpdateModal = ({ truck }: UseTruckUpdateModalHook) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('truck', {
        keyPrefix: 'modal.update',
    });
    const { mutateAsync: updateTruck, isPending: loading } =
        useTruckUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateTruckDto) => {
        const resultDto = await updateTruck({
            id: truck.id,
            entity: toUnitWriteDto(dto),
        });
        notification.success({
            description: t('success', {
                serialNumber: resultDto.serialNumber,
            }),
        });
    };

    return useTruckFormModal({
        entityId: truck.id,
        defaultValue: truck,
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
