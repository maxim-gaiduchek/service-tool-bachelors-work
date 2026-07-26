import { App } from 'antd';
import {
    ForkliftDto,
    UpdateForkliftDto,
    useForkliftUpdateMutation,
} from 'features/domain/forklift';
import { useTranslation } from 'react-i18next';

import { useForkliftFormModal } from './useForkliftFormModal';

interface UseForkliftUpdateModalHook {
    forklift: ForkliftDto;
}

export const useForkliftUpdateModal = ({
    forklift,
}: UseForkliftUpdateModalHook) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateForklift, isPending: loading } =
        useForkliftUpdateMutation();

    const { t } = useTranslation();
    const ns = 'forklift.modal.update';

    const onFinish = async (dto: UpdateForkliftDto) => {
        try {
            const resultDto = await updateForklift({
                id: forklift.id,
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

    return useForkliftFormModal({
        defaultValue: forklift,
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
