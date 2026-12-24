import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    CreateRegionDto,
    useRegionCreateMutation,
} from 'features/domain/region';

import { useRegionFormModal } from './useRegionFormModal';

export const useRegionCreationModal = () => {
    const { notification } = App.useApp();

    const { t } = useTranslation('region', { keyPrefix: 'modal.create' });
    const { mutateAsync: createRegion, isPending: loading } =
        useRegionCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateRegionDto) => {
        const resultDto = await createRegion(dto);
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useRegionFormModal<CreateRegionDto>({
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
