import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    CreateTruckDto,
    TruckDto,
    useTruckCreateMutation,
} from 'features/domain/truck';
import { toUnitCopyValues, toUnitWriteDto } from 'features/domain/unit';

import { useTruckFormModal } from './useTruckFormModal';

interface UseTruckCreationModalProps {
    copyFrom?: TruckDto;
}

export const useTruckCreationModal = ({
    copyFrom,
}: UseTruckCreationModalProps = {}) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('truck', { keyPrefix: 'modal.create' });
    const { mutateAsync: createTruck, isPending: loading } =
        useTruckCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateTruckDto) => {
        const resultDto = await createTruck(toUnitWriteDto(dto));
        notification.success({
            description: t('success', {
                serialNumber: resultDto.serialNumber,
            }),
        });
    };

    return useTruckFormModal({
        copyFromEntityId: copyFrom?.id,
        defaultValue: copyFrom && toUnitCopyValues(copyFrom),
        modalProps: {
            title: t(copyFrom ? 'copyTitle' : 'title'),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
