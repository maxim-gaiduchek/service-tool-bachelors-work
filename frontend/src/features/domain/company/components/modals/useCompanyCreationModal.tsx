import { App } from 'antd';
import { CreateCompanyDto, useCompanyCreateMutation } from 'features/domain/company';
import { useTranslation } from 'react-i18next';

import { useCompanyFormModal } from './useCompanyFormModal';

export const useCompanyCreationModal = () => {
    const { notification } = App.useApp();
    const { mutateAsync: createCompany, isPending: loading } =
        useCompanyCreateMutation();

    const { t } = useTranslation();
    const ns = 'company.modal.create';

    const onFinish = async (dto: CreateCompanyDto) => {
        try {
            const resultDto = await createCompany(dto);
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
