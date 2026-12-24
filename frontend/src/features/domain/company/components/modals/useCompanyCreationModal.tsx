import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    CreateCompanyDto,
    useCompanyCreateMutation,
} from 'features/domain/company';

import { useCompanyFormModal } from './useCompanyFormModal';

export const useCompanyCreationModal = () => {
    const { notification } = App.useApp();

    const { t } = useTranslation('company', { keyPrefix: 'modal.create' });
    const { mutateAsync: createCompany, isPending: loading } =
        useCompanyCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateCompanyDto) => {
        const resultDto = await createCompany(dto);
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useCompanyFormModal({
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
