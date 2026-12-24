import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import { ContractDto, useContractUpdateModal } from 'features/domain/contract';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

interface ContractTableColumnsActionButtonsProps {
    contract: ContractDto;
}

export const ContractTableColumnsActionButtons: React.FC<
    ContractTableColumnsActionButtonsProps
> = ({ contract }) => {
    const { modal: contractUpdateModal, show: showContractUpdateModal } =
        useContractUpdateModal({ contract });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={COMPANY_MANAGEMENT_ROLES}
                icon={<EditOutlined />}
                onClick={showContractUpdateModal}
            />
            {contractUpdateModal}
        </TableActions>
    );
};
