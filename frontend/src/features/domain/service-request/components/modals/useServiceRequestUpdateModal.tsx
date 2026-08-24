import { App } from 'antd';
import {
    ServiceRequestDto,
    UpdateServiceRequestDto,
    useServiceRequestUpdateMutation,
} from 'features/domain/service-request';
import { UnitBaseInfoDto, UnitDto } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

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
    const { mutateAsync: updateServiceRequest, isPending: loading } =
        useServiceRequestUpdateMutation();

    const { t } = useTranslation();
    const ns = 'serviceRequest.modal.update';

    const onFinish = async ({ units, ...dto }: UpdateServiceRequestFormDto) => {
        try {
            const resultDto = await updateServiceRequest({
                id: serviceRequest.id,
                entity: {
                    ...dto,
                    units: units.map(({ id }) => ({ id })),
                },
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

    return useServiceRequestFormModal<UpdateServiceRequestFormDto>({
        defaultValue: serviceRequest,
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
