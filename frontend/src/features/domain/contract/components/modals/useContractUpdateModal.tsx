import {
    ContractDto,
    UpdateContractDto,
    useContractUpdateMutation,
} from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';

import { useContractFormModal } from './useContractFormModal';

interface UseContractUpdateModalHook {
    contract: ContractDto;
}

export const useContractUpdateModal = ({
    contract,
}: UseContractUpdateModalHook) => {
    const { notification } = useApp();
    const { mutateAsync: updateContract, isPending: loading } =
        useContractUpdateMutation();

    const { t } = useTranslation('contract', { keyPrefix: 'modal.update' });

    const onFinish = async (dto: UpdateContractDto) => {
        try {
            const resultDto = await updateContract({
                id: contract.id,
                entity: dto,
            });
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

    return useContractFormModal<UpdateContractDto>({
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
