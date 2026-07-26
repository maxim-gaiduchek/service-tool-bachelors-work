import { App } from 'antd';
import {
    LocationDto,
    UpdateLocationDto,
    useLocationUpdateMutation,
} from 'features/domain/location';
import { useTranslation } from 'react-i18next';

import { useLocationFormModal } from './useLocationFormModal';

interface UseLocationUpdateModalHook {
    location: LocationDto;
}

export const useLocationUpdateModal = ({
    location,
}: UseLocationUpdateModalHook) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateLocation, isPending: loading } =
        useLocationUpdateMutation();

    const { t } = useTranslation();
    const ns = 'location.modal.update';

    const onFinish = async (dto: UpdateLocationDto) => {
        try {
            const resultDto = await updateLocation({
                id: location.id,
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

    return useLocationFormModal<UpdateLocationDto>({
        defaultValue: location,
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
