import { App } from 'antd';
import {
    ManufacturerDto,
    UpdateManufacturerDto,
    useManufacturerUpdateMutation,
} from 'features/domain/manufacturer';
import { useTranslation } from 'react-i18next';

import { useManufacturerFormModal } from './useManufacturerFormModal';

interface UseManufacturerUpdateModalProps {
    manufacturer: ManufacturerDto;
}

export const useManufacturerUpdateModal = ({
    manufacturer,
}: UseManufacturerUpdateModalProps) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateManufacturer, isPending: loading } =
        useManufacturerUpdateMutation();

    const { t } = useTranslation();
    const ns = 'manufacturer.modal.update';

    const onFinish = async (dto: UpdateManufacturerDto) => {
        try {
            const resultDto = await updateManufacturer({
                id: manufacturer.id,
                entity: dto,
            });
            notification.success({
                description: t(`${ns}.success`, { name: resultDto.name }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    return useManufacturerFormModal<UpdateManufacturerDto>({
        defaultValue: manufacturer,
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
