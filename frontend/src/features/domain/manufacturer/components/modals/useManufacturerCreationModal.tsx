import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    CreateManufacturerDto,
    useManufacturerCreateMutation,
} from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';

import { useManufacturerFormModal } from './useManufacturerFormModal';

interface UseManufacturerCreationModalHook {
    defaultUnitType?: UnitType;
}

export const useManufacturerCreationModal = ({
    defaultUnitType,
}: UseManufacturerCreationModalHook = {}) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('manufacturer', { keyPrefix: 'modal.create' });
    const { mutateAsync: createManufacturer, isPending: loading } =
        useManufacturerCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateManufacturerDto) => {
        const resultDto = await createManufacturer(dto);
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useManufacturerFormModal<CreateManufacturerDto>({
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
