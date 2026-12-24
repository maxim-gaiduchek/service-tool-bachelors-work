import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    LocationDto,
    UpdateLocationDto,
    useLocationUpdateMutation,
} from 'features/domain/location';

import { useLocationFormModal } from './useLocationFormModal';

interface UseLocationUpdateModalHook {
    location: LocationDto;
}

export const useLocationUpdateModal = ({
    location,
}: UseLocationUpdateModalHook) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('location', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateLocation, isPending: loading } =
        useLocationUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateLocationDto) => {
        const resultDto = await updateLocation({
            id: location.id,
            entity: dto,
        });
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useLocationFormModal<UpdateLocationDto>({
        entityId: location.id,
        defaultValue: { ...location, company: location.company ?? undefined },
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
