import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';

import {
    CreateContractDto,
    useContractCreateMutation,
} from 'features/domain/contract';

import { useContractFormModal } from './useContractFormModal';

export const useContractCreationModal = () => {
    const { notification } = useApp();

    const { t } = useTranslation('contract', { keyPrefix: 'modal.create' });
    const { mutateAsync: createContract, isPending: loading } =
        useContractCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateContractDto) => {
        const resultDto = await createContract(dto);
        notification.success({
            description: t('success', {
                contractNumber: resultDto.contractNumber,
            }),
        });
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
