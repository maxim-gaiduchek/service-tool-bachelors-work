import { App } from 'antd';
import {
    ForkliftComponentDto,
    UpdateForkliftComponentDto,
    useForkliftComponentUpdateMutation,
} from 'features/domain/forklift-component';
import { useTranslation } from 'react-i18next';

import { useForkliftComponentFormModal } from './useForkliftComponentFormModal';

interface UseForkliftComponentUpdateModalHook {
    forkliftComponent: ForkliftComponentDto;
}

export const useForkliftComponentUpdateModal = ({
    forkliftComponent,
}: UseForkliftComponentUpdateModalHook) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateForkliftComponent, isPending: loading } =
        useForkliftComponentUpdateMutation();

    const { t } = useTranslation();
    const ns = 'forkliftComponent.modal.update';

    const onFinish = async (dto: UpdateForkliftComponentDto) => {
        try {
            const resultDto = await updateForkliftComponent({
                id: forkliftComponent.id,
                entity: dto,
            });
            notification.success({
                description: t(`${ns}.success`, {
                    serialNumber: resultDto.serialNumber,
                }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    return useForkliftComponentFormModal({
        defaultValue: forkliftComponent,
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
