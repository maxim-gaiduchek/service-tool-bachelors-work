import { App } from 'antd';
import {
    CreateEmergencyServiceRequestDto,
    useEmergencyServiceRequestCreateMutation,
    useEmergencyServiceRequestFormItems,
} from 'features/domain/service-request';
import { UnitDto } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { FormProps, useFormModal } from 'components/forms';

interface UseServiceRequestFormModalProps {
    defaultUnits: UnitDto[];
}

export const useEmergencyServiceRequestCreationModal = ({
    defaultUnits,
}: UseServiceRequestFormModalProps) => {
    const { notification } = App.useApp();

    const { mutateAsync: createServiceRequest, isPending: loading } =
        useEmergencyServiceRequestCreateMutation();

    const { t } = useTranslation();
    const ns = 'serviceRequest.modal.emergency';

    const onFinish = async (dto: CreateEmergencyServiceRequestDto) => {
        try {
            const resultDto = await createServiceRequest({
                ...dto,
                units: defaultUnits.map(({ id }) => ({ id })),
            });
            notification.success({
                description: t(`${ns}.success`, { id: resultDto.id }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    const formItems: FormProps<CreateEmergencyServiceRequestDto>['formItemsProps'] =
        useEmergencyServiceRequestFormItems();

    return useFormModal<CreateEmergencyServiceRequestDto>({
        modalProps: {
            title: t(`${ns}.title`),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            formItemsProps: formItems,
            disabled: loading,
        },
    });
};
