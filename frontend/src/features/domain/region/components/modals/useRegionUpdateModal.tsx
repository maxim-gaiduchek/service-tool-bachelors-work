import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    RegionDto,
    UpdateRegionDto,
    useRegionUpdateMutation,
} from 'features/domain/region';

import { useRegionFormModal } from './useRegionFormModal';

interface UseRegionUpdateModalProps {
    region: RegionDto;
}

export const useRegionUpdateModal = ({ region }: UseRegionUpdateModalProps) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('region', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateRegion, isPending: loading } =
        useRegionUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateRegionDto) => {
        const resultDto = await updateRegion({
            id: region.id,
            entity: dto,
        });
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useRegionFormModal<UpdateRegionDto>({
        entityId: region.id,
        defaultValue: region,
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
