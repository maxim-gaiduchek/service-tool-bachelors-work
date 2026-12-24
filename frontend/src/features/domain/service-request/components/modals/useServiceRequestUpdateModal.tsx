import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    ServiceRequestDto,
    UpdateServiceRequestDto,
    useServiceRequestUpdateMutation,
} from 'features/domain/service-request';
import { UnitBaseInfoDto, UnitDto } from 'features/domain/unit';

import { useServiceRequestFormModal } from './useServiceRequestFormModal';

interface UseServiceRequestUpdateModalHook {
    serviceRequest: ServiceRequestDto;
}

interface UpdateServiceRequestFormDto extends Omit<
    UpdateServiceRequestDto,
    'units'
> {
    units: (UnitDto | UnitBaseInfoDto)[];
}

export const useServiceRequestUpdateModal = ({
    serviceRequest,
}: UseServiceRequestUpdateModalHook) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'modal.update',
    });
    const { mutateAsync: updateServiceRequest, isPending: loading } =
        useServiceRequestUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async ({ units, ...dto }: UpdateServiceRequestFormDto) => {
        const resultDto = await updateServiceRequest({
            id: serviceRequest.id,
            entity: {
                ...dto,
                units: units.map(({ id }) => ({ id })),
            },
        });
        notification.success({
            description: t('success', { id: resultDto.id }),
        });
    };

    return useServiceRequestFormModal<UpdateServiceRequestFormDto>({
        entityId: serviceRequest.id,
        defaultValue: serviceRequest,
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
