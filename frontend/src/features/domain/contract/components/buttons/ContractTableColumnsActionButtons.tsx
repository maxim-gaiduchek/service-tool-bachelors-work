import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { ContractDto, useContractUpdateModal } from 'features/domain/contract';

import { GuardedButton } from 'components/buttons';

interface ContractTableColumnsActionButtonsProps {
    contract: ContractDto;
}

export const ContractTableColumnsActionButtons: React.FC<
    ContractTableColumnsActionButtonsProps
> = ({ contract }) => {
    const { modal: contractUpdateModal, show: showContractUpdateModal } =
        useContractUpdateModal({ contract });

    return (
        <Space style={{ margin: 10 }}>
            <GuardedButton
                roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                icon={<EditOutlined />}
                onClick={showContractUpdateModal}
            />
            {contractUpdateModal}
        </Space>
    );
};
