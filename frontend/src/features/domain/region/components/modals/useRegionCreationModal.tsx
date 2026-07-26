import { App } from 'antd';
import {
    CreateRegionDto,
    useRegionCreateMutation,
} from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { useRegionFormModal } from './useRegionFormModal';

export const useRegionCreationModal = () => {
    const { notification } = App.useApp();
    const { mutateAsync: createRegion, isPending: loading } =
        useRegionCreateMutation();

    const { t } = useTranslation();
    const ns = 'region.modal.create';

    const onFinish = async (dto: CreateRegionDto) => {
        try {
            const resultDto = await createRegion(dto);
            notification.success({
                description: t(`${ns}.success`, { name: resultDto.name }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e
        }
    };

    return useRegionFormModal<CreateRegionDto>({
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
