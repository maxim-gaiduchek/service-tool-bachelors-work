import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { CompanyDto } from 'features/domain/company';
import {
    CreateLocationDto,
    useLocationCreateMutation,
} from 'features/domain/location';
import { RegionDto } from 'features/domain/region';

import { useLocationFormModal } from './useLocationFormModal';

interface UseLocationCreationModalHook {
    defaultRegion?: RegionDto;
    defaultCompany?: CompanyDto;
}

export const useLocationCreationModal = ({
    defaultRegion,
    defaultCompany,
}: UseLocationCreationModalHook = {}) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('location', { keyPrefix: 'modal.create' });
    const { mutateAsync: createLocation, isPending: loading } =
        useLocationCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateLocationDto) => {
        const resultDto = await createLocation(dto);
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useLocationFormModal<CreateLocationDto>({
        defaultValue: {
            region: defaultRegion && { id: defaultRegion.id },
            company: defaultCompany && { id: defaultCompany.id },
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
