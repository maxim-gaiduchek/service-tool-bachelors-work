import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import { RegionDto, useRegionUpdateModal } from 'features/domain/region';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

import { RegionDeleteButton } from './RegionDeleteButton';

interface RegionTableColumnsActionButtonsProps {
    region: RegionDto;
}

export const RegionTableColumnsActionButtons: React.FC<
    RegionTableColumnsActionButtonsProps
> = ({ region }) => {
    const { modal: regionUpdateModal, show: showRegionUpdateModal } =
        useRegionUpdateModal({ region });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                icon={<EditOutlined />}
                onClick={showRegionUpdateModal}
            />
            <RegionDeleteButton region={region} />
            {regionUpdateModal}
        </TableActions>
    );
};
