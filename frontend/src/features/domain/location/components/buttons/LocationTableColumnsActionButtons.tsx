import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import { LocationDto, useLocationUpdateModal } from 'features/domain/location';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

import { LocationDeleteButton } from './LocationDeleteButton';

interface LocationTableColumnsActionButtonsProps {
    location: LocationDto;
}

export const LocationTableColumnsActionButtons: React.FC<
    LocationTableColumnsActionButtonsProps
> = ({ location }) => {
    const { modal: locationUpdateModal, show: showLocationUpdateModal } =
        useLocationUpdateModal({ location });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                icon={<EditOutlined />}
                onClick={showLocationUpdateModal}
            />
            <LocationDeleteButton location={location} />
            {locationUpdateModal}
        </TableActions>
    );
};
