import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { CreateModelDto, useModelCreateMutation } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

import { useModelFormModal } from './useModelFormModal';

interface UseModelCreationModalProps {
    unitType?: UnitType;
    defaultManufacturerId?: number;
}

export const useModelCreationModal = ({
    unitType,
    defaultManufacturerId,
}: UseModelCreationModalProps = {}) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('model', { keyPrefix: 'modal.create' });
    const { mutateAsync: createModel, isPending: loading } =
        useModelCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateModelDto) => {
        const resultDto = await createModel(dto);
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useModelFormModal<CreateModelDto>({
        unitType,
        defaultValue: defaultManufacturerId
            ? { manufacturer: { id: defaultManufacturerId } }
            : undefined,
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
