import { App } from 'antd';
import {
    CompanyDto,
    UpdateCompanyDto,
    useCompanyUpdateMutation,
} from 'features/domain/company';
import { useTranslation } from 'react-i18next';

import { useCompanyFormModal } from './useCompanyFormModal';

interface UseCompanyUpdateModalProps {
    company: CompanyDto;
}

export const useCompanyUpdateModal = ({
    company,
}: UseCompanyUpdateModalProps) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateCompany, isPending: loading } =
        useCompanyUpdateMutation();

    const { t } = useTranslation();
    const ns = 'company.modal.update';

    const onFinish = async (dto: UpdateCompanyDto) => {
        try {
            const resultDto = await updateCompany({
                id: company.id,
                entity: dto,
            });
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

    return useCompanyFormModal({
        defaultValue: company,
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
