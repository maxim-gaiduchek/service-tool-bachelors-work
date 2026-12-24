import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    ManufacturerDto,
    UpdateManufacturerDto,
    useManufacturerUpdateMutation,
} from 'features/domain/manufacturer';

import { useManufacturerFormModal } from './useManufacturerFormModal';

interface UseManufacturerUpdateModalProps {
    manufacturer: ManufacturerDto;
}

export const useManufacturerUpdateModal = ({
    manufacturer,
}: UseManufacturerUpdateModalProps) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('manufacturer', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateManufacturer, isPending: loading } =
        useManufacturerUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateManufacturerDto) => {
        const resultDto = await updateManufacturer({
            id: manufacturer.id,
            entity: dto,
        });
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useManufacturerFormModal<UpdateManufacturerDto>({
        defaultValue: manufacturer,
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
