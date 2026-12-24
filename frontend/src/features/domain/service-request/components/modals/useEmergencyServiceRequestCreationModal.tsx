import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import { useCustomFieldsFormModal } from 'features/domain/custom-field';
import {
    CreateEmergencyServiceRequestDto,
    useEmergencyServiceRequestCreateMutation,
    useEmergencyServiceRequestFormItems,
} from 'features/domain/service-request';
import { UnitDto } from 'features/domain/unit';

interface UseServiceRequestFormModalProps {
    defaultUnits: UnitDto[];
}

export const useEmergencyServiceRequestCreationModal = ({
    defaultUnits,
}: UseServiceRequestFormModalProps) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'modal.emergency',
    });
    const { mutateAsync: createServiceRequest, isPending: loading } =
        useEmergencyServiceRequestCreateMutation({
            errorTitle: () => t('error'),
        });

    const onFinish = async (dto: CreateEmergencyServiceRequestDto) => {
        const resultDto = await createServiceRequest({
            ...dto,
            units: defaultUnits.map(({ id }) => ({ id })),
        });
        notification.success({
            description: t('success', { id: resultDto.id }),
        });
    };

    const formItems: FormProps<CreateEmergencyServiceRequestDto>['formItemsProps'] =
        useEmergencyServiceRequestFormItems();

    return useCustomFieldsFormModal<CreateEmergencyServiceRequestDto>({
        entityType: 'SERVICE_REQUEST',
        modalProps: {
            title: t('title'),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            layout: 'vertical',
            formItemsProps: formItems,
            disabled: loading,
        },
    });
};
