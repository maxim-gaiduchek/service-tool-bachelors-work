import { App } from 'antd';
import {
    CreateForkliftDto,
    useForkliftCreateMutation,
} from 'features/domain/forklift';
import { useTranslation } from 'react-i18next';

import { useForkliftFormModal } from './useForkliftFormModal';

export const useForkliftCreationModal = () => {
    const { notification } = App.useApp();
    const { mutateAsync: createForklift, isPending: loading } =
        useForkliftCreateMutation();

    const { t } = useTranslation();
    const ns = 'forklift.modal.create';

    const onFinish = async (dto: CreateForkliftDto) => {
        try {
            const resultDto = await createForklift(dto);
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

    return useForkliftFormModal({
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
