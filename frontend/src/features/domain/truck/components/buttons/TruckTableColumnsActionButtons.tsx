import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import { TruckDto, useTruckUpdateModal } from 'features/domain/truck';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

import { TruckCopyButton } from './TruckCopyButton';
import { TruckDeleteButton } from './TruckDeleteButton';

interface TruckTableColumnsActionButtonsProps {
    truck: TruckDto;
}

export const TruckTableColumnsActionButtons: React.FC<
    TruckTableColumnsActionButtonsProps
> = ({ truck }) => {
    const { modal: truckUpdateModal, show: showTruckUpdateModal } =
        useTruckUpdateModal({ truck });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={UNIT_MANAGEMENT_ROLES}
                icon={<EditOutlined />}
                onClick={showTruckUpdateModal}
            />
            <TruckCopyButton truck={truck} />
            <TruckDeleteButton truck={truck} />
            {truckUpdateModal}
        </TableActions>
    );
};
