import { App } from 'antd';
import {
    CreateForkliftComponentDto,
    useForkliftComponentCreateMutation,
} from 'features/domain/forklift-component';
import { useTranslation } from 'react-i18next';

import { useForkliftComponentFormModal } from './useForkliftComponentFormModal';

export const useForkliftComponentCreationModal = () => {
    const { notification } = App.useApp();
    const { mutateAsync: createForkliftComponent, isPending: loading } =
        useForkliftComponentCreateMutation();

    const { t } = useTranslation();
    const ns = 'forkliftComponent.modal.create';

    const onFinish = async (dto: CreateForkliftComponentDto) => {
        try {
            const resultDto = await createForkliftComponent(dto);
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
