import { App } from 'antd';
import {
    CreateManufacturerDto,
    useManufacturerCreateMutation,
} from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { useManufacturerFormModal } from './useManufacturerFormModal';

interface UseManufacturerCreationModalHook {
    defaultUnitType?: UnitType;
}

export const useManufacturerCreationModal = ({
    defaultUnitType,
}: UseManufacturerCreationModalHook = {}) => {
    const { notification } = App.useApp();
    const { mutateAsync: createManufacturer, isPending: loading } =
        useManufacturerCreateMutation();

    const { t } = useTranslation();
    const ns = 'manufacturer.modal.create';

    const onFinish = async (dto: CreateManufacturerDto) => {
        try {
            const resultDto = await createManufacturer(dto);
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

    return useManufacturerFormModal<CreateManufacturerDto>({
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
