import {
    CreateContractDto,
    useContractCreateMutation,
} from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';

import { useContractFormModal } from './useContractFormModal';

export const useContractCreationModal = () => {
    const { notification } = useApp();
    const { mutateAsync: createContract, isPending: loading } =
        useContractCreateMutation();

    const { t } = useTranslation('contract', { keyPrefix: 'modal.create' });

    const onFinish = async (dto: CreateContractDto) => {
        try {
            const resultDto = await createContract(dto);
            notification.success({
                description: t('success', { id: resultDto.id }),
            });
        } catch (e) {
            notification.error({
                description: t('error'),
            });
            throw e;
        }
    };

    return useContractFormModal<CreateContractDto>({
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
