import { App } from 'antd';
import {
    RegionDto,
    UpdateRegionDto,
    useRegionUpdateMutation,
} from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { useRegionFormModal } from './useRegionFormModal';

interface UseRegionUpdateModalProps {
    region: RegionDto;
}

export const useRegionUpdateModal = ({ region }: UseRegionUpdateModalProps) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateRegion, isPending: loading } =
        useRegionUpdateMutation();

    const { t } = useTranslation();
    const ns = 'region.modal.update';

    const onFinish = async (dto: UpdateRegionDto) => {
        try {
            const resultDto = await updateRegion({
                id: region.id,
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

    return useRegionFormModal<UpdateRegionDto>({
        defaultValue: region,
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
