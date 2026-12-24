import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    CompanyDto,
    UpdateCompanyDto,
    useCompanyUpdateMutation,
} from 'features/domain/company';

import { useCompanyFormModal } from './useCompanyFormModal';

interface UseCompanyUpdateModalProps {
    company: CompanyDto;
}

export const useCompanyUpdateModal = ({
    company,
}: UseCompanyUpdateModalProps) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('company', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateCompany, isPending: loading } =
        useCompanyUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateCompanyDto) => {
        const resultDto = await updateCompany({
            id: company.id,
            entity: dto,
        });
        notification.success({
            description: t('success', { name: resultDto.name }),
        });
    };

    return useCompanyFormModal({
        entityId: company.id,
        defaultValue: company,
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
