import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    ModelDto,
    UpdateModelDto,
    useModelUpdateMutation,
} from 'features/domain/model';

import { useModelFormModal } from './useModelFormModal';

interface UseModelUpdateModalProps {
    model: ModelDto;
}

export const useModelUpdateModal = ({ model }: UseModelUpdateModalProps) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('model', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateModel, isPending: loading } =
        useModelUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateModelDto) => {
        const resultDto = await updateModel({ id: model.id, entity: dto });
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useModelFormModal<UpdateModelDto>({
        unitType: model.manufacturer.unitType,
        defaultValue: {
            name: model.name,
            description: model.description,
            manufacturer: { id: model.manufacturer.id },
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
