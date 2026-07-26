import { App } from 'antd';
import { CompanyDto } from 'features/domain/company';
import {
    CreateLocationDto,
    useLocationCreateMutation,
} from 'features/domain/location';
import { RegionDto } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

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
    const { mutateAsync: createLocation, isPending: loading } =
        useLocationCreateMutation();

    const { t } = useTranslation();
    const ns = 'location.modal.create';

    const onFinish = async (dto: CreateLocationDto) => {
        try {
            const resultDto = await createLocation(dto);
            notification.success({
                description: t(`${ns}.success`, { name: resultDto.name }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    return useLocationFormModal<CreateLocationDto>({
        defaultValue: {
            region: defaultRegion && { id: defaultRegion.id },
            company: defaultCompany && { id: defaultCompany.id },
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
