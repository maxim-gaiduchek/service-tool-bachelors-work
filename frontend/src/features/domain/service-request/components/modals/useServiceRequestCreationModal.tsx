import { App } from 'antd';
import {
    CreateServiceRequestDto,
    useServiceRequestCreateMutation,
} from 'features/domain/service-request';
import { UnitDto } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { useServiceRequestFormModal } from './useServiceRequestFormModal';

interface UseServiceRequestCreationModalHook {
    defaultUnits?: UnitDto[];
}

interface CreateServiceRequestFormDto extends Omit<
    CreateServiceRequestDto,
    'units'
> {
    units: UnitDto[];
}

export const useServiceRequestCreationModal = ({
    defaultUnits,
}: UseServiceRequestCreationModalHook = {}) => {
    const { notification } = App.useApp();
    const { mutateAsync: createServiceRequest, isPending: loading } =
        useServiceRequestCreateMutation();

    const { t } = useTranslation();
    const ns = 'serviceRequest.modal.create';

    const onFinish = async ({ units, ...dto }: CreateServiceRequestFormDto) => {
        try {
            const resultDto = await createServiceRequest({
                ...dto,
                units: units.map(({ id }) => ({ id })),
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

    return useServiceRequestFormModal<CreateServiceRequestFormDto>({
        defaultValue: {
            units: defaultUnits,
        },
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
