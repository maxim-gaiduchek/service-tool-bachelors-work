import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    CreateServiceRequestDto,
    useServiceRequestCreateMutation,
} from 'features/domain/service-request';
import { UnitDto } from 'features/domain/unit';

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

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'modal.create',
    });
    const { mutateAsync: createServiceRequest, isPending: loading } =
        useServiceRequestCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async ({ units, ...dto }: CreateServiceRequestFormDto) => {
        const resultDto = await createServiceRequest({
            ...dto,
            units: units.map(({ id }) => ({ id })),
        });
        notification.success({
            description: t('success', { id: resultDto.id }),
        });
    };

    return useServiceRequestFormModal<CreateServiceRequestFormDto>({
        defaultValue: {
            units: defaultUnits,
        },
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
