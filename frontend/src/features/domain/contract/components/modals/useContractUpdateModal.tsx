import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';

import {
    ContractDto,
    UpdateContractDto,
    useContractUpdateMutation,
} from 'features/domain/contract';

import { useContractFormModal } from './useContractFormModal';

interface UseContractUpdateModalHook {
    contract: ContractDto;
}

export const useContractUpdateModal = ({
    contract,
}: UseContractUpdateModalHook) => {
    const { notification } = useApp();

    const { t } = useTranslation('contract', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateContract, isPending: loading } =
        useContractUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateContractDto) => {
        const resultDto = await updateContract({
            id: contract.id,
            entity: dto,
        });
        notification.success({
            description: t('success', {
                contractNumber: resultDto.contractNumber,
            }),
        });
    };

    return useContractFormModal<UpdateContractDto>({
        entityId: contract.id,
        defaultValue: contract,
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
